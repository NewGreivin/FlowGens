package com.muhammaddaffa.nextgens.generators.runnables;

import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.api.events.generators.GeneratorGenerateItemEvent;
import com.muhammaddaffa.nextgens.autosell.Autosell;
import com.muhammaddaffa.nextgens.cache.WorldBoostCache;
import com.muhammaddaffa.nextgens.cache.WorldBoostSettings;
import com.muhammaddaffa.nextgens.events.Event;
import com.muhammaddaffa.nextgens.events.managers.EventManager;
import com.muhammaddaffa.nextgens.generators.ActiveGenerator;
import com.muhammaddaffa.nextgens.generators.CorruptedHologram;
import com.muhammaddaffa.nextgens.generators.Drop;
import com.muhammaddaffa.nextgens.generators.Generator;
import com.muhammaddaffa.nextgens.generators.managers.GeneratorManager;
import com.muhammaddaffa.nextgens.hologram.HologramManager;
import com.muhammaddaffa.nextgens.users.models.User;
import com.muhammaddaffa.nextgens.users.UserManager;
import com.muhammaddaffa.nextgens.utils.GensRunnable;
import com.muhammaddaffa.nextgens.utils.Settings;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GeneratorTask extends GensRunnable {

    private static final double TICK_STEP_SECONDS = 0.25;
    private static final double MIN_INTERVAL_SECONDS = 0.25;
    private static final int CHUNK_CACHE_PRUNE_TICKS = 1_200;

    private static GeneratorTask runnable;

    public static void start(GeneratorManager generatorManager, EventManager eventManager, UserManager userManager) {
        if (runnable != null) {
            runnable.cancel();
            runnable = null;
        }
        // set back the runnable
        runnable = new GeneratorTask(generatorManager, eventManager, userManager);
        // Step every tick across 5 buckets so each generator still advances once every 5 ticks (0.25s)
        // without piling all 80k+ checks into a single tick spike.
        // On Spigot/Paper run on the main thread so chunk/hologram/block checks are safe with zero extra hop.
        // On Folia keep async stepping and dispatch block/drop/hologram work to owning regions.
        if (ExecutorManager.isFolia()) {
            runnable.runTaskTimerAsynchronously(NextGens.getInstance(), 20L, 1L);
        } else {
            runnable.runTaskTimer(NextGens.getInstance(), 20L, 1L);
        }
    }

    public static void flush() {
        if (runnable == null) {
            return;
        }
        HologramManager hologramManager = NextGens.getInstance().getHologramManager();
        if (hologramManager.isEnabled() &&
                hologramManager.getProvider() != null &&
                "HolographicDisplays".equals(hologramManager.getProvider().id())) {
            return;
        }
        runnable.clearHologram();
    }

    public static void destroy(ActiveGenerator active) {
        if (runnable == null) {
            return;
        }
        runnable.forceRemoveHologram(active);
    }

    private final ConcurrentHashMap<ActiveGenerator, CorruptedHologram> hologramMap = new ConcurrentHashMap<>();
    private final Map<World, ChunkStampTable> worldChunkCaches = new IdentityHashMap<>();
    private List<String> lastBlacklistedWorldsRef;
    private int lastBlacklistedWorldsSize = -1;
    private Set<String> blacklistedWorldSet = Set.of();
    private int currentBucket;
    private int ticksSinceCachePrune;

    private final GeneratorManager generatorManager;
    private final EventManager eventManager;
    private final UserManager userManager;

    public GeneratorTask(GeneratorManager generatorManager, EventManager eventManager, UserManager userManager) {
        this.generatorManager = generatorManager;
        this.eventManager = eventManager;
        this.userManager = userManager;
    }

    @Override
    public void run() {
        if (NextGens.STOPPING) {
            return;
        }

        int bucket = this.currentBucket;
        this.currentBucket = (bucket + 1) % GeneratorManager.TICK_BUCKET_COUNT;

        // Snapshot shared state once per tick to avoid O(N) lookups at high generator counts.
        Event event = this.eventManager.getActiveEvent();
        boolean folia = ExecutorManager.isFolia();
        boolean corruptionEnabled = Settings.CORRUPTION_ENABLED;
        boolean corruptionHologram = Settings.CORRUPTION_HOLOGRAM;
        boolean defaultOnlineOnly = Settings.ONLINE_ONLY;
        Set<String> blacklistedWorlds = this.resolveBlacklistedWorlds();

        if (!folia) {
            if (++this.ticksSinceCachePrune >= CHUNK_CACHE_PRUNE_TICKS) {
                this.ticksSinceCachePrune = 0;
                this.worldChunkCaches.clear();
            } else {
                for (ChunkStampTable table : this.worldChunkCaches.values()) {
                    table.nextPass();
                }
            }
        }

        boolean useOnlineOnlyFastPath = defaultOnlineOnly && !this.generatorManager.hasOfflineEnabledGenerator();
        World cachedWorld = null;
        WorldBoostSettings cachedWorldBoost = null;

        if (useOnlineOnlyFastPath) {
            // Fast path: skip offline players completely and process only 1/5 of online owners per tick.
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (NextGens.STOPPING) {
                    return;
                }
                if (online == null || !online.isOnline()
                        || GeneratorManager.bucketFor(online.getUniqueId()) != bucket) {
                    continue;
                }
                Set<String> locations = this.generatorManager.getActiveLocationsForOwner(online.getUniqueId());
                if (locations.isEmpty()) {
                    continue;
                }
                for (String serialized : locations) {
                    if (NextGens.STOPPING) {
                        return;
                    }
                    ActiveGenerator active = this.generatorManager.getActiveGenerator(serialized);
                    if (active == null) {
                        continue;
                    }
                    World world = active.getLocation().getWorld();
                    if (world != cachedWorld) {
                        cachedWorld = world;
                        cachedWorldBoost = world == null ? null : WorldBoostCache.getWorldBoostSettings(world.getName());
                    }
                    this.processGenerator(active, online, true, event, folia, corruptionEnabled,
                            corruptionHologram, defaultOnlineOnly, blacklistedWorlds, cachedWorldBoost);
                }
            }
            return;
        }

        // Fallback path when online-only is disabled globally or overridden on any generator:
        // process only 1/5 of all active generators per tick using the pre-sharded bucket set.
        Map<UUID, Player> onlinePlayers = new HashMap<>();
        for (Player online : Bukkit.getOnlinePlayers()) {
            onlinePlayers.put(online.getUniqueId(), online);
        }

        for (ActiveGenerator active : this.generatorManager.getActiveGeneratorsBucket(bucket)) {
            if (NextGens.STOPPING) {
                return;
            }
            World world = active.getLocation().getWorld();
            if (world != cachedWorld) {
                cachedWorld = world;
                cachedWorldBoost = world == null ? null : WorldBoostCache.getWorldBoostSettings(world.getName());
            }
            Player owner = onlinePlayers.get(active.getOwner());
            this.processGenerator(active, owner, false, event, folia, corruptionEnabled,
                    corruptionHologram, defaultOnlineOnly, blacklistedWorlds, cachedWorldBoost);
        }
    }

    private void processGenerator(ActiveGenerator active,
                                  Player player,
                                  boolean verifiedOnlineOwner,
                                  Event event,
                                  boolean folia,
                                  boolean corruptionEnabled,
                                  boolean corruptionHologram,
                                  boolean defaultOnlineOnly,
                                  Set<String> blacklistedWorlds,
                                  WorldBoostSettings worldBoostSettings) {
        Generator generator = active.getGenerator();
        Location location = active.getLocation();
        World world = location.getWorld();
        if (generator == null || world == null
                || (!blacklistedWorlds.isEmpty() && blacklistedWorlds.contains(world.getName()))) {
            return;
        }

        if (!folia && !this.isChunkLoadedCached(world, location.getBlockX() >> 4, location.getBlockZ() >> 4)) {
            return;
        }

        if (!verifiedOnlineOwner) {
            boolean onlineOnly = generator.onlineOnly() == null ? defaultOnlineOnly : generator.onlineOnly();
            if (onlineOnly && (player == null || !player.isOnline())) {
                return;
            }
        }

        // check for corruption option
        if (corruptionEnabled && active.isCorrupted()) {
            if (corruptionHologram && !this.hologramMap.containsKey(active)) {
                CorruptedHologram hologram = new CorruptedHologram(active);
                if (this.hologramMap.putIfAbsent(active, hologram) == null) {
                    this.spawnHologram(hologram, world, location);
                }
            }
            return;
        }

        // if the generator is no longer corrupt but still has a hologram entry
        CorruptedHologram existingHologram = this.hologramMap.remove(active);
        if (existingHologram != null) {
            this.destroyHologram(existingHologram);
        }

        // Do not advance or re-dispatch while a drop task for this generator is still in flight.
        if (active.isDispatchPending()) {
            return;
        }

        Generator chosenGenerator = generator;
        double interval = generator.interval();
        int dropAmount = 1;

        if (worldBoostSettings != null) {
            double worldDiscount = worldBoostSettings.getSpeedMultiplierPercentage();
            List<String> worldEnableGenerator = worldBoostSettings.getWhitelistGeneratorIds();
            if (Double.isFinite(worldDiscount) && worldDiscount > 0 &&
                    (worldEnableGenerator.isEmpty() || worldEnableGenerator.contains(generator.id()))) {
                interval -= (generator.interval() * worldDiscount) / 100.0;
            }
        }

        if (event != null && !event.getBlacklistedGenerators().contains(generator.id())) {
            if (event.getType() == Event.Type.GENERATOR_SPEED && event.getSpeedMultiplier() != null) {
                double boost = event.getSpeedMultiplier();
                if (Double.isFinite(boost)) {
                    interval -= (generator.interval() * boost) / 100.0;
                }
            }
            if (event.getType() == Event.Type.GENERATOR_UPGRADE && event.getTierUpgrade() != null) {
                int amount = event.getTierUpgrade();
                for (int i = 0; i < amount; i++) {
                    if (chosenGenerator.nextTier() == null) {
                        break;
                    }
                    Generator upgraded = this.generatorManager.getGenerator(chosenGenerator.nextTier());
                    if (upgraded != null) {
                        chosenGenerator = upgraded;
                    }
                }
            }
            if (event.getType() == Event.Type.MIXED_UP) {
                chosenGenerator = this.generatorManager.getRandomGenerator();
            }
            if (event.getType() == Event.Type.DROP_MULTIPLIER && event.getDropMultiplier() != null) {
                dropAmount = Math.max(1, event.getDropMultiplier());
            }
        }

        // Floor clamp prevents negative/zero intervals from firing every tick under stacked boosts.
        if (!Double.isFinite(interval) || interval < MIN_INTERVAL_SECONDS) {
            interval = MIN_INTERVAL_SECONDS;
        }

        active.addTimer(TICK_STEP_SECONDS);
        if (active.getTimer() < interval) {
            return;
        }

        // Claim dispatch and reset timer immediately so region lag can never queue duplicate drops.
        if (!active.tryClaimDispatch()) {
            return;
        }
        active.setTimer(0);

        Generator finalChosenGenerator = chosenGenerator;
        int finalDropAmount = dropAmount;
        if (!folia) {
            try {
                this.executeDrop(active, generator, finalChosenGenerator, finalDropAmount);
            } finally {
                active.releaseDispatch();
            }
            return;
        }

        try {
            ExecutorManager.getProvider().region(world,
                    location.getBlockX() >> 4,
                    location.getBlockZ() >> 4, () -> {
                        try {
                            this.executeDrop(active, generator, finalChosenGenerator, finalDropAmount);
                        } finally {
                            active.releaseDispatch();
                        }
                    });
        } catch (RuntimeException ex) {
            active.releaseDispatch();
        }
    }

    private Set<String> resolveBlacklistedWorlds() {
        List<String> current = Settings.BLACKLISTED_WORLDS;
        if (current == null || current.isEmpty()) {
            this.lastBlacklistedWorldsRef = current;
            this.lastBlacklistedWorldsSize = 0;
            this.blacklistedWorldSet = Set.of();
            return this.blacklistedWorldSet;
        }
        if (current != this.lastBlacklistedWorldsRef || current.size() != this.lastBlacklistedWorldsSize) {
            this.lastBlacklistedWorldsRef = current;
            this.lastBlacklistedWorldsSize = current.size();
            this.blacklistedWorldSet = new HashSet<>(current);
        }
        return this.blacklistedWorldSet;
    }

    private void executeDrop(ActiveGenerator active, Generator generator, Generator chosenGenerator, int dropAmount) {
        if (NextGens.STOPPING ||
                this.generatorManager.getActiveGenerator(active.getLocation()) != active ||
                active.getGenerator() != generator ||
                !active.isChunkLoaded() ||
                (Settings.CORRUPTION_ENABLED && active.isCorrupted())) {
            return;
        }

        Block block = active.getLocation().getBlock();
        if (Settings.FORCE_UPDATE_BLOCKS && block.getType() != generator.item().getType()) {
            block.setType(generator.item().getType());
        }

        Drop drop = chosenGenerator.getRandomDrop();
        GeneratorGenerateItemEvent generatorEvent = new GeneratorGenerateItemEvent(chosenGenerator, active, drop, dropAmount);
        Bukkit.getPluginManager().callEvent(generatorEvent);
        if (generatorEvent.isCancelled()) {
            active.setTimer(0);
            return;
        }

        drop = generatorEvent.getDrop();
        if (drop == null) {
            active.setTimer(0);
            return;
        }

        Player player = Bukkit.getPlayer(active.getOwner());
        User user = (player != null && Autosell.hasAutosellGensPermission(player))
                ? this.userManager.getUser(active.getOwner())
                : null;
        boolean canAutosell = drop.item() != null && user != null && user.isToggleGensAutoSell();

        for (int i = 0; i < generatorEvent.getDropAmount(); i++) {
            if (canAutosell && NextGens.getInstance().getSellManager().sell(player, drop.getItem())) {
                drop.spawn(block, player, false);
                continue;
            }
            drop.spawn(block, player != null ? player : Bukkit.getOfflinePlayer(active.getOwner()), generatorEvent.isDropItem());
        }
        active.setTimer(0);
    }

    private boolean isChunkLoadedCached(World world, int chunkX, int chunkZ) {
        ChunkStampTable table = this.worldChunkCaches.get(world);
        if (table == null) {
            table = new ChunkStampTable(2048);
            this.worldChunkCaches.put(world, table);
        }
        return table.isChunkLoaded(world, chunkX, chunkZ);
    }

    private void spawnHologram(CorruptedHologram hologram, World world, Location location) {
        if (!ExecutorManager.isFolia()) {
            hologram.spawn();
            return;
        }
        ExecutorManager.getProvider().region(world, location.getBlockX() >> 4, location.getBlockZ() >> 4, () -> {
            if (!NextGens.STOPPING) {
                hologram.spawn();
            }
        });
    }

    private void destroyHologram(CorruptedHologram hologram) {
        if (Bukkit.isPrimaryThread()) {
            hologram.destroy();
            return;
        }
        ExecutorManager.getProvider().sync(hologram::destroy);
    }

    public void forceRemoveHologram(ActiveGenerator active) {
        CorruptedHologram removed = this.hologramMap.remove(active);
        if (removed != null) {
            this.destroyHologram(removed);
        }
    }

    public void clearHologram() {
        if (!ExecutorManager.isFolia()) {
            this.worldChunkCaches.clear();
        }
        for (Map.Entry<ActiveGenerator, CorruptedHologram> entry : this.hologramMap.entrySet()) {
            CorruptedHologram removed = this.hologramMap.remove(entry.getKey());
            if (removed != null) {
                this.destroyHologram(removed);
            }
        }
    }

    /**
     * Primitive open-addressed per-world chunk-loaded cache keyed by packed (chunkX, chunkZ)
     * with generation stamps to avoid Long boxing and per-tick allocations.
     * Strictly single-threaded (Spigot/Paper main thread only).
     */
    static final class ChunkStampTable {

        private static final int MAX_CAPACITY = 131_072;

        private long[] keys;
        private int[] stamps;
        private boolean[] loaded;
        private int mask;
        private int size;
        private int currentStamp = 1;

        ChunkStampTable(int initialCapacity) {
            int cap = 1;
            while (cap < initialCapacity) {
                cap <<= 1;
            }
            this.keys = new long[cap];
            this.stamps = new int[cap];
            this.loaded = new boolean[cap];
            this.mask = cap - 1;
        }

        void nextPass() {
            this.size = 0;
            this.currentStamp++;
            if (this.currentStamp == 0) {
                Arrays.fill(this.stamps, 0);
                this.currentStamp = 1;
            }
        }

        boolean isChunkLoaded(World world, int chunkX, int chunkZ) {
            long key = (((long) chunkX) << 32) | (chunkZ & 0xFFFFFFFFL);
            int idx = mix(key) & this.mask;
            int stamp = this.currentStamp;
            while (this.stamps[idx] == stamp) {
                if (this.keys[idx] == key) {
                    return this.loaded[idx];
                }
                idx = (idx + 1) & this.mask;
            }
            boolean isLoaded = world.isChunkLoaded(chunkX, chunkZ);
            if ((this.size << 1) >= this.keys.length) {
                if (this.keys.length < MAX_CAPACITY) {
                    this.grow();
                    return this.putNew(key, isLoaded);
                }
                return isLoaded;
            }
            this.keys[idx] = key;
            this.stamps[idx] = stamp;
            this.loaded[idx] = isLoaded;
            this.size++;
            return isLoaded;
        }

        private boolean putNew(long key, boolean isLoaded) {
            int idx = mix(key) & this.mask;
            int stamp = this.currentStamp;
            while (this.stamps[idx] == stamp) {
                if (this.keys[idx] == key) {
                    this.loaded[idx] = isLoaded;
                    return isLoaded;
                }
                idx = (idx + 1) & this.mask;
            }
            this.keys[idx] = key;
            this.stamps[idx] = stamp;
            this.loaded[idx] = isLoaded;
            this.size++;
            return isLoaded;
        }

        private void grow() {
            long[] oldKeys = this.keys;
            int[] oldStamps = this.stamps;
            boolean[] oldLoaded = this.loaded;
            int newCap = oldKeys.length << 1;
            this.keys = new long[newCap];
            this.stamps = new int[newCap];
            this.loaded = new boolean[newCap];
            this.mask = newCap - 1;
            this.size = 0;
            int stamp = this.currentStamp;
            for (int i = 0; i < oldKeys.length; i++) {
                if (oldStamps[i] == stamp) {
                    this.putNew(oldKeys[i], oldLoaded[i]);
                }
            }
        }

        private static int mix(long key) {
            long h = key ^ (key >>> 32);
            h *= 0x9E3779B97F4A7C15L;
            return (int) (h ^ (h >>> 32));
        }
    }

}
