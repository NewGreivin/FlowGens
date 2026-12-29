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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GeneratorTask extends GensRunnable {

    private static final double TICK_STEP_SECONDS = 0.25;
    private static final double MIN_INTERVAL_SECONDS = 0.25;

    private static GeneratorTask runnable;

    public static void start(GeneratorManager generatorManager, EventManager eventManager, UserManager userManager) {
        if (runnable != null) {
            runnable.cancel();
            runnable = null;
        }
        // set back the runnable
        runnable = new GeneratorTask(generatorManager, eventManager, userManager);
        // On Spigot/Paper run on the main thread so chunk/hologram/block checks are safe with zero extra hop.
        // On Folia keep async stepping and dispatch block/drop/hologram work to owning regions.
        if (ExecutorManager.isFolia()) {
            runnable.runTaskTimerAsynchronously(NextGens.getInstance(), 20L, 5L);
        } else {
            runnable.runTaskTimer(NextGens.getInstance(), 20L, 5L);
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

        // Snapshot shared state once per tick to avoid O(N) lookups at high generator counts.
        Event event = this.eventManager.getActiveEvent();
        boolean folia = ExecutorManager.isFolia();
        boolean corruptionEnabled = Settings.CORRUPTION_ENABLED;
        boolean corruptionHologram = Settings.CORRUPTION_HOLOGRAM;
        boolean defaultOnlineOnly = Settings.ONLINE_ONLY;
        List<String> blacklistedWorlds = Settings.BLACKLISTED_WORLDS;

        Map<UUID, Player> onlinePlayers = new HashMap<>();
        for (Player online : Bukkit.getOnlinePlayers()) {
            onlinePlayers.put(online.getUniqueId(), online);
        }

        // Cache chunk-loaded checks per world per tick on non-Folia threads.
        Map<World, Map<Long, Boolean>> chunkLoadedCache = folia ? null : new HashMap<>();

        // loop active generators
        for (ActiveGenerator active : this.generatorManager.getActiveGenerator()) {
            if (NextGens.STOPPING) {
                return;
            }
            Generator generator = active.getGenerator();
            Location location = active.getLocation();
            World world = location.getWorld();
            if (generator == null || world == null || blacklistedWorlds.contains(world.getName())) {
                continue;
            }

            if (!folia && !this.isChunkLoadedCached(chunkLoadedCache, world, location.getBlockX() >> 4, location.getBlockZ() >> 4)) {
                continue;
            }

            Player player = onlinePlayers.get(active.getOwner());
            boolean onlineOnly = generator.onlineOnly() == null ? defaultOnlineOnly : generator.onlineOnly();
            if (onlineOnly && (player == null || !player.isOnline())) {
                continue;
            }

            // check for corruption option
            if (corruptionEnabled && active.isCorrupted()) {
                if (corruptionHologram && !this.hologramMap.containsKey(active)) {
                    CorruptedHologram hologram = new CorruptedHologram(active);
                    if (this.hologramMap.putIfAbsent(active, hologram) == null) {
                        this.spawnHologram(hologram, world, location);
                    }
                }
                continue;
            }

            // if the generator is no longer corrupt but still has a hologram entry
            CorruptedHologram existingHologram = this.hologramMap.remove(active);
            if (existingHologram != null) {
                this.destroyHologram(existingHologram);
            }

            // Do not advance or re-dispatch while a drop task for this generator is still in flight.
            if (active.isDispatchPending()) {
                continue;
            }

            Generator chosenGenerator = generator;
            double interval = generator.interval();
            int dropAmount = 1;

            WorldBoostSettings worldBoostSettings = WorldBoostCache.getWorldBoostSettings(world.getName());
            double worldDiscount = worldBoostSettings.getSpeedMultiplierPercentage();
            List<String> worldEnableGenerator = worldBoostSettings.getWhitelistGeneratorIds();
            if (Double.isFinite(worldDiscount) && worldDiscount > 0 &&
                    (worldEnableGenerator.isEmpty() || worldEnableGenerator.contains(generator.id()))) {
                interval -= (generator.interval() * worldDiscount) / 100.0;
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
                continue;
            }

            // Claim dispatch and reset timer immediately so region lag can never queue duplicate drops.
            if (!active.tryClaimDispatch()) {
                continue;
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
                continue;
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

    private boolean isChunkLoadedCached(Map<World, Map<Long, Boolean>> cache, World world, int chunkX, int chunkZ) {
        long key = (((long) chunkX) << 32) | (chunkZ & 0xFFFFFFFFL);
        return cache.computeIfAbsent(world, ignored -> new HashMap<>())
                .computeIfAbsent(key, ignored -> world.isChunkLoaded(chunkX, chunkZ));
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
        for (Map.Entry<ActiveGenerator, CorruptedHologram> entry : this.hologramMap.entrySet()) {
            CorruptedHologram removed = this.hologramMap.remove(entry.getKey());
            if (removed != null) {
                this.destroyHologram(removed);
            }
        }
    }

}
