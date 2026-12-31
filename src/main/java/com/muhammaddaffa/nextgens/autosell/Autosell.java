package com.muhammaddaffa.nextgens.autosell;

import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;

public class Autosell {

    /**
     * Permissions:
     * nextgens.autosell.inv.(interval in seconds)
     * nextgens.autosell.gens
     */

    public static int getAutosellInventoryInterval(Player player) {
        if (player == null) return 0;
        int interval = 0;
        String prefix = "nextgens.autosell.inv.";
        for (PermissionAttachmentInfo pai : player.getEffectivePermissions()) {
            String permission = pai.getPermission();
            if (!pai.getValue() || !permission.startsWith(prefix)) continue;
            try {
                int permissionInterval = Integer.parseInt(permission.substring(prefix.length()));
                if (permissionInterval > 0 && (interval == 0 || permissionInterval < interval)) {
                    interval = permissionInterval;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return interval;
    }

    /**
     * Resolves the effective inventory autosell interval (in seconds) in a single permission scan.
     * Lowest positive {@code nextgens.autosell.inv.<n>} wins; otherwise falls back to
     * {@code defaultInterval} if {@code nextgens.autosell.inv} is granted, or {@code -1} if unauthorized.
     */
    public static int resolveInventoryInterval(Player player, int defaultInterval) {
        if (player == null) return -1;
        boolean hasBasePermission = false;
        int minInterval = 0;
        String prefix = "nextgens.autosell.inv.";
        for (PermissionAttachmentInfo pai : player.getEffectivePermissions()) {
            if (!pai.getValue()) continue;
            String permission = pai.getPermission();
            if ("nextgens.autosell.inv".equals(permission)) {
                hasBasePermission = true;
            } else if (permission.startsWith(prefix)) {
                try {
                    int permissionInterval = Integer.parseInt(permission.substring(prefix.length()));
                    if (permissionInterval > 0 && (minInterval == 0 || permissionInterval < minInterval)) {
                        minInterval = permissionInterval;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        if (minInterval > 0) {
            return minInterval;
        }
        return hasBasePermission ? Math.max(1, defaultInterval) : -1;
    }

    public static boolean hasAutosellInventoryPermission(Player player) {
        return resolveInventoryInterval(player, 1) > 0;
    }

    public static boolean hasAutosellGensPermission(Player player) {
        return player.hasPermission("nextgens.autosell.gens");
    }

}
