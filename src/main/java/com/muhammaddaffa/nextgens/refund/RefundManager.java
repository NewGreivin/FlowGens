package com.muhammaddaffa.nextgens.refund;

import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.mdlib.task.handleTask.HandleTask;
import com.muhammaddaffa.mdlib.utils.Common;
import com.muhammaddaffa.mdlib.utils.Config;
import com.muhammaddaffa.mdlib.utils.Placeholder;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.generators.Generator;
import com.muhammaddaffa.nextgens.generators.managers.GeneratorManager;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.LongSupplier;

public class RefundManager {

    private static final String DEFAULT_REMINDER = "&6[NextGens] &aYou have pending generators to be given to you: &f{generators}&r&a, free up at least &f{slots} &aslots in your inventory to receive the generators.";

    private final Map<UUID, List<String>> itemMap = new HashMap<>();
    private final Map<UUID, Long> nextReminder = new HashMap<>();
    private final Set<UUID> scheduled = new HashSet<>();
    private final Set<UUID> dirtyPlayers = new HashSet<>();
    private final Set<String> missingGenerators = new HashSet<>();
    private final GeneratorManager generatorManager;
    private final LongSupplier clock;
    private HandleTask task;
    private boolean saveDirty;
    private boolean stopped;

    public RefundManager(GeneratorManager generatorManager) {
        this(generatorManager, System::currentTimeMillis);
    }

    RefundManager(GeneratorManager generatorManager, LongSupplier clock) {
        this.generatorManager = generatorManager;
        this.clock = clock;
    }

    public void delayedGiveGeneratorItem(UUID uuid, String id) {
        refundGenerators(uuid, List.of(id));
    }

    public synchronized void giveGeneratorItems(Player player, Generator generator, int amount) {
        int remaining = Math.max(1, amount);
        if (!stopped && player.isOnline() && canAccessInventory(player)) {
            remaining = addToInventory(player, generator.createItem(remaining));
        }
        if (remaining > 0) {
            refundGenerators(player.getUniqueId(), Collections.nCopies(remaining, generator.id()));
        }
    }

    public synchronized void giveGeneratorItems(Player player, List<Generator> generators) {
        if (generators.isEmpty()) {
            return;
        }
        // Group identical generator types so addItem runs once per type instead of once per block.
        Map<String, Generator> byId = new LinkedHashMap<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Generator generator : generators) {
            if (generator == null) continue;
            byId.putIfAbsent(generator.id(), generator);
            counts.merge(generator.id(), 1, Integer::sum);
        }
        List<String> refunds = new ArrayList<>();
        boolean deliver = !stopped && player.isOnline() && canAccessInventory(player);
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(counts.entrySet());
        int processed = 0;
        try {
            for (Map.Entry<String, Integer> entry : entries) {
                String id = entry.getKey();
                int amount = entry.getValue();
                int remaining = deliver ? addToInventory(player, byId.get(id).createItem(amount)) : amount;
                if (remaining > 0) {
                    refunds.addAll(Collections.nCopies(remaining, id));
                }
                processed++;
            }
        } finally {
            for (int i = processed; i < entries.size(); i++) {
                Map.Entry<String, Integer> entry = entries.get(i);
                refunds.addAll(Collections.nCopies(entry.getValue(), entry.getKey()));
            }
            if (!refunds.isEmpty()) {
                refundGenerators(player.getUniqueId(), refunds);
            }
        }
    }

    private boolean canAccessInventory(Player player) {
        if (!ExecutorManager.isFolia()) {
            return Bukkit.isPrimaryThread();
        }
        try {
            return (boolean) Bukkit.class.getMethod("isOwnedByCurrentRegion", Entity.class).invoke(null, player);
        } catch (ReflectiveOperationException exception) {
            return false;
        }
    }

    private int addToInventory(Player player, ItemStack stack) {
        return player.getInventory().addItem(stack).values().stream()
                .mapToInt(ItemStack::getAmount).sum();
    }

    public synchronized void refundGenerators(UUID uuid, List<String> ids) {
        if (ids.isEmpty()) {
            return;
        }
        itemMap.computeIfAbsent(uuid, key -> new ArrayList<>()).addAll(ids);
        savePlayerData(uuid);
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            giveItemOnJoin(player);
        }
    }

    public synchronized void start() {
        if (task != null) {
            return;
        }
        stopped = false;
        task = ExecutorManager.getProvider().syncTimer(1L, 20L, this::checkOnlinePlayers);
    }

    public synchronized void stop() {
        stopped = true;
        if (task != null) {
            task.cancel();
            task = null;
        }
        flushPendingSaves();
        scheduled.clear();
        nextReminder.clear();
    }

    private synchronized void checkOnlinePlayers() {
        flushPendingSaves();
        for (UUID uuid : List.copyOf(itemMap.keySet())) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                giveItemOnJoin(player);
            }
        }
    }

    public synchronized void giveItemOnJoin(Player player) {
        UUID uuid = player.getUniqueId();
        if (stopped || !itemMap.containsKey(uuid) || !scheduled.add(uuid)) {
            return;
        }
        Runnable delivery = () -> {
            try {
                deliver(player);
            } finally {
                finishDelivery(uuid);
            }
        };
        try {
            if (ExecutorManager.isFolia()) {
                Object scheduler = player.getClass().getMethod("getScheduler").invoke(player);
                boolean accepted = (boolean) Class.forName("io.papermc.paper.threadedregions.scheduler.EntityScheduler")
                        .getMethod("execute", Plugin.class, Runnable.class, Runnable.class, long.class)
                        .invoke(scheduler, NextGens.getInstance(), delivery, (Runnable) () -> finishDelivery(uuid), 1L);
                if (!accepted) {
                    finishDelivery(uuid);
                }
            } else {
                ExecutorManager.getProvider().sync(delivery);
            }
        } catch (ReflectiveOperationException | RuntimeException exception) {
            finishDelivery(uuid);
            NextGens.getInstance().getLogger().warning("Could not schedule generator refunds for " + uuid + ": " + exception);
        }
    }

    private synchronized void finishDelivery(UUID uuid) {
        scheduled.remove(uuid);
    }

    private synchronized void deliver(Player player) {
        UUID uuid = player.getUniqueId();
        List<String> pending = itemMap.get(uuid);
        if (stopped || !player.isOnline() || pending == null || pending.isEmpty()) {
            return;
        }
        Map<String, Integer> remaining = new LinkedHashMap<>();
        pending.forEach(id -> remaining.merge(id, 1, Integer::sum));
        List<String> names = new ArrayList<>();
        int slots = 0;
        boolean changed = false;
        try {
            for (Map.Entry<String, Integer> entry : remaining.entrySet()) {
                String id = entry.getKey();
                Generator generator = generatorManager.getGenerator(id);
                if (generator == null) {
                    if (missingGenerators.add(id)) {
                        NextGens.getInstance().getLogger().warning("Generator with ID '" + id + "' not found; keeping its refunds pending.");
                    }
                    continue;
                }
                missingGenerators.remove(id);
                int amount = entry.getValue();
                ItemStack stack = generator.createItem(amount);
                int stackLimit = Math.max(1, Math.min(stack.getMaxStackSize(), player.getInventory().getMaxStackSize()));
                int leftover = addToInventory(player, stack);
                entry.setValue(leftover);
                changed |= leftover != amount;
                if (leftover > 0) {
                    names.add("&f" + leftover + " " + generator.displayName());
                    slots += (leftover - 1) / stackLimit + 1;
                }
            }
        } finally {
            if (changed) {
                List<String> retained = new ArrayList<>();
                remaining.forEach((id, amount) -> retained.addAll(Collections.nCopies(amount, id)));
                if (retained.isEmpty()) {
                    itemMap.remove(uuid);
                    nextReminder.remove(uuid);
                } else {
                    itemMap.put(uuid, retained);
                }
                savePlayerData(uuid);
            }
        }
        long now = clock.getAsLong();
        if (!names.isEmpty() && now >= nextReminder.getOrDefault(uuid, 0L)) {
            nextReminder.put(uuid, now + 60_000L);
            Placeholder placeholders = new Placeholder()
                    .add("{generators}", String.join("&r&f, ", names))
                    .add("{slots}", slots);
            if (NextGens.DEFAULT_CONFIG.getConfig().contains("messages.pending-refund")) {
                NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.pending-refund", placeholders);
            } else {
                Common.sendMessage(player, DEFAULT_REMINDER, placeholders);
            }
        }
    }

    public synchronized void load() {
        FileConfiguration config = NextGens.DATA_CONFIG.getConfig();
        if (!config.isConfigurationSection("items")) {
            return;
        }
        for (String uuidString : config.getConfigurationSection("items").getKeys(false)) {
            UUID uuid = UUID.fromString(uuidString);
            List<String> generators = config.getStringList("items." + uuidString);
            if (!generators.isEmpty()) {
                itemMap.put(uuid, new ArrayList<>(generators));
            }
        }
    }

    public synchronized void saveAll() {
        Config data = NextGens.DATA_CONFIG;
        FileConfiguration config = data.getConfig();
        config.set("items", null);
        itemMap.forEach((uuid, generators) -> config.set("items." + uuid, new ArrayList<>(generators)));
        data.saveConfig();
        dirtyPlayers.clear();
        saveDirty = false;
    }

    public synchronized void flushPendingSaves() {
        if (!saveDirty || dirtyPlayers.isEmpty()) {
            return;
        }
        Config data = NextGens.DATA_CONFIG;
        FileConfiguration config = data.getConfig();
        for (UUID uuid : dirtyPlayers) {
            List<String> generators = itemMap.get(uuid);
            config.set("items." + uuid, generators == null ? null : new ArrayList<>(generators));
        }
        data.saveConfig();
        dirtyPlayers.clear();
        saveDirty = false;
    }

    private void savePlayerData(UUID uuid) {
        dirtyPlayers.add(uuid);
        saveDirty = true;
        // Coalesce burst overflows onto the 1-second timer while running; flush immediately otherwise.
        if (task == null || stopped) {
            flushPendingSaves();
        }
    }
}
