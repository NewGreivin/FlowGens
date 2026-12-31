package com.muhammaddaffa.nextgens.commands.subcommands;

import com.muhammaddaffa.mdlib.commands.args.builtin.LiteralArg;
import com.muhammaddaffa.mdlib.commands.args.builtin.StringArg;
import com.muhammaddaffa.mdlib.commands.commands.RoutedCommand;
import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.mdlib.utils.Placeholder;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.users.UserManager;
import com.muhammaddaffa.nextgens.users.models.User;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TrustCommand {

    private static final Set<UUID> PENDING_TRUST_LOOKUPS = ConcurrentHashMap.newKeySet();

    public static void handle(RoutedCommand.CommandPlan plan, UserManager manager) {
        plan.arg("action", new LiteralArg("add", "remove", "list"))
                .argOptional("playerName", new StringArg(), (sender, prefix, prev) -> {
                    String action = prev.get("action", String.class);
                    if (action == null) {
                        return List.of();
                    }

                    switch (action.toLowerCase(Locale.ROOT)) {
                        case "add" -> {
                            return null;
                        }
                        case "remove" -> {
                            if (!(sender instanceof Player player))
                                return List.of();
                            return manager.getUsersMemberName(player);
                        }
                        default -> {
                            return List.of();
                        }
                    }
                })
                .exec((sender, ctx) -> {
                    if (!(sender instanceof Player player))
                        return;

                    String action = ctx.get("action", String.class);
                    String playerName = ctx.get("playerName", String.class);

                    switch (action.toLowerCase(Locale.ROOT)) {
                        case "add" -> add(player, playerName, manager);
                        case "remove" -> remove(player, playerName, manager);
                        case "list" -> list(player, manager);
                    }
                });
    }

    static boolean isValidLookupName(String name) {
        if (name == null || name.isEmpty() || name.length() > 16) {
            return false;
        }
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            boolean valid = (c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')
                    || c == '_'
                    || c == '.'
                    || c == '*';
            if (!valid) {
                return false;
            }
        }
        return true;
    }

    private static void add(Player player, String playerName, UserManager manager) {
        if (playerName == null || playerName.isBlank() || NextGens.STOPPING) {
            if (playerName == null || playerName.isBlank()) {
                NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.invalid-user");
            }
            return;
        }

        String trimmed = playerName.trim();
        if (player.getName().equalsIgnoreCase(trimmed)) {
            NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.self-add");
            return;
        }

        // O(1) zero-blocking fast path for online players and already cached NextGens users.
        UUID knownTargetId = manager.getKnownUniqueId(trimmed);
        if (knownTargetId != null) {
            if (player.getUniqueId().equals(knownTargetId)) {
                NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.self-add");
                return;
            }
            String displayName = manager.getKnownName(knownTargetId);
            if (displayName == null || displayName.isBlank()) {
                displayName = trimmed;
            }
            completeAddMember(player, manager.getUser(player), knownTargetId, displayName);
            return;
        }

        // Reject syntactically invalid usernames immediately without touching Bukkit's offline lookup.
        if (!isValidLookupName(trimmed)) {
            NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.invalid-target");
            return;
        }

        // Offload uncached OfflinePlayer(String) resolution so Mojang HTTP fallback never stalls the main thread.
        UUID senderId = player.getUniqueId();
        if (!PENDING_TRUST_LOOKUPS.add(senderId)) {
            return;
        }
        ExecutorManager.getProvider().async(() -> {
            try {
                if (NextGens.STOPPING) {
                    return;
                }
                OfflinePlayer targetPlayer = Bukkit.getOfflinePlayer(trimmed);
                if (targetPlayer == null || (!targetPlayer.hasPlayedBefore() && !targetPlayer.isOnline())) {
                    ExecutorManager.getProvider().sync(() -> {
                        Player senderNow = Bukkit.getPlayer(senderId);
                        if (senderNow != null) {
                            NextGens.DEFAULT_CONFIG.sendMessage(senderNow, "messages.invalid-target");
                        }
                    });
                    return;
                }

                UUID targetId = targetPlayer.getUniqueId();
                String resolvedName = targetPlayer.getName() != null ? targetPlayer.getName() : trimmed;
                manager.cachePlayerName(targetId, resolvedName);

                ExecutorManager.getProvider().sync(() -> {
                    if (NextGens.STOPPING) {
                        return;
                    }
                    Player senderNow = Bukkit.getPlayer(senderId);
                    if (senderNow == null) {
                        return;
                    }
                    if (senderId.equals(targetId)) {
                        NextGens.DEFAULT_CONFIG.sendMessage(senderNow, "messages.self-add");
                        return;
                    }
                    completeAddMember(senderNow, manager.getUser(senderNow), targetId, resolvedName);
                });
            } finally {
                PENDING_TRUST_LOOKUPS.remove(senderId);
            }
        });
    }

    private static void completeAddMember(Player player, User user, UUID targetId, String targetName) {
        if (user.isMember(targetId)) {
            NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.already-member", new Placeholder()
                    .add("{player}", targetName));
            return;
        }
        user.addMember(targetId);
        ExecutorManager.getProvider().async(() -> NextGens.getInstance().getUserRepository().saveUser(user));
        NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.add-member", new Placeholder()
                .add("{player}", targetName));
        Player onlineTarget = Bukkit.getPlayer(targetId);
        if (onlineTarget != null) {
            NextGens.DEFAULT_CONFIG.sendMessage(onlineTarget, "messages.player-added", new Placeholder()
                    .add("{player}", player.getName()));
        }
    }

    private static void remove(Player player, String playerName, UserManager manager) {
        if (playerName == null || playerName.isBlank()) {
            NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.invalid-user");
            return;
        }
        String trimmed = playerName.trim();
        User user = manager.getUser(player);
        UUID removedId = user.removeMemberAndGetId(trimmed);
        if (removedId == null) {
            NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.not-member", new Placeholder()
                    .add("{player}", trimmed));
            return;
        }
        // Save the user data
        ExecutorManager.getProvider().async(() -> NextGens.getInstance().getUserRepository().saveUser(user));
        // Send messages
        String displayName = manager.getKnownName(removedId);
        if (displayName == null || displayName.isBlank()) {
            displayName = trimmed;
        }
        NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.remove-member", new Placeholder()
                .add("{player}", displayName));
        // Check if the target is online by exact UUID
        Player target = Bukkit.getPlayer(removedId);
        if (target != null) {
            NextGens.DEFAULT_CONFIG.sendMessage(target, "messages.player-removed", new Placeholder()
                    .add("{player}", player.getName()));
        }
    }

    private static void list(Player player, UserManager manager) {
        User user = manager.getUser(player);
        List<String> memberNames = user.getMemberNames();
        List<String> addedTo = manager.getWhoUserAddedToPlayer(player);
        // Send the list of all members
        NextGens.DEFAULT_CONFIG.sendMessage(player, "messages.member-list", new Placeholder()
                .add("{members}",
                        memberNames.isEmpty()
                                ? "&cNo members"
                                : String.join(", ", memberNames))
                .add("{member_with}",
                        addedTo.isEmpty()
                                ? "&cNo one added you"
                                : String.join(", ", addedTo)));
    }

}
