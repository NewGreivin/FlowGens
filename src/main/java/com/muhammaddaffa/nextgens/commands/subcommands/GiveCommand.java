package com.muhammaddaffa.nextgens.commands.subcommands;

import com.muhammaddaffa.mdlib.commands.args.ArgSuggester;
import com.muhammaddaffa.mdlib.commands.args.builtin.IntArg;
import com.muhammaddaffa.mdlib.commands.args.builtin.StringArg;
import com.muhammaddaffa.mdlib.commands.commands.RoutedCommand;
import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.mdlib.utils.Placeholder;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.generators.Generator;
import com.muhammaddaffa.nextgens.generators.managers.GeneratorManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GiveCommand {

    private static final int MAX_GIVE_AMOUNT = 10_000;
    private static final int GIVE_ALL_BATCH_SIZE = 50;

    private static volatile boolean foliaMethodsResolved;
    private static volatile Method playerGetScheduler;
    private static volatile Method entitySchedulerExecute;

    private static void ensureFoliaMethods() {
        if (foliaMethodsResolved) {
            return;
        }
        synchronized (GiveCommand.class) {
            if (foliaMethodsResolved) {
                return;
            }
            if (Bukkit.getServer() != null && ExecutorManager.isFolia()) {
                try {
                    playerGetScheduler = Player.class.getMethod("getScheduler");
                    entitySchedulerExecute = Class.forName("io.papermc.paper.threadedregions.scheduler.EntityScheduler")
                            .getMethod("execute", Plugin.class, Runnable.class, Runnable.class, long.class);
                } catch (ReflectiveOperationException ignored) {
                }
            }
            foliaMethodsResolved = true;
        }
    }

    public static void handle(RoutedCommand.CommandPlan plan, GeneratorManager manager) {
        plan.perm("nextgens.admin")
                .arg("target", new StringArg(), ArgSuggester.ofDynamic((sender, prefix) -> {
                    List<String> suggestions = new ArrayList<>();
                    suggestions.add("all");
                    for (Player online : Bukkit.getOnlinePlayers()) {
                        suggestions.add(online.getName());
                    }
                    return suggestions;
                }))
                .arg("id", new StringArg(), ArgSuggester.ofDynamic((sender, prefix) ->
                        new ArrayList<>(manager.getGeneratorIDs())))
                .argOptional("amount", new IntArg())
                .exec((sender, ctx) -> {
                    if (NextGens.STOPPING) {
                        return;
                    }
                    String targetName = ctx.get("target", String.class);
                    String generatorId = ctx.get("id", String.class);
                    Integer amount = ctx.get("amount", Integer.class);

                    if (targetName == null || targetName.isBlank()) {
                        return;
                    }

                    Generator generator = manager.getGenerator(generatorId);
                    if (generator == null) {
                        NextGens.DEFAULT_CONFIG.sendMessage(sender, "messages.invalid-gen");
                        return;
                    }
                    int actualAmount = normalizeAmount(amount);

                    if (targetName.equalsIgnoreCase("all")) {
                        List<UUID> targets = new ArrayList<>();
                        for (Player online : Bukkit.getOnlinePlayers()) {
                            targets.add(online.getUniqueId());
                        }
                        if (!targets.isEmpty()) {
                            deliverBatch(targets, 0, generator, actualAmount);
                        }
                        NextGens.DEFAULT_CONFIG.sendMessage(sender, "messages.give-all", new Placeholder()
                                .add("{amount}", actualAmount)
                                .add("{gen}", generator.displayName()));
                        return;
                    }

                    Player target = Bukkit.getPlayerExact(targetName);
                    if (target == null) {
                        NextGens.DEFAULT_CONFIG.sendMessage(sender, "messages.target-not-found");
                        return;
                    }

                    giveSingle(target, generator, actualAmount);
                    // send message to the sender
                    NextGens.DEFAULT_CONFIG.sendMessage(sender, "messages.give-gen", new Placeholder()
                            .add("{amount}", actualAmount)
                            .add("{gen}", generator.displayName())
                            .add("{player}", target.getName()));
                });
    }

    static int normalizeAmount(Integer amount) {
        if (amount == null || amount < 1) {
            return 1;
        }
        return Math.min(amount, MAX_GIVE_AMOUNT);
    }

    // Spread bulk /gens give all deliveries across ticks to avoid main-thread spikes at 2,000+ players.
    private static void deliverBatch(List<UUID> targets, int startIndex, Generator generator, int amount) {
        if (NextGens.STOPPING || startIndex >= targets.size()) {
            return;
        }
        int endIndex = Math.min(startIndex + GIVE_ALL_BATCH_SIZE, targets.size());
        boolean folia = ExecutorManager.isFolia();
        for (int i = startIndex; i < endIndex; i++) {
            Player online = Bukkit.getPlayer(targets.get(i));
            if (online == null || !online.isOnline()) {
                continue;
            }
            if (folia) {
                dispatchFoliaGive(online, generator, amount);
            } else {
                giveSingle(online, generator, amount);
            }
        }
        if (endIndex < targets.size() && !NextGens.STOPPING) {
            ExecutorManager.getProvider().syncLater(1L,
                    () -> deliverBatch(targets, endIndex, generator, amount));
        }
    }

    private static void dispatchFoliaGive(Player player, Generator generator, int amount) {
        ensureFoliaMethods();
        if (playerGetScheduler == null || entitySchedulerExecute == null) {
            return;
        }
        try {
            Object scheduler = playerGetScheduler.invoke(player);
            entitySchedulerExecute.invoke(
                    scheduler,
                    NextGens.getInstance(),
                    (Runnable) () -> {
                        if (!NextGens.STOPPING && player.isOnline()) {
                            giveSingle(player, generator, amount);
                        }
                    },
                    null,
                    1L
            );
        } catch (ReflectiveOperationException | RuntimeException exception) {
            NextGens.getInstance().getLogger().warning("Could not schedule /gens give all delivery for "
                    + player.getUniqueId() + ": " + exception);
        }
    }

    private static void giveSingle(Player target, Generator generator, int amount) {
        NextGens.getInstance().getRefundManager().giveGeneratorItems(target, generator, amount);
        NextGens.DEFAULT_CONFIG.sendMessage(target, "messages.receive-gen", new Placeholder()
                .add("{amount}", amount)
                .add("{gen}", generator.displayName()));
    }

}
