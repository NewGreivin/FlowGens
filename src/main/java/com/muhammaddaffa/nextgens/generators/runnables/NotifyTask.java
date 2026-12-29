package com.muhammaddaffa.nextgens.generators.runnables;

import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.mdlib.utils.Common;
import com.muhammaddaffa.mdlib.utils.Placeholder;
import com.muhammaddaffa.mdlib.xseries.XSound;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.generators.ActiveGenerator;
import com.muhammaddaffa.nextgens.generators.managers.GeneratorManager;
import com.muhammaddaffa.nextgens.utils.GensRunnable;
import com.muhammaddaffa.nextgens.utils.Settings;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class NotifyTask extends GensRunnable {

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

    private static NotifyTask currentTask;
    private final GeneratorManager generatorManager;

    private NotifyTask(GeneratorManager generatorManager) {
        this.generatorManager = generatorManager;
    }

    public static void start(GeneratorManager generatorManager) {
        if (currentTask != null) {
            currentTask.cancel();
            currentTask = null;
        }
        if (Settings.CORRUPTION_NOTIFY_INTERVAL <= 0) {
            return;
        }

        currentTask = new NotifyTask(generatorManager);
        long intervalTicks = Math.max(20L, TimeUnit.MINUTES.toSeconds(Settings.CORRUPTION_NOTIFY_INTERVAL) * 20L);
        currentTask.runTaskTimerAsynchronously(NextGens.getInstance(), intervalTicks, intervalTicks);
    }

    @Override
    public void run() {
        if (NextGens.STOPPING || !Settings.CORRUPTION_ENABLED) {
            return;
        }

        Map<UUID, Integer> corruptedGeneratorCount = collectCorruptedGenerators();
        if (corruptedGeneratorCount.isEmpty() || NextGens.STOPPING) {
            return;
        }

        ExecutorManager.getProvider().sync(() -> notifyPlayers(corruptedGeneratorCount));
    }

    private Map<UUID, Integer> collectCorruptedGenerators() {
        Map<UUID, Integer> corruptedCount = new HashMap<>();

        for (ActiveGenerator generator : generatorManager.getActiveGenerator()) {
            if (generator.isCorrupted() && generator.getOwner() != null) {
                corruptedCount.merge(generator.getOwner(), 1, Integer::sum);
            }
        }

        return corruptedCount;
    }

    private void notifyPlayers(Map<UUID, Integer> corruptedGeneratorCount) {
        if (NextGens.STOPPING || !Settings.CORRUPTION_ENABLED) {
            return;
        }
        boolean folia = ExecutorManager.isFolia();
        corruptedGeneratorCount.forEach((owner, count) -> {
            Player player = Bukkit.getPlayer(owner);
            if (player != null && player.isOnline()) {
                if (folia) {
                    dispatchFoliaNotification(player, count);
                } else {
                    sendNotification(player, count);
                }
            }
        });
    }

    private void dispatchFoliaNotification(Player player, int corruptedCount) {
        if (PLAYER_GET_SCHEDULER == null || ENTITY_SCHEDULER_EXECUTE == null) {
            return;
        }
        try {
            Object scheduler = PLAYER_GET_SCHEDULER.invoke(player);
            ENTITY_SCHEDULER_EXECUTE.invoke(
                    scheduler,
                    NextGens.getInstance(),
                    (Runnable) () -> sendNotification(player, corruptedCount),
                    null,
                    1L
            );
        } catch (ReflectiveOperationException | RuntimeException exception) {
            NextGens.getInstance().getLogger().warning("Could not schedule corruption notification for "
                    + player.getUniqueId() + ": " + exception);
        }
    }

    private void sendNotification(Player player, int corruptedCount) {
        if (NextGens.STOPPING || !player.isOnline()) {
            return;
        }
        Settings.CORRUPTION_NOTIFY_MESSAGE.send(player, new Placeholder().add("{amount}", Common.digits(corruptedCount)));
        Sound sound = XSound.BLOCK_NOTE_BLOCK_PLING.get();
        if (sound != null) {
            player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
        }
    }

}
