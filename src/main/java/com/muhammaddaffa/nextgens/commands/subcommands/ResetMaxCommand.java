package com.muhammaddaffa.nextgens.commands.subcommands;

import com.muhammaddaffa.mdlib.commands.args.ArgSuggester;
import com.muhammaddaffa.mdlib.commands.args.builtin.StringArg;
import com.muhammaddaffa.mdlib.commands.commands.RoutedCommand;
import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.mdlib.utils.Logger;
import com.muhammaddaffa.mdlib.utils.Placeholder;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.generators.managers.GeneratorManager;
import com.muhammaddaffa.nextgens.users.UserManager;
import com.muhammaddaffa.nextgens.users.models.User;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ResetMaxCommand {

    public static void handle(RoutedCommand.CommandPlan plan, UserManager userManager, GeneratorManager generatorManager) {
        plan.perm("nextgens.admin")
                .arg("target", new StringArg(), ArgSuggester.ofDynamic((sender, prefix) -> {
                    List<String> suggestions = new ArrayList<>();
                    suggestions.add("all");
                    for (Player online : Bukkit.getOnlinePlayers()) {
                        suggestions.add(online.getName());
                    }
                    return suggestions;
                }))
                .exec((sender, ctx) -> {
                    String target = ctx.get("target", String.class);
                    if (target == null || target.isBlank() || NextGens.STOPPING) {
                        return;
                    }

                    if (target.equalsIgnoreCase("all")) {
                        // Reset all cached users in memory first, then persist with one bulk SQL UPDATE.
                        for (User user : userManager.getUsers()) {
                            if (user != null && user.getBonus() != 0) {
                                user.setBonus(0);
                            }
                        }
                        ExecutorManager.getProvider().async(() -> {
                            try {
                                NextGens.getInstance().getUserRepository().resetAllBonus();
                            } catch (SQLException | RuntimeException ex) {
                                Logger.severe("Failed to reset bonus generators globally: " + ex.getMessage());
                                ex.printStackTrace();
                                return;
                            }
                            if (!NextGens.STOPPING) {
                                ExecutorManager.getProvider().sync(() ->
                                        NextGens.DEFAULT_CONFIG.sendMessage(sender, "messages.global-reset"));
                            }
                        });
                        return;
                    }

                    Player player = Bukkit.getPlayerExact(target);
                    if (player == null) {
                        NextGens.DEFAULT_CONFIG.sendMessage(sender, "messages.target-not-found");
                        return;
                    }

                    User user = userManager.getUser(player);
                    user.setBonus(0);
                    // save the user data afterward
                    ExecutorManager.getProvider().async(() -> NextGens.getInstance().getUserRepository().saveUser(user));
                    // send message to the command sender
                    NextGens.DEFAULT_CONFIG.sendMessage(sender, "messages.reset-max", new Placeholder()
                            .add("{player}", player.getName()));
                    // send message to the player
                    NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.max-resetted", new Placeholder()
                            .add("{current}", generatorManager.getGeneratorCount(player))
                            .add("{max}", userManager.getMaxSlot(player)));
                });
    }

}
