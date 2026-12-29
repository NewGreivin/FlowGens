package com.muhammaddaffa.nextgens.autosell;

import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.users.models.User;
import com.muhammaddaffa.nextgens.users.UserManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;

public record AutosellManager(
        UserManager userManager
) {

    private static final Method PLAYER_GET_SCHEDULER;
    private static final Method ENTITY_SCHEDULER_EXECUTE;

    static {
        Method getScheduler = null;
        Method execute = null;
        if (ExecutorManager.isFolia()) {
            try {
                getScheduler = Player.class.getMethod("getScheduler");
                execute = Class.forName("io.papermc.paper.threadedregions.scheduler.EntityScheduler")
                        .getMethod("execute", Plugin.class, Runnable.class, Runnable.class, long.class);
            } catch (ReflectiveOperationException ignored) {
            }
        }
        PLAYER_GET_SCHEDULER = getScheduler;
        ENTITY_SCHEDULER_EXECUTE = execute;
    }

    public void startTask() {
        ExecutorManager.getProvider().syncTimer(20L, 20L, () -> {
            if (NextGens.STOPPING) {
                return;
            }
            int defaultInterval = Math.max(1, NextGens.DEFAULT_CONFIG.getConfig().getInt("autosell.inventory-interval", 20));
            boolean folia = ExecutorManager.isFolia();

            for (Player player : Bukkit.getOnlinePlayers()) {
                User user = this.userManager.getUser(player);
                if (user == null || !user.isToggleInventoryAutoSell()) {
                    if (user != null) {
                        user.setInterval(0);
                    }
                    continue;
                }
                if (folia) {
                    this.dispatchFoliaTick(player, defaultInterval);
                } else {
                    this.tickPlayer(player, defaultInterval);
                }
            }
        });
    }

    private void dispatchFoliaTick(Player player, int defaultInterval) {
        if (PLAYER_GET_SCHEDULER == null || ENTITY_SCHEDULER_EXECUTE == null) {
            return;
        }
        try {
            Object scheduler = PLAYER_GET_SCHEDULER.invoke(player);
            ENTITY_SCHEDULER_EXECUTE.invoke(
                    scheduler,
                    NextGens.getInstance(),
                    (Runnable) () -> this.tickPlayer(player, defaultInterval),
                    null,
                    1L
            );
        } catch (ReflectiveOperationException | RuntimeException exception) {
            NextGens.getInstance().getLogger().warning("Could not schedule inventory autosell for "
                    + player.getUniqueId() + ": " + exception);
        }
    }

    private void tickPlayer(Player player, int defaultInterval) {
        if (NextGens.STOPPING || !player.isOnline()) {
            return;
        }
        User user = this.userManager.getUser(player);
        if (user == null || !user.isToggleInventoryAutoSell()) {
            if (user != null) {
                user.setInterval(0);
            }
            return;
        }
        int sellInterval = Autosell.resolveInventoryInterval(player, defaultInterval);
        if (sellInterval <= 0) {
            user.setInterval(0);
            return;
        }
        user.updateInterval(1);
        if (user.getInterval() >= sellInterval) {
            user.setInterval(0);
            NextGens.getInstance().getSellManager().performSell(player, null, true, player.getInventory());
        }
    }

}
