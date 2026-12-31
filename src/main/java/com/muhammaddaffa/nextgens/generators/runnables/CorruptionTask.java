package com.muhammaddaffa.nextgens.generators.runnables;

import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.mdlib.utils.Placeholder;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.api.events.generators.GeneratorCorruptedEvent;
import com.muhammaddaffa.nextgens.generators.ActiveGenerator;
import com.muhammaddaffa.nextgens.generators.Generator;
import com.muhammaddaffa.nextgens.generators.managers.GeneratorManager;
import com.muhammaddaffa.nextgens.utils.GensRunnable;
import com.muhammaddaffa.nextgens.utils.Settings;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class CorruptionTask extends GensRunnable {

    private static CorruptionTask runnable;

    public static void start(GeneratorManager generatorManager) {
        if (runnable != null) {
            runnable.cancel();
            runnable = null;
        }
        // set back the runnable
        runnable = new CorruptionTask(generatorManager);
        // run the task
        runnable.runTaskTimerAsynchronously(NextGens.getInstance(), 20L, 20L);
    }

    public static int getTimeLeft() {
        if (runnable == null) {
            return -1;
        }
        return runnable.getCorruptionTime() - runnable.getTimer();
    }

    public static CorruptionTask getInstance() {
        return runnable;
    }

    private final GeneratorManager generatorManager;
    public CorruptionTask(GeneratorManager generatorManager) {
        this.generatorManager = generatorManager;
    }

    private volatile int timer;

    @Override
    public void run() {
        if (NextGens.STOPPING || !Settings.CORRUPTION_ENABLED) {
            return;
        }
        this.timer++;
        if (this.timer >= this.getCorruptionTime()) {
            this.timer = 0;
            this.corruptGenerators();
        }
    }

    public void corruptGenerators() {
        if (NextGens.STOPPING) {
            return;
        }
        List<ActiveGenerator> rolled = new ArrayList<>();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (ActiveGenerator active : this.getPossiblyInfectedGenerators()) {
            Generator generator = active.getGenerator();
            if (generator == null || !generator.corrupted()) {
                continue;
            }
            double chance = generator.corruptChance();
            if (chance <= 0) {
                continue;
            }
            if (chance >= 100.0 || random.nextDouble(100.0) < chance) {
                rolled.add(active);
            }
        }
        if (rolled.isEmpty()) {
            return;
        }

        // Batch all corruption events and the final broadcast into a single sync execution
        // so high generator counts do not enqueue thousands of tasks and the broadcast count is exact.
        ExecutorManager.getProvider().sync(() -> {
            if (NextGens.STOPPING) {
                return;
            }
            int actuallyCorrupted = 0;
            for (ActiveGenerator active : rolled) {
                if (NextGens.STOPPING) {
                    break;
                }
                Generator generator = active.getGenerator();
                if (generator == null ||
                        !generator.corrupted() ||
                        active.isCorrupted() ||
                        this.generatorManager.getActiveGenerator(active.getLocation()) != active) {
                    continue;
                }
                if (Settings.CORRUPTION_ONLINE_ONLY) {
                    Player player = Bukkit.getPlayer(active.getOwner());
                    if (player == null || !player.isOnline()) {
                        continue;
                    }
                }
                GeneratorCorruptedEvent corruptedEvent = new GeneratorCorruptedEvent(generator, active);
                Bukkit.getPluginManager().callEvent(corruptedEvent);
                if (!corruptedEvent.isCancelled()) {
                    active.setCorrupted(true);
                    actuallyCorrupted++;
                    this.generatorManager.saveActiveGenerator(active);
                }
            }
            if (actuallyCorrupted > 0) {
                Settings.CORRUPTION_BROADCAST.broadcast(new Placeholder()
                        .add("{amount}", actuallyCorrupted));
            }
        });
    }

    private List<ActiveGenerator> getPossiblyInfectedGenerators() {
        int percentage = Math.max(0, Math.min(100, Settings.CORRUPTION_PERCENTAGE));
        if (percentage <= 0) {
            return List.of();
        }
        Set<String> blacklisted = new HashSet<>(Settings.CORRUPTION_BLACKLISTED_GENERATORS);
        List<ActiveGenerator> eligible = new ArrayList<>();
        for (ActiveGenerator active : this.generatorManager.getActiveGenerator()) {
            if (active.isCorrupted()) {
                continue;
            }
            Generator generator = active.getGenerator();
            if (generator == null || !generator.corrupted() || blacklisted.contains(generator.id())) {
                continue;
            }
            eligible.add(active);
        }
        if (eligible.isEmpty()) {
            return List.of();
        }
        int totalInfected = (int) ((long) eligible.size() * percentage / 100);
        if (totalInfected <= 0) {
            return List.of();
        }
        Collections.shuffle(eligible);
        return eligible.subList(0, Math.min(totalInfected, eligible.size()));
    }

    public int getTimer() {
        return timer;
    }

    public int getCorruptionTime() {
        return (int) Math.max(1L, TimeUnit.MINUTES.toSeconds(Settings.CORRUPTION_INTERVAL));
    }

}
