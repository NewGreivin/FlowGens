package com.muhammaddaffa.nextgens.commands.subcommands;

import com.muhammaddaffa.mdlib.commands.args.ArgSuggester;
import com.muhammaddaffa.mdlib.commands.args.builtin.StringArg;
import com.muhammaddaffa.mdlib.commands.commands.RoutedCommand;
import com.muhammaddaffa.mdlib.utils.Placeholder;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.generators.managers.GeneratorManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RepairCommand {

    public static void handle(RoutedCommand.CommandPlan plan, GeneratorManager manager) {
        plan.perm("nextgens.admin")
                .arg("player", new StringArg(), ArgSuggester.ofDynamic((sender, prefix) -> {
                    List<String> suggestions = new ArrayList<>();
                    suggestions.add("all");
                    for (Player online : Bukkit.getOnlinePlayers()) {
                        suggestions.add(online.getName());
                    }
                    return suggestions;
                }))
                .exec((sender, ctx) -> {
                    String target = ctx.get("player", String.class);
                    if (target == null || target.isBlank() || NextGens.STOPPING) {
                        return;
                    }

                    if (target.equalsIgnoreCase("all")) {
                        manager.repairAllGeneratorsAsync(() ->
                                NextGens.DEFAULT_CONFIG.sendMessage(sender, "messages.global-repair"));
                        return;
                    }

                    Player player = Bukkit.getPlayerExact(target);
                    if (player == null) {
                        NextGens.DEFAULT_CONFIG.sendMessage(sender, "messages.target-not-found");
                        return;
                    }

                    String playerName = player.getName();
                    UUID playerId = player.getUniqueId();
                    manager.repairOwnerGeneratorsAsync(playerId, () -> {
                        NextGens.DEFAULT_CONFIG.sendMessage(sender, "messages.player-repair", new Placeholder()
                                .add("{player}", playerName));
                        Player onlineNow = Bukkit.getPlayer(playerId);
                        if (onlineNow != null) {
                            NextGens.DEFAULT_CONFIG.sendMessage(onlineNow, "messages.gens-repaired");
                        }
                    });
                });
    }

}
