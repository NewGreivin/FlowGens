package com.muhammaddaffa.nextgens.hooks.ssb2;

import com.bgsoftware.superiorskyblock.api.events.*;
import com.bgsoftware.superiorskyblock.api.island.Island;
import com.bgsoftware.superiorskyblock.api.wrappers.SuperiorPlayer;
import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.generators.managers.GeneratorManager;
import com.muhammaddaffa.nextgens.refund.RefundManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.UUID;

public record SSB2Listener(
        GeneratorManager generatorManager,
        RefundManager refundManager
) implements Listener {

    private static final int MAX_RETRIES = 10;

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    private void onIslandDisband(IslandDisbandEvent event) {
        Island island = event.getIsland();
        if (island == null) return;
        for (SuperiorPlayer member : island.getIslandMembers(true)) {
            this.scheduleCheck(island, member, 0);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    private void onIslandKick(IslandKickEvent event) {
        this.scheduleCheck(event.getIsland(), event.getTarget(), 0);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    private void onIslandLeave(IslandQuitEvent event) {
        this.scheduleCheck(event.getIsland(), event.getPlayer(), 0);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    private void onIslandBan(IslandBanEvent event) {
        SuperiorPlayer player = event.getTarget();
        Island island = event.getIsland();
        if (player == null || island == null) return;
        Island playerIsland = player.getIsland();
        if (playerIsland == null) return;

        if (island.getUniqueId().equals(playerIsland.getUniqueId())) {
            this.scheduleCheck(island, player, 0);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerPlace(BlockStackEvent event) {
        if (this.generatorManager.getActiveGenerator(event.getBlock()) != null) {
            event.setCancelled(true);
        }
    }

    private void scheduleCheck(Island island, SuperiorPlayer superiorPlayer, int attempt) {
        if (island == null || superiorPlayer == null || NextGens.STOPPING) return;
        UUID uuid = superiorPlayer.getUniqueId();
        boolean refundEnabled = NextGens.DEFAULT_CONFIG.getConfig().getBoolean("island-pickup");
        boolean started = this.generatorManager.removeOwnerGeneratorsAsync(
                uuid,
                island::isInside,
                true,
                refundEnabled,
                result -> {
                    if (!result.refundIds().isEmpty()) {
                        this.refundManager.refundGenerators(uuid, result.refundIds());
                    }
                }
        );
        if (!started && attempt < MAX_RETRIES && !NextGens.STOPPING) {
            ExecutorManager.getProvider().asyncLater(5L, () -> this.scheduleCheck(island, superiorPlayer, attempt + 1));
        }
    }

}
