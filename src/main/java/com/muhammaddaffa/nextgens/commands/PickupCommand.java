package com.muhammaddaffa.nextgens.commands;

import com.muhammaddaffa.mdlib.commands.args.builtin.OnlinePlayerArg;
import com.muhammaddaffa.mdlib.commands.commands.RoutedCommand;
import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.mdlib.utils.Common;
import com.muhammaddaffa.mdlib.utils.Placeholder;
import com.muhammaddaffa.mdlib.xseries.XSound;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.generators.managers.GeneratorManager;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.UUID;

public class PickupCommand extends RoutedCommand {

    public static void registerCommand(GeneratorManager manager) {
        // check if the command is enabled
        FileConfiguration config = NextGens.DEFAULT_CONFIG.getConfig();
        if (config.getBoolean("commands.pickup.enabled")) {
            String command = config.getString("commands.pickup.command");
            new PickupCommand(command, manager);
        }
    }

    public PickupCommand(String command, GeneratorManager manager) {
        super(command, "nextgens.pickup");

        FileConfiguration config = NextGens.DEFAULT_CONFIG.getConfig();
        // Set the aliases
        alias(config.getStringList("commands.pickup.aliases"));

        root()
                .argOptional("target", new OnlinePlayerArg())
                .exec((sender, ctx) -> {
                    Player target = ctx.get("target", Player.class);
                    Player actualTarget;

                    // Early stop to prevent dupe
                    if (NextGens.STOPPING)
                        return;

                    if (target == null) {
                        if (!(sender instanceof Player player)) {
                            NextGens.DEFAULT_CONFIG.sendMessage(sender, "messages.console-usage", new Placeholder()
                                    .add("{command}", command));
                            return;
                        }
                        actualTarget = player;
                    } else {
                        if (!sender.hasPermission("nextgens.pickup.others")) {
                            NextGens.DEFAULT_CONFIG.sendMessage(sender, "messages.no-permission");
                            return;
                        }
                        actualTarget = target;
                    }
                    // Pickup generators for the actual target
                    this.pickupGenerators(sender, actualTarget, manager);
                });

        // Register this command
        register();
    }

    private void pickupGenerators(CommandSender sender, Player player, GeneratorManager manager) {
        UUID targetUuid = player.getUniqueId();
        String targetName = player.getName();
        boolean pickupBroken = NextGens.DEFAULT_CONFIG.getConfig().getBoolean("broken-pickup");

        boolean started = manager.removeOwnerGeneratorsAsync(
                targetUuid,
                null,
                pickupBroken,
                true,
                result -> {
                    if (!result.refundIds().isEmpty()) {
                        NextGens.getInstance().getRefundManager().refundGenerators(targetUuid, result.refundIds());
                    }
                    int total = result.removedCount();
                    ExecutorManager.getProvider().sync(() -> {
                        NextGens.DEFAULT_CONFIG.sendMessage(sender, "messages.force-pickup", new Placeholder()
                                .add("{player}", targetName)
                                .add("{amount}", Common.digits(total)));
                        if (player.isOnline()) {
                            NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.pickup-gens", new Placeholder()
                                    .add("{amount}", Common.digits(total)));
                            if (!ExecutorManager.isFolia()) {
                                player.playSound(player.getLocation(), XSound.ENTITY_PLAYER_LEVELUP.get(), 1.0f, 2.0f);
                            }
                        }
                    });
                }
        );

        if (!started) {
            NextGens.DEFAULT_CONFIG.sendMessage(sender, "messages.pickup-in-progress", new Placeholder()
                    .add("{player}", targetName));
        }
    }

}
