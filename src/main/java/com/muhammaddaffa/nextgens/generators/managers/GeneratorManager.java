package com.muhammaddaffa.nextgens.generators.managers;

import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.mdlib.utils.*;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.api.events.generators.GeneratorLoadEvent;
import com.muhammaddaffa.nextgens.database.ChunkCoord;
import com.muhammaddaffa.nextgens.database.DatabaseManager;
import com.muhammaddaffa.nextgens.generators.ActiveGenerator;
import com.muhammaddaffa.nextgens.generators.Drop;
import com.muhammaddaffa.nextgens.generators.Generator;
import com.muhammaddaffa.nextgens.generators.runnables.GeneratorTask;
import com.muhammaddaffa.nextgens.requirements.GensRequirement;
import com.muhammaddaffa.nextgens.requirements.impl.PermissionRequirement;
import com.muhammaddaffa.nextgens.requirements.impl.PlaceholderRequirement;
import com.muhammaddaffa.nextgens.utils.*;
import me.clip.placeholderapi.PlaceholderAPI;
import net.brcdev.shopgui.core.BConfig;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class GeneratorManager {

    public static final int TICK_BUCKET_COUNT = 5;

    private final Map<String, Generator> generatorMap = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, ActiveGenerator> activeGenerators = new ConcurrentHashMap<>();
    @SuppressWarnings("unchecked")
    private final Set<ActiveGenerator>[] activeBuckets = new Set[TICK_BUCKET_COUNT];

    private final Map<ChunkCoord, List<String>> generatorsByChunk = new ConcurrentHashMap<>();
    private final Map<ChunkCoord, Set<String>> pendingRemovalsByChunk = new ConcurrentHashMap<>();

    private final Map<UUID, Set<String>> generatorCount = new ConcurrentHashMap<>();
    private final Set<ChunkCoord> loadingChunks = ConcurrentHashMap.newKeySet();
    private final Set<UUID> activeOwnerRemovals = ConcurrentHashMap.newKeySet();
    private volatile boolean chunkIndexReady;
    private volatile boolean hasOfflineEnabledGenerator;

    private final DatabaseManager dbm;
    public GeneratorManager(DatabaseManager dbm) {
        this.dbm = dbm;
        for (int i = 0; i < TICK_BUCKET_COUNT; i++) {
            this.activeBuckets[i] = ConcurrentHashMap.newKeySet();
        }
    }

    public static int bucketFor(ActiveGenerator active) {
        return (System.identityHashCode(active) & 0x7FFFFFFF) % TICK_BUCKET_COUNT;
    }

    public static int bucketFor(UUID uuid) {
        return (uuid.hashCode() & 0x7FFFFFFF) % TICK_BUCKET_COUNT;
    }

    public Set<ActiveGenerator> getActiveGeneratorsBucket(int bucket) {
        return this.activeBuckets[bucket];
    }

    public boolean hasOfflineEnabledGenerator() {
        return this.hasOfflineEnabledGenerator;
    }

    @NotNull
    public Set<String> getActiveLocationsForOwner(@Nullable UUID owner) {
        if (owner == null) {
            return Set.of();
        }
        Set<String> locations = this.generatorCount.get(owner);
        return locations == null ? Set.of() : locations;
    }

    private void addToBucket(ActiveGenerator active) {
        this.activeBuckets[bucketFor(active)].add(active);
    }

    private void removeFromBucket(ActiveGenerator active) {
        this.activeBuckets[bucketFor(active)].remove(active);
    }

    private void recomputeOfflineFlag() {
        boolean offlineEnabled = false;
        for (Generator generator : this.generatorMap.values()) {
            if (Boolean.FALSE.equals(generator.onlineOnly())) {
                offlineEnabled = true;
                break;
            }
        }
        this.hasOfflineEnabledGenerator = offlineEnabled;
    }

    @Nullable
    public Generator getGenerator(String id) {
        return id == null ? null : this.generatorMap.get(id);
    }

    @Nullable
    public Generator getGenerator(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR || stack.getItemMeta() == null) {
            return null;
        }
        // scrap the id from the item
        String id = stack.getItemMeta().getPersistentDataContainer().get(NextGens.generator_id, PersistentDataType.STRING);
        if (id == null) {
            return null;
        }
        return this.getGenerator(id);
    }

    @NotNull
    public Generator getRandomGenerator() {
        // turn the key into list
        List<String> generators = this.generatorMap.keySet().stream().toList();
        return this.generatorMap.get(generators.get(ThreadLocalRandom.current().nextInt(generators.size())));
    }

    public Set<String> getGeneratorIDs() {
        return this.generatorMap.keySet();
    }

    public boolean isGeneratorItem(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR || stack.getItemMeta() == null) {
            return false;
        }
        return stack.getItemMeta().getPersistentDataContainer().has(NextGens.generator_id, PersistentDataType.STRING);
    }

    public boolean isDropItem(ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR || stack.getItemMeta() == null) {
            return false;
        }
        return stack.getItemMeta().getPersistentDataContainer().has(NextGens.drop_value, PersistentDataType.DOUBLE);
    }

    public Collection<Generator> getGenerators() {
        return this.generatorMap.values();
    }

    public int getGeneratorCount(Player player) {
        return this.getGeneratorCount(player.getUniqueId());
    }

    public int getGeneratorCount(UUID uuid) {
        if (uuid == null) return 0;
        Set<String> locations = this.generatorCount.get(uuid);
        return locations == null ? 0 : locations.size();
    }

    public void addGeneratorCount(UUID uuid, ActiveGenerator active) {
        addGeneratorCount(uuid, active.getLocation());
    }

    public void addGeneratorCount(UUID uuid, Location location) {
        if (location == null) return;
        addGeneratorCount(uuid, LocationUtils.serialize(location));
    }

    public void addGeneratorCount(UUID uuid, String serializedLocation) {
        this.generatorCount.computeIfAbsent(uuid, k -> ConcurrentHashMap.newKeySet()).add(serializedLocation);
    }

    public void removeGeneratorCount(UUID uuid, ActiveGenerator active) {
        removeGeneratorCount(uuid, active.getLocation());
    }

    public void removeGeneratorCount(UUID uuid, Location location) {
        this.removeGeneratorCount(uuid, LocationUtils.serialize(location));
    }

    public void removeGeneratorCount(UUID uuid, String serializedLocation) {
        if (uuid == null || serializedLocation == null) return;
        this.generatorCount.computeIfPresent(uuid, (key, locations) -> {
            locations.remove(serializedLocation);
            return locations.isEmpty() ? null : locations;
        });
    }

    public Collection<ActiveGenerator> getActiveGenerator() {
        return this.activeGenerators.values();
    }

    @NotNull
    public List<ActiveGenerator> getActiveGenerator(Player player) {
        return this.getActiveGenerator(player.getUniqueId());
    }

    @NotNull
    public List<ActiveGenerator> getActiveGenerator(UUID uuid) {
        if (uuid == null) return List.of();
        Set<String> locations = this.generatorCount.get(uuid);
        if (locations == null || locations.isEmpty()) {
            return List.of();
        }
        // O(k) lookup via per-owner location index instead of scanning all active generators.
        List<ActiveGenerator> result = new ArrayList<>();
        for (String serialized : locations) {
            ActiveGenerator active = this.activeGenerators.get(serialized);
            if (active != null && uuid.equals(active.getOwner())) {
                result.add(active);
            }
        }
        return result;
    }

    @Nullable
    public ActiveGenerator getActiveGenerator(@Nullable Block block) {
        if (block == null) return null;
        return this.getActiveGenerator(block.getLocation());
    }

    @Nullable
    public ActiveGenerator getActiveGenerator(@NotNull Location location) {
        return this.getActiveGenerator(LocationUtils.serialize(location));
    }

    @Nullable
    public ActiveGenerator getActiveGenerator(String serialized) {
        return this.activeGenerators.get(serialized);
    }

    public boolean isKnownGenerator(@Nullable Block block) {
        return block != null && this.isKnownGenerator(block.getLocation());
    }

    public boolean isKnownGenerator(@Nullable Location location) {
        if (location == null || location.getWorld() == null) return false;
        String serialized = LocationUtils.serialize(location);
        return this.activeGenerators.containsKey(serialized)
                || this.generatorsByChunk.getOrDefault(ChunkCoord.fromLocation(location), List.of()).contains(serialized);
    }

    public ActiveGenerator registerGenerator(Player owner, @NotNull Generator generator, @NotNull Block block) {
        return this.registerGenerator(owner.getUniqueId(), generator, block);
    }

    public synchronized ActiveGenerator registerGenerator(UUID owner, @NotNull Generator generator, @NotNull Block block) {
        ActiveGenerator active = this.getActiveGenerator(block);
        // check if block is already active generator or not
        if (active == null) {
            // register the new one
            String serialized = LocationUtils.serialize(block.getLocation());
            active = new ActiveGenerator(owner, block.getLocation(), generator);
            this.activeGenerators.put(serialized, active);
            this.addToBucket(active);
            // add generator count
            this.addGeneratorCount(owner, serialized);
        } else {
            // change the generator id
            active.setGenerator(generator);
            // set the block
            ActiveGenerator expected = active;
            ExecutorManager.getProvider().region(block.getWorld(), block.getX() >> 4, block.getZ() >> 4, () -> {
                synchronized (this) {
                    if (this.getActiveGenerator(block) == expected && expected.getGenerator() == generator
                            && expected.isChunkLoaded()) {
                        block.setType(generator.item().getType());
                    }
                }
            });
        }
        ActiveGenerator finalActive = active;
        // Cancel any deferred AIR cleanup queued for this exact location before placing the new generator.
        String serialized = LocationUtils.serialize(block.getLocation());
        this.cancelPendingRemoval(serialized, ChunkCoord.fromLocation(block.getLocation()));
        // Add generator to the chunk coord
        addChunkCoord(finalActive);
        // save the generator on the database
        this.dbm.saveGenerator(finalActive);
        return active;
    }

    public void unregisterGenerator(@Nullable Block block) {
        if (block == null) return;
        this.unregisterGenerator(block.getLocation());
    }

    public void unregisterGenerator(Location location) {
        this.unregisterGenerator(LocationUtils.serialize(location));
    }

    public synchronized void unregisterGenerator(String serialized) {
        ActiveGenerator removed = this.activeGenerators.remove(serialized);
        if (removed != null) {
            onGeneratorRemoved(removed);
        }
    }

    public synchronized boolean unregisterGenerator(ActiveGenerator expected) {
        if (expected == null || !this.activeGenerators.remove(LocationUtils.serialize(expected.getLocation()), expected)) {
            return false;
        }
        onGeneratorRemoved(expected);
        return true;
    }

    private void onGeneratorRemoved(ActiveGenerator removed) {
        removed.setCorrupted(false);
        this.removeFromBucket(removed);
        GeneratorTask.destroy(removed);
        this.removeGeneratorCount(removed.getOwner(), removed);
        removeChunkCoord(removed);
        this.dbm.deleteGenerator(removed);
    }

    public void removeAllGenerator(Player player) {
        this.removeAllGenerator(player.getUniqueId());
    }

    public void removeAllGenerator(UUID uuid) {
        this.getActiveGenerator(uuid).forEach(active -> {
            // Get the block
            Block block = active.getLocation().getBlock();
            // Unregister the generator and set it to air
            if (this.unregisterGenerator(active)) {
                block.setType(Material.AIR);
            }
        });
    }

    public record RemovalResult(int removedCount, List<String> refundIds) {}

    /**
     * Removes an owner's generators matching an optional location predicate across both loaded and
     * unloaded chunks without ever forcing unloaded chunks to load from disk.
     * Returns {@code false} if another removal operation is already running for {@code owner}.
     */
    public boolean removeOwnerGeneratorsAsync(
            UUID owner,
            @Nullable Predicate<Location> locationFilter,
            boolean includeCorrupted,
            boolean refund,
            @Nullable Consumer<RemovalResult> onComplete
    ) {
        if (owner == null || NextGens.STOPPING || !this.activeOwnerRemovals.add(owner)) {
            return false;
        }
        Set<String> handledLocations = new HashSet<>();
        List<String> refundIds = new ArrayList<>();
        int removedCount = 0;
        boolean hasRemainingIndexed;
        try {
            List<ActiveGenerator> loaded = this.getActiveGenerator(owner);
            synchronized (this) {
                for (ActiveGenerator active : loaded) {
                    if (active == null || !owner.equals(active.getOwner())) continue;
                    if (!includeCorrupted && active.isCorrupted()) continue;
                    Location loc = active.getLocation();
                    if (loc == null || loc.getWorld() == null) continue;
                    if (locationFilter != null && !locationFilter.test(loc)) continue;
                    String serialized = LocationUtils.serialize(loc);
                    if (!this.unregisterGenerator(active)) continue;
                    handledLocations.add(serialized);
                    removedCount++;
                    if (refund && active.getGenerator() != null) {
                        refundIds.add(active.getGenerator().id());
                    }
                    this.clearBlockSafely(loc, serialized);
                }
                hasRemainingIndexed = this.getGeneratorCount(owner) > 0;
            }
        } catch (RuntimeException ex) {
            this.activeOwnerRemovals.remove(owner);
            throw ex;
        }

        // Fast path: nothing else indexed for this owner in unloaded chunks; skip SQL entirely.
        if (!hasRemainingIndexed || NextGens.STOPPING) {
            this.activeOwnerRemovals.remove(owner);
            if (onComplete != null) {
                onComplete.accept(new RemovalResult(removedCount, refundIds));
            }
            return true;
        }

        int loadedRemoved = removedCount;
        ExecutorManager.getProvider().async(() -> {
            int totalRemoved = loadedRemoved;
            try {
                if (!NextGens.STOPPING) {
                    List<DatabaseManager.StoredOwnedGenerator> rows = this.dbm.loadOwnedGenerators(owner.toString());
                    Map<String, String> dbCandidates = new LinkedHashMap<>();
                    List<ActiveGenerator> lateLoaded = new ArrayList<>();

                    for (DatabaseManager.StoredOwnedGenerator row : rows) {
                        String serialized = row.location();
                        if (handledLocations.contains(serialized)) continue;
                        if (!includeCorrupted && row.corrupted()) continue;

                        Location loc;
                        try {
                            loc = LocationUtils.deserialize(serialized);
                        } catch (IllegalArgumentException ex) {
                            continue;
                        }
                        if (loc.getWorld() == null) continue;
                        if (locationFilter != null && !locationFilter.test(loc)) continue;

                        synchronized (this) {
                            ActiveGenerator live = this.activeGenerators.get(serialized);
                            if (live != null) {
                                if (owner.equals(live.getOwner()) && (includeCorrupted || !live.isCorrupted())) {
                                    lateLoaded.add(live);
                                }
                                continue;
                            }
                        }
                        dbCandidates.put(serialized, row.generatorId());
                    }

                    // Handle any generators whose chunks finished loading during the async query.
                    if (!lateLoaded.isEmpty()) {
                        synchronized (this) {
                            for (ActiveGenerator active : lateLoaded) {
                                Location loc = active.getLocation();
                                String serialized = LocationUtils.serialize(loc);
                                if (!this.unregisterGenerator(active)) continue;
                                handledLocations.add(serialized);
                                totalRemoved++;
                                if (refund && active.getGenerator() != null) {
                                    refundIds.add(active.getGenerator().id());
                                }
                                this.clearBlockSafely(loc, serialized);
                            }
                        }
                    }

                    if (!dbCandidates.isEmpty()) {
                        List<String> deleted = this.dbm.deleteOwnedGenerators(owner.toString(), new ArrayList<>(dbCandidates.keySet()));
                        if (!deleted.isEmpty()) {
                            synchronized (this) {
                                for (String serialized : deleted) {
                                    ActiveGenerator loadedNow = this.activeGenerators.remove(serialized);
                                    if (loadedNow != null) {
                                        this.onGeneratorRemoved(loadedNow);
                                        this.clearBlockSafely(loadedNow.getLocation(), serialized);
                                    } else {
                                        this.removeGeneratorCount(owner, serialized);
                                        try {
                                            ChunkCoord coord = ChunkCoord.fromSerializedLocation(serialized);
                                            this.removeChunkCoord(coord, serialized);
                                            this.schedulePendingRemoval(serialized, coord);
                                        } catch (IllegalArgumentException ignored) {
                                        }
                                    }
                                    totalRemoved++;
                                    if (refund) {
                                        String genId = dbCandidates.get(serialized);
                                        if (genId != null) {
                                            refundIds.add(genId);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (SQLException | RuntimeException ex) {
                Logger.severe("Failed to remove unloaded generators for owner " + owner + ": " + ex.getMessage());
                ex.printStackTrace();
            } finally {
                this.activeOwnerRemovals.remove(owner);
                if (onComplete != null) {
                    onComplete.accept(new RemovalResult(totalRemoved, refundIds));
                }
            }
        });
        return true;
    }

    public void repairOwnerGeneratorsAsync(UUID owner, @Nullable Runnable onComplete) {
        if (owner == null || NextGens.STOPPING) {
            return;
        }
        boolean hasUnloaded;
        synchronized (this) {
            List<ActiveGenerator> loaded = this.getActiveGenerator(owner);
            for (ActiveGenerator active : loaded) {
                if (active != null && active.isCorrupted()) {
                    active.setCorrupted(false);
                    GeneratorTask.destroy(active);
                    this.saveActiveGenerator(active);
                }
            }
            hasUnloaded = loaded.size() < this.getGeneratorCount(owner);
        }
        if (!hasUnloaded) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }
        ExecutorManager.getProvider().async(() -> {
            try {
                this.dbm.repairOwnedGenerators(owner.toString());
                synchronized (this) {
                    for (ActiveGenerator active : this.getActiveGenerator(owner)) {
                        if (active != null && active.isCorrupted()) {
                            active.setCorrupted(false);
                            GeneratorTask.destroy(active);
                            this.saveActiveGenerator(active);
                        }
                    }
                }
            } catch (SQLException | RuntimeException ex) {
                Logger.severe("Failed to repair unloaded generators for owner " + owner + ": " + ex.getMessage());
                ex.printStackTrace();
            } finally {
                if (onComplete != null && !NextGens.STOPPING) {
                    ExecutorManager.getProvider().sync(onComplete);
                }
            }
        });
    }

    public void repairAllGeneratorsAsync(@Nullable Runnable onComplete) {
        if (NextGens.STOPPING) {
            return;
        }
        synchronized (this) {
            for (ActiveGenerator active : this.activeGenerators.values()) {
                if (active != null && active.isCorrupted()) {
                    active.setCorrupted(false);
                    GeneratorTask.destroy(active);
                    this.saveActiveGenerator(active);
                }
            }
        }
        ExecutorManager.getProvider().async(() -> {
            try {
                this.dbm.repairAllCorruptedGenerators();
                synchronized (this) {
                    for (ActiveGenerator active : this.activeGenerators.values()) {
                        if (active != null && active.isCorrupted()) {
                            active.setCorrupted(false);
                            GeneratorTask.destroy(active);
                            this.saveActiveGenerator(active);
                        }
                    }
                }
            } catch (SQLException | RuntimeException ex) {
                Logger.severe("Failed to repair unloaded corrupted generators globally: " + ex.getMessage());
                ex.printStackTrace();
            } finally {
                if (onComplete != null && !NextGens.STOPPING) {
                    ExecutorManager.getProvider().sync(onComplete);
                }
            }
        });
    }

    public void clearGeneratorBlock(@Nullable Location loc) {
        if (loc == null || loc.getWorld() == null) {
            return;
        }
        this.clearBlockSafely(loc, LocationUtils.serialize(loc));
    }

    private void clearBlockSafely(Location loc, String serialized) {
        World world = loc.getWorld();
        if (world == null) return;
        int chunkX = loc.getBlockX() >> 4;
        int chunkZ = loc.getBlockZ() >> 4;
        ChunkCoord coord = new ChunkCoord(world.getName(), chunkX, chunkZ);
        if (!world.isChunkLoaded(chunkX, chunkZ)) {
            this.schedulePendingRemoval(serialized, coord);
            return;
        }
        Runnable clearTask = () -> {
            synchronized (this) {
                if (this.activeGenerators.containsKey(serialized)) {
                    return;
                }
            }
            if (!world.isChunkLoaded(chunkX, chunkZ)) {
                this.schedulePendingRemoval(serialized, coord);
                return;
            }
            Block block = loc.getBlock();
            if (block.getType() != Material.AIR) {
                block.setType(Material.AIR);
            }
        };
        if (!ExecutorManager.isFolia() && Bukkit.isPrimaryThread()) {
            clearTask.run();
        } else {
            ExecutorManager.getProvider().region(world, chunkX, chunkZ, clearTask);
        }
    }

    private void schedulePendingRemoval(String serialized, ChunkCoord coord) {
        this.pendingRemovalsByChunk.computeIfAbsent(coord, k -> ConcurrentHashMap.newKeySet()).add(serialized);
        this.dbm.queuePendingRemoval(serialized, coord);
    }

    private void cancelPendingRemoval(String serialized, ChunkCoord coord) {
        boolean[] removed = {false};
        this.pendingRemovalsByChunk.computeIfPresent(coord, (key, set) -> {
            if (set.remove(serialized)) {
                removed[0] = true;
            }
            return set.isEmpty() ? null : set;
        });
        if (removed[0]) {
            this.dbm.queuePendingRemovalDeletes(List.of(serialized));
        }
    }

    private void processPendingRemovals(Chunk chunk) {
        if (this.pendingRemovalsByChunk.isEmpty() || NextGens.STOPPING) {
            return;
        }
        World world = chunk.getWorld();
        ChunkCoord coord = new ChunkCoord(world.getName(), chunk.getX(), chunk.getZ());
        Set<String> pending = this.pendingRemovalsByChunk.remove(coord);
        if (pending == null || pending.isEmpty()) {
            return;
        }
        Runnable clearTask = () -> {
            List<String> cleared = new ArrayList<>(pending.size());
            Set<String> retry = new HashSet<>();
            for (String serialized : pending) {
                if (NextGens.STOPPING) {
                    retry.add(serialized);
                    continue;
                }
                synchronized (this) {
                    if (this.activeGenerators.containsKey(serialized)) {
                        // A new generator was placed at this spot; keep it and drop the pending removal.
                        cleared.add(serialized);
                        continue;
                    }
                }
                try {
                    Location loc = LocationUtils.deserialize(serialized);
                    World locWorld = loc.getWorld();
                    if (locWorld == null || !locWorld.isChunkLoaded(coord.x(), coord.z())) {
                        retry.add(serialized);
                        continue;
                    }
                    Block block = loc.getBlock();
                    if (block.getType() != Material.AIR) {
                        block.setType(Material.AIR);
                    }
                    cleared.add(serialized);
                } catch (IllegalArgumentException ex) {
                    cleared.add(serialized);
                }
            }
            if (!retry.isEmpty()) {
                this.pendingRemovalsByChunk.computeIfAbsent(coord, k -> ConcurrentHashMap.newKeySet()).addAll(retry);
            }
            if (!cleared.isEmpty()) {
                this.dbm.queuePendingRemovalDeletes(cleared);
            }
        };
        if (!ExecutorManager.isFolia() && Bukkit.isPrimaryThread()) {
            clearTask.run();
        } else {
            ExecutorManager.getProvider().region(world, coord.x(), coord.z(), clearTask);
        }
    }

    public void requestChunkLoad(Chunk chunk) {
        this.processPendingRemovals(chunk);
        if (!this.chunkIndexReady || NextGens.STOPPING) return;
        ChunkCoord coord = new ChunkCoord(chunk.getWorld().getName(), chunk.getX(), chunk.getZ());
        // Skip empty chunks before touching LOADED_CHUNKS or loadingChunks so exploration never leaks memory.
        List<String> locations = this.generatorsByChunk.get(coord);
        if (locations == null || locations.isEmpty()) {
            return;
        }
        if (NextGens.LOADED_CHUNKS.contains(coord) || !this.loadingChunks.add(coord)) {
            return;
        }
        try {
            ExecutorManager.getProvider().async(() -> this.loadActiveGenerator(coord, locations));
        } catch (RuntimeException ex) {
            this.loadingChunks.remove(coord);
            throw ex;
        }
    }

    private record StoredGenerator(UUID owner, String location, String generatorId,
                                   double timer, boolean corrupted) {}

    public void loadActiveGenerator(ChunkCoord coord, List<String> serializedLocations) {
        if (serializedLocations.isEmpty()) {
            this.loadingChunks.remove(coord);
            return;
        }
        String placeholders = serializedLocations.stream().map(s -> "?").collect(Collectors.joining(","));
        String sql = "SELECT owner, location, generator_id, timer, is_corrupted FROM "
                + DatabaseManager.GENERATOR_TABLE + " WHERE location IN (" + placeholders + ")";
        List<StoredGenerator> rows = new ArrayList<>();
        try (Connection conn = this.dbm.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < serializedLocations.size(); i++) {
                ps.setString(i + 1, serializedLocations.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    try {
                        String location = rs.getString("location");
                        if (!coord.equals(ChunkCoord.fromSerializedLocation(location))) continue;
                        String owner = rs.getString("owner");
                        double timer = rs.getDouble("timer");
                        if (owner == null || !Double.isFinite(timer)) throw new IllegalArgumentException("Invalid generator data");
                        rows.add(new StoredGenerator(UUID.fromString(owner), location,
                                rs.getString("generator_id"), timer, rs.getBoolean("is_corrupted")));
                    } catch (IllegalArgumentException ex) {
                        Logger.warning("Skipped an invalid stored generator while loading a chunk");
                    }
                }
            }
            // Resolve worlds on the server scheduler, and touch chunk state on its region scheduler.
            ExecutorManager.getProvider().sync(() -> {
                try {
                    World world = Bukkit.getWorld(coord.world());
                    if (world == null || NextGens.STOPPING) {
                        this.loadingChunks.remove(coord);
                        return;
                    }
                    ExecutorManager.getProvider().region(world, coord.x(), coord.z(), () -> {
                        try {
                            if (NextGens.STOPPING || !world.isChunkLoaded(coord.x(), coord.z())) return;
                            synchronized (this) {
                                List<String> indexed = this.generatorsByChunk.getOrDefault(coord, List.of());
                                for (StoredGenerator row : rows) {
                                    if (!indexed.contains(row.location())) continue;
                                    Generator generator = this.getGenerator(row.generatorId());
                                    if (generator == null) continue;
                                    Location location = LocationUtils.deserialize(row.location());
                                    if (location.getWorld() != world) continue;
                                    // A query started before a placement, upgrade or removal must not replace live state.
                                    ActiveGenerator candidate = new ActiveGenerator(row.owner(),
                                            location, generator, row.timer(), row.corrupted());
                                    if (this.activeGenerators.putIfAbsent(row.location(), candidate) == null) {
                                        this.addToBucket(candidate);
                                    }
                                }
                                NextGens.LOADED_CHUNKS.add(coord);
                            }
                        } finally {
                            this.loadingChunks.remove(coord);
                        }
                    });
                } catch (RuntimeException ex) {
                    this.loadingChunks.remove(coord);
                    Logger.warning("Failed to schedule generator loading; the chunk can be retried");
                }
            });
        } catch (SQLException | RuntimeException ex) {
            this.loadingChunks.remove(coord);
            Logger.warning("Failed to load generators; the chunk can be retried");
        }
    }

    public void loadChunkCoords() {
        Map<ChunkCoord, List<String>> index = new HashMap<>();
        Map<UUID, Set<String>> counts = new HashMap<>();
        int skipped = 0;
        String query = "SELECT owner, location FROM " + DatabaseManager.GENERATOR_TABLE;
        try (Connection connection = this.dbm.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                try {
                    String ownerString = result.getString("owner");
                    if (ownerString == null) throw new IllegalArgumentException("Missing generator owner");
                    UUID owner = UUID.fromString(ownerString);
                    String serialized = result.getString("location");
                    ChunkCoord coord = ChunkCoord.fromSerializedLocation(serialized);
                    counts.computeIfAbsent(owner, k -> new HashSet<>()).add(serialized);
                    index.computeIfAbsent(coord, k -> new ArrayList<>()).add(serialized);
                } catch (IllegalArgumentException ex) {
                    skipped++;
                }
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to load the generator index; startup aborted", ex);
        }
        Map<ChunkCoord, Set<String>> pendingRemovals = this.dbm.loadPendingRemovals();
        synchronized (this) {
            index.forEach((coord, locations) -> this.generatorsByChunk.put(coord, List.copyOf(locations)));
            counts.forEach((owner, locations) -> this.generatorCount.computeIfAbsent(owner, k -> ConcurrentHashMap.newKeySet()).addAll(locations));
            pendingRemovals.forEach((coord, locations) -> this.pendingRemovalsByChunk.computeIfAbsent(coord, k -> ConcurrentHashMap.newKeySet()).addAll(locations));
            this.chunkIndexReady = true;
        }
        if (skipped != 0) Logger.warning("Skipped " + skipped + " invalid generator index rows");
        Logger.info("Successfully indexed generators in " + index.size() + " chunks (" + pendingRemovals.size() + " chunks with pending removals)!");
    }

    public void addChunkCoord(ActiveGenerator active) {
        addChunkCoord(active.getLocation());
    }

    public synchronized void addChunkCoord(Location location) {
        if (location == null) return;

        ChunkCoord coord = ChunkCoord.fromLocation(location);
        String serialized = LocationUtils.serialize(location);
        this.generatorsByChunk.compute(coord, (key, locations) -> {
            if (locations != null && locations.contains(serialized)) return locations;
            List<String> updated = new ArrayList<>(locations == null ? List.of() : locations);
            updated.add(serialized);
            return List.copyOf(updated);
        });
    }

    public void removeChunkCoord(ActiveGenerator active) {
        removeChunkCoord(active.getLocation());
    }

    public synchronized void removeChunkCoord(Location location) {
        if (location == null) return;
        this.removeChunkCoord(ChunkCoord.fromLocation(location), LocationUtils.serialize(location));
    }

    private synchronized void removeChunkCoord(ChunkCoord coord, String serialized) {
        this.generatorsByChunk.computeIfPresent(coord, (key, locations) -> {
            List<String> updated = new ArrayList<>(locations);
            updated.removeIf(serialized::equals);
            return updated.isEmpty() ? null : List.copyOf(updated);
        });
    }

    public Map<ChunkCoord, List<String>> getGeneratorsByChunk() {
        return this.generatorsByChunk;
    }

    public void saveActiveGenerator(ActiveGenerator active) {
        if (active != null && this.getActiveGenerator(active.getLocation()) == active) {
            this.dbm.saveGenerator(active);
        }
    }

    public void saveActiveGenerator() {
        this.dbm.saveGenerator(this.activeGenerators.values());
    }

    public synchronized void loadGenerators() {
        // Clear the generators map
        this.generatorMap.clear();
        // log message
        Logger.info("Starting to load all generators...");
        // load all generators files inside the 'generators' directory
        File directory = this.getMainDirectory();
        if (directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    this.loadGenerators(YamlConfiguration.loadConfiguration(file));
                }
            }
            // load generator from 'generators.yml'
            this.loadGenerators(NextGens.GENERATORS_CONFIG.getConfig());
            this.recomputeOfflineFlag();
            // send log message
            Logger.info("Successfully loaded " + this.generatorMap.size() + " generators!");
        } else {
            directory.mkdirs();
            // generate default files
            Logger.info("Creating default files for per-file generators system...");
            NextGens.getInstance().saveResource("generators/elemental_generators.yml", true);
            Logger.info("Successfully created 'generators/elemental_generators.yml' file");
            NextGens.getInstance().saveResource("generators/orion_generators.yml", true);
            Logger.info("Successfully created 'generators/orion_generators.yml' file");
            // load back the generator
            this.loadGenerators();
        }
    }

    private void loadGenerators(FileConfiguration config) {
        // get all sections on the config
        for (String id : config.getKeys(false)) {
            ConfigurationSection section = config.getConfigurationSection(id);
            if (section == null) {
                continue;
            }
            // load the generator
            this.loadGenerators(id, section);
        }
    }

    private void loadGenerators(String id, ConfigurationSection section) {
        // get all data
        String displayName = section.getString("display-name");
        int interval = section.getInt("interval");
        boolean corrupted = section.getBoolean("corrupted.enabled");
        double fixCost = section.getDouble("corrupted.cost");
        double corruptChance = section.getDouble("corrupted.chance");
        String nextTier = section.getString("upgrade.next-generator");
        double upgradeCost = section.getDouble("upgrade.upgrade-cost");
        // online only options
        Boolean onlineOnly;
        if (section.get("online-only") == null) {
            onlineOnly = null;
        } else {
            onlineOnly = section.getBoolean("online-only");
        }

        ConfigurationSection itemSection = section.getConfigurationSection("item");
        if (itemSection == null) {
            Logger.warning("Failed to load generator '" + id + "'");
            Logger.warning("Reason: There is no generator item configuration!");
            return;
        }
        ItemBuilder builder = ItemBuilder.fromConfig(itemSection);
        if (builder == null) {
            Logger.warning("Failed to load generator '" + id + "'");
            Logger.warning("Reason: Failed to load the generator item configuration!");
            return;
        }
        ItemStack item = builder.build();

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        String modelItemString = section.getString("item.item-model");
        if (modelItemString != null) {
            String[] parts = modelItemString.split(":", 2);
            if (parts.length == 2) {
                NamespacedKey modelItem = new NamespacedKey(parts[0], parts[1]);
                meta.setItemModel(modelItem);
                item.setItemMeta(meta);
            } else {
                Logger.warning("Invalid model item format for generator " + id);
            }
        }

        List<Drop> drops = new ArrayList<>();

        if (section.isConfigurationSection("drops")) {
            for (String key : section.getConfigurationSection("drops").getKeys(false)) {
                ConfigurationSection dropSection = section.getConfigurationSection("drops." + key);
                if (dropSection == null) {
                    continue;
                }
                try {
                    Drop drop = Drop.fromConfig(id, key, dropSection);
                    if (drop == null) {
                        Logger.warning("Failed to load drop " + key + " for generator " + id);
                        continue;
                    }
                    drops.add(drop);
                } catch (Exception e) {
                    Logger.warning("Exception while loading drop '" + key + "' for generator '" + id + "': " + e.getMessage());
                    throw new RuntimeException(e);
                }
            }
        }

        List<GensRequirement> placeRequirements = this.loadRequirement(section, "place-requirements");
        List<GensRequirement> upgradeRequirements = this.loadRequirement(section, "upgrade-requirements");

        Generator generator = new Generator(id, displayName, interval, item, Generator.wrapDrops(drops), nextTier, upgradeCost,
                corrupted, fixCost, corruptChance, onlineOnly, placeRequirements, upgradeRequirements);

        // call the custom event
        GeneratorLoadEvent loadEvent = new GeneratorLoadEvent(generator);
        Bukkit.getPluginManager().callEvent(loadEvent);
        if (loadEvent.isCancelled()) {
            return;
        }
        // store it on the map
        this.generatorMap.put(id, generator);
        // send log message
        Logger.info("Loaded generator '" + id + "'");
    }

    private List<GensRequirement> loadRequirement(ConfigurationSection section, String path) {
        List<GensRequirement> requirements = new ArrayList<>();
        if (section.isConfigurationSection(path)) {
            for (String key : section.getConfigurationSection(path).getKeys(false)) {
                String type = section.getString(path + "." + key + ".type", "DUMMY");
                String message = section.getString(path + "." + key + ".message", "&cYou don't have the requirement to do this!");
                switch (type.toUpperCase()) {
                    case "PERMISSION" -> {
                        String permission = section.getString(path + "." + key + ".permission");
                        requirements.add(new PermissionRequirement(message, permission));
                    }
                    case "PLACEHOLDER" -> {
                        String placeholder = section.getString(path + "." + key + ".placeholder");
                        String value = section.getString(path + "." + key + ".value");
                        requirements.add(new PlaceholderRequirement(message, placeholder, value));
                    }
                }
            }
        }
        return requirements;
    }

    public void refreshActiveGenerator() {
        for (ActiveGenerator active : this.activeGenerators.values()) {
            if (active.getGenerator() == null) {
                this.fixGenerator(active);
                continue;
            }
            // get the new generator
            Generator refreshed = this.getGenerator(active.getGenerator().id());
            // if the refreshed is not null
            if (refreshed != null) {
                // refresh it
                active.setGenerator(refreshed);
            }
        }
    }

    private void fixGenerator(ActiveGenerator active) {
        if (active.getGenerator() != null) {
            return;
        }
        for (Generator generator : this.generatorMap.values()) {
            if (active.getLocation().getBlock().getType() == generator.item().getType()) {
                active.setGenerator(generator);
                break;
            }
        }
    }

    private File getMainDirectory() {
        return new File(NextGens.getInstance().getDataFolder() + File.separator + "generators");
    }

}
