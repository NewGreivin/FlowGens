package com.muhammaddaffa.nextgens.hooks.bento;

import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.generators.managers.GeneratorManager;
import com.muhammaddaffa.nextgens.refund.RefundManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import world.bentobox.bentobox.api.events.island.IslandPreclearEvent;
import world.bentobox.bentobox.api.events.team.TeamKickEvent;
import world.bentobox.bentobox.api.events.team.TeamLeaveEvent;
import world.bentobox.bentobox.database.objects.Island;

import java.util.UUID;

public record BentoListener(
        GeneratorManager generatorManager,
        RefundManager refundManager
) implements Listener {

    private static final int MAX_RETRIES = 10;

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onIslandDelete(IslandPreclearEvent event) {
        Island oldIsland = event.getOldIsland();
        if (oldIsland == null) return;
        for (UUID member : oldIsland.getMemberSet()) {
            this.scheduleCheck(oldIsland, member, 0);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onTeamKick(TeamKickEvent event) {
        this.scheduleCheck(event.getIsland(), event.getPlayerUUID(), 0);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onTeamLeave(TeamLeaveEvent event) {
        this.scheduleCheck(event.getIsland(), event.getPlayerUUID(), 0);
    }

    private void scheduleCheck(Island island, UUID uuid, int attempt) {
        if (island == null || uuid == null || NextGens.STOPPING) return;
        boolean refundEnabled = NextGens.DEFAULT_CONFIG.getConfig().getBoolean("island-pickup");
        boolean started = this.generatorManager.removeOwnerGeneratorsAsync(
                uuid,
                island::inIslandSpace,
                true,
                refundEnabled,
                result -> {
                    if (!result.refundIds().isEmpty()) {
                        this.refundManager.refundGenerators(uuid, result.refundIds());
                    }
                }
        );
        if (!started && attempt < MAX_RETRIES && !NextGens.STOPPING) {
            ExecutorManager.getProvider().asyncLater(5L, () -> this.scheduleCheck(island, uuid, attempt + 1));
        }
    }

}
