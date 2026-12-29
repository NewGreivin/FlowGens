package com.muhammaddaffa.nextgens.utils;

import com.muhammaddaffa.mdlib.hooks.VaultEconomy;
import com.muhammaddaffa.mdlib.utils.Common;
import com.muhammaddaffa.mdlib.utils.Placeholder;
import com.muhammaddaffa.mdlib.xseries.XSound;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.api.events.PlayerCashbackEvent;
import com.muhammaddaffa.nextgens.users.UserManager;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.permissions.PermissionAttachmentInfo;

import java.util.List;

public class Utils {

    private static final FormatBalance formatBalance = new FormatBalance();

    public static ItemStack parsePlaceholderAPI(ItemStack stack) {
        if (stack == null || stack.getItemMeta() == null) {
            return stack;
        }
        ItemMeta meta = stack.getItemMeta();
        // Parse the display name
        if (meta.getDisplayName() != null && !meta.getDisplayName().isEmpty()) {
            meta.setDisplayName(PlaceholderAPI.setPlaceholders(null, meta.getDisplayName()));
        }
        if (meta.getLore() != null && !meta.getLore().isEmpty()) {
            meta.setLore(PlaceholderAPI.setPlaceholders(null, meta.getLore()));
        }
        // Set the item meta
        stack.setItemMeta(meta);
        // Return the item
        return stack;
    }

    public static int[] convertListToIntArray(List<Integer> list) {
        // Create an int array of the same size as the list
        int[] array = new int[list.size()];

        // Populate the int array with values from the list
        for (int i = 0; i < list.size(); i++) {
            array[i] = list.get(i); // Auto-unboxing from Integer to int
        }

        return array;
    }

    public static Inventory replicateInventoryRemoveLastRow(Inventory inventory) {
        // create another inventory
        Inventory cloned = Bukkit.createInventory(null, inventory.getSize() - 9);
        for (int i = 0; i < cloned.getSize(); i++) {
            // clone the item
            cloned.setItem(i, inventory.getItem(i));
        }
        return cloned;
    }

    public static boolean isSimilar(ItemStack one, ItemStack two) {
        if (one == null || two == null) return false;
        ItemMeta oneMeta = one.getItemMeta();
        ItemMeta twoMeta = two.getItemMeta();

        if (one.getType() == two.getType() &&
                (oneMeta != null && twoMeta != null) &&
                oneMeta.getDisplayName().equals(twoMeta.getDisplayName())) {

            if (oneMeta.getLore() == null && twoMeta.getLore() == null) {
                return true;
            }
            return oneMeta.getLore().equals(twoMeta.getLore());
        }
        return false;
    }

    public static void performCashback(Player player, UserManager userManager, double amount) {
        if (player == null || userManager == null || !Double.isFinite(amount) || amount <= 0) {
            return;
        }
        // get the cashback for player (clamped to [0, 100])
        int cashback = Utils.getCashback(player);
        // if cashback is 0 or below, skip
        if (cashback <= 0) {
            return;
        }
        var user = userManager.getUser(player);
        // call the custom event
        PlayerCashbackEvent cashbackEvent = new PlayerCashbackEvent(player, user, cashback);
        Bukkit.getPluginManager().callEvent(cashbackEvent);
        // check if event is cancelled
        if (cashbackEvent.isCancelled()) {
            return;
        }
        // clamp final event percentage to [0, 100] to prevent infinite-money exploits
        double rawPercentage = cashbackEvent.getPercentage();
        if (!Double.isFinite(rawPercentage) || rawPercentage <= 0) {
            return;
        }
        double percentage = Math.min(rawPercentage, 100.0);
        // get the cashback amount
        double refund = (amount * percentage) / 100.0;
        if (!Double.isFinite(refund) || refund <= 0) {
            return;
        }
        // give back the money to the player
        VaultEconomy.deposit(player, refund);
        // send the message only if player has notify on
        if (user.isToggleCashback()) {
            NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.cashback", new Placeholder()
                    .add("{amount}", Common.digits(refund))
                    .add("{amount_formatted}", Utils.formatBalance((long) refund))
                    .add("{percentage}", Common.digits(percentage)));
        }
    }

    public static int getCashback(Player player) {
        if (player == null) {
            return 0;
        }
        int cashback = 0;
        String prefix = "nextgens.cashback.";
        for (PermissionAttachmentInfo pai : player.getEffectivePermissions()) {
            String permission = pai.getPermission();
            if (!pai.getValue() || !permission.startsWith(prefix)) {
                continue;
            }
            try {
                int current = Integer.parseInt(permission.substring(prefix.length()));
                if (current > cashback) {
                    cashback = current;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return Math.min(cashback, 100);
    }

    public static String formatBalance(long value) {
        return formatBalance.format(value);
    }

    public static void bassSound(Player player) {
        player.playSound(player.getLocation(), XSound.BLOCK_NOTE_BLOCK_BASS.get(), 1.0f, 2.0f);
    }

}
