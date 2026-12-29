package com.muhammaddaffa.nextgens.sell;

import com.muhammaddaffa.mdlib.hooks.VaultEconomy;
import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.mdlib.utils.Common;
import com.muhammaddaffa.mdlib.utils.Placeholder;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.api.GeneratorAPI;
import com.muhammaddaffa.nextgens.api.events.sell.SellCommandUseEvent;
import com.muhammaddaffa.nextgens.api.events.sell.SellEvent;
import com.muhammaddaffa.nextgens.api.events.sell.SellwandUseEvent;
import com.muhammaddaffa.nextgens.events.managers.EventManager;
import com.muhammaddaffa.nextgens.sellwand.models.SellwandData;
import com.muhammaddaffa.nextgens.users.models.User;
import com.muhammaddaffa.nextgens.users.UserManager;
import com.muhammaddaffa.nextgens.utils.SellData;
import com.muhammaddaffa.nextgens.utils.Utils;
import com.muhammaddaffa.nextgens.utils.VisualAction;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import net.milkbowl.vault.economy.EconomyResponse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class SellManager {

    private static final long DIRTY_USER_FLUSH_TICKS = 100L;

    private final UserManager userManager;
    private final EventManager eventManager;
    private final Set<Inventory> activeSales = ConcurrentHashMap.newKeySet();
    private final Set<UUID> dirtyUsers = ConcurrentHashMap.newKeySet();
    private final AtomicBoolean dirtyFlushScheduled = new AtomicBoolean(false);

    public SellManager(UserManager userManager, EventManager eventManager) {
        this.userManager = userManager;
        this.eventManager = eventManager;
    }

    public boolean sell(Player player, ItemStack stack) {
        if (NextGens.STOPPING || player == null || stack == null || stack.getAmount() <= 0) {
            return false;
        }
        GeneratorAPI api = NextGens.getApi();
        Double worth = api.getWorth(stack);
        if (worth == null || !Double.isFinite(worth) || worth <= 0) {
            return false;
        }

        User user = this.userManager.getUser(player);
        if (user == null) {
            return false;
        }
        int amount = stack.getAmount();
        SellData initialData = SellDataCalculator.calculateSellData(player, user, null, worth, amount);
        SellCommandUseEvent sellEvent = new SellCommandUseEvent(player, user, initialData);
        Bukkit.getPluginManager().callEvent(sellEvent);
        if (sellEvent.isCancelled()) {
            return false;
        }

        SellData data = sellEvent.getSellData();
        if (data == null || !Double.isFinite(data.getTotalValue()) || data.getTotalValue() <= 0) {
            return false;
        }
        if (stack.getAmount() != amount) {
            return false;
        }

        double value = data.getTotalValue();
        double balanceBefore = getSafeBalance(player);
        boolean paid = false;
        try {
            stack.setAmount(0);
            EconomyResponse response = VaultEconomy.deposit(player, value);
            paid = response != null && response.transactionSuccess();
        } catch (RuntimeException exception) {
            paid = didBalanceIncrease(player, balanceBefore, value);
        } finally {
            if (!paid) {
                stack.setAmount(amount);
            }
        }
        if (!paid) {
            return false;
        }

        user.addEarnings(value);
        user.addItemsSold(data.getTotalItems());
        this.queueUserSave(user);
        return true;
    }

    public SellData performSell(Player player, SellwandData sellwand, Inventory... inventories) {
        return performSell(player, sellwand, false, null, inventories);
    }

    public SellData performSell(Player player, SellwandData sellwand, boolean silent, Inventory... inventories) {
        return performSell(player, sellwand, silent, null, inventories);
    }

    public SellData performSell(Player player, SellwandData sellwand, @Nullable Block block, Inventory... inventories) {
        return performSell(player, sellwand, false, block, inventories);
    }

    public SellData performSell(Player player, SellwandData sellwand, boolean silent, @Nullable Block block, Inventory... inventories) {
        if (NextGens.STOPPING || player == null || inventories == null || inventories.length == 0) {
            return null;
        }
        List<Inventory> reserved = new ArrayList<>();
        try {
            // Event and economy callbacks must not sell the same inventory recursively.
            for (Inventory inventory : new LinkedHashSet<>(Arrays.asList(inventories))) {
                if (inventory == null || !activeSales.add(inventory)) return null;
                reserved.add(inventory);
            }
            return sellInventories(player, sellwand, silent, block, reserved);
        } finally {
            reserved.forEach(activeSales::remove);
        }
    }

    private SellData sellInventories(Player player, SellwandData sellwand, boolean silent, @Nullable Block block, List<Inventory> inventories) {
        GeneratorAPI api = NextGens.getApi();
        List<SaleItem> items = new ArrayList<>();
        double totalValue = 0.0;
        int totalItems = 0;

        // Aggregate sellable items
        for (Inventory inventory : inventories) {
            for (int i = 0; i < inventory.getSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                Double worth = api.getWorth(stack);
                // If item is worthless, just skip it
                if (worth == null || !Double.isFinite(worth) || worth <= 0) {
                    continue;
                }
                // Otherwise, we should add it
                totalItems += stack.getAmount();
                totalValue += worth;
                items.add(new SaleItem(inventory, i, stack.clone()));
            }
        }

        if (totalItems == 0) {
            if (!silent) {
                NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.no-sell");
                Utils.bassSound(player);
            }
            return null;
        }

        User user = userManager.getUser(player);
        SellData sellData = SellDataCalculator.calculateSellData(player, user, sellwand, totalValue, totalItems);

        SellEvent sellEvent = (sellwand != null) ? new SellwandUseEvent(player, user, sellData, block)
                : new SellCommandUseEvent(player, user, sellData);

        // Call the event
        Bukkit.getPluginManager().callEvent(sellEvent);
        if (sellEvent.isCancelled()) return null;

        SellData data = sellEvent.getSellData();
        if (data == null || !Double.isFinite(data.getTotalValue()) || data.getTotalValue() < 0) return null;
        // A listener may have changed the inventory while handling the event.
        for (SaleItem item : items) {
            if (!item.stack().equals(item.inventory().getItem(item.slot()))) return null;
        }

        double payout = data.getTotalValue();
        double balanceBefore = payout > 0 ? getSafeBalance(player) : Double.NaN;
        boolean paid = false;
        try {
            for (SaleItem item : items) {
                item.inventory().setItem(item.slot(), null);
            }
            if (payout == 0.0) {
                paid = true;
            } else {
                EconomyResponse response = VaultEconomy.deposit(player, payout);
                paid = response != null && response.transactionSuccess();
            }
            if (!paid) {
                if (!silent) NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.transaction-failed");
                return null;
            }
        } catch (RuntimeException exception) {
            // Guard against buggy economy providers that credit the balance and then throw.
            paid = didBalanceIncrease(player, balanceBefore, payout);
            if (!paid) {
                if (!silent) NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.transaction-failed");
                return null;
            }
        } finally {
            if (!paid) {
                restoreSaleItems(player, items);
            }
        }

        if (!silent) {
            sendSellVisual(player, data);
        }

        // Update user statistics
        user.addEarnings(payout);
        user.addItemsSold(data.getTotalItems());
        if (sellwand != null) {
            user.addSellwandSell(1);
        } else {
            user.addNormalSell(1);
        }

        // Save user data asynchronously
        this.dirtyUsers.remove(user.getUniqueId());
        ExecutorManager.getProvider().async(() -> NextGens.getInstance().getUserRepository().saveUser(user));

        return data;
    }

    private void restoreSaleItems(Player player, List<SaleItem> items) {
        for (SaleItem item : items) {
            ItemStack restored = item.stack().clone();
            ItemStack current = item.inventory().getItem(item.slot());
            if (current == null || current.getType() == Material.AIR) {
                item.inventory().setItem(item.slot(), restored);
                continue;
            }
            // Never overwrite an item placed into the slot during an economy callback.
            Map<Integer, ItemStack> overflow = item.inventory().addItem(restored);
            for (ItemStack leftover : overflow.values()) {
                if (leftover == null || leftover.getType() == Material.AIR || leftover.getAmount() <= 0) {
                    continue;
                }
                Map<Integer, ItemStack> playerOverflow = (item.inventory() == player.getInventory())
                        ? Map.of(0, leftover)
                        : player.getInventory().addItem(leftover);
                for (ItemStack dropped : playerOverflow.values()) {
                    if (dropped != null && dropped.getType() != Material.AIR && dropped.getAmount() > 0 && player.isOnline()) {
                        player.getWorld().dropItemNaturally(player.getLocation(), dropped);
                    }
                }
            }
        }
    }

    private double getSafeBalance(Player player) {
        try {
            return VaultEconomy.getBalance(player);
        } catch (RuntimeException ignored) {
            return Double.NaN;
        }
    }

    private boolean didBalanceIncrease(Player player, double balanceBefore, double expectedPayout) {
        if (!Double.isFinite(balanceBefore) || !Double.isFinite(expectedPayout) || expectedPayout <= 0) {
            return false;
        }
        double balanceAfter = getSafeBalance(player);
        return Double.isFinite(balanceAfter) && (balanceAfter - balanceBefore) >= (expectedPayout - 1e-6);
    }

    private void queueUserSave(User user) {
        if (user == null) {
            return;
        }
        this.dirtyUsers.add(user.getUniqueId());
        if (!NextGens.STOPPING && this.dirtyFlushScheduled.compareAndSet(false, true)) {
            try {
                ExecutorManager.getProvider().asyncLater(DIRTY_USER_FLUSH_TICKS, this::flushDirtyUsersAsync);
            } catch (RuntimeException ex) {
                this.dirtyFlushScheduled.set(false);
            }
        }
    }

    private void flushDirtyUsersAsync() {
        try {
            this.flushDirtyUsersNow();
        } finally {
            this.dirtyFlushScheduled.set(false);
            if (!NextGens.STOPPING && !this.dirtyUsers.isEmpty() && this.dirtyFlushScheduled.compareAndSet(false, true)) {
                try {
                    ExecutorManager.getProvider().asyncLater(DIRTY_USER_FLUSH_TICKS, this::flushDirtyUsersAsync);
                } catch (RuntimeException ex) {
                    this.dirtyFlushScheduled.set(false);
                }
            }
        }
    }

    public void flushDirtyUsersNow() {
        if (this.dirtyUsers.isEmpty()) {
            return;
        }
        List<User> batch = new ArrayList<>();
        for (UUID uuid : List.copyOf(this.dirtyUsers)) {
            if (this.dirtyUsers.remove(uuid)) {
                User user = this.userManager.getUser(uuid);
                if (user != null) {
                    batch.add(user);
                }
            }
        }
        if (!batch.isEmpty()) {
            NextGens.getInstance().getUserRepository().saveUsers(batch);
        }
    }

    private record SaleItem(Inventory inventory, int slot, ItemStack stack) { }

    private void sendSellVisual(Player player, SellData data) {
        FileConfiguration config = NextGens.DEFAULT_CONFIG.getConfig();
        VisualAction.send(player, config, "sell-options", new Placeholder()
                .add("{amount}", Common.digits(data.getTotalItems()))
                .add("{amount_formatted}", Utils.formatBalance(data.getTotalItems()))
                .add("{value}", Common.digits(data.getTotalValue()))
                .add("{value_formatted}", Utils.formatBalance((long) data.getTotalValue()))
                .add("{multiplier}", Common.digits(data.getMultiplier())));
    }

}
