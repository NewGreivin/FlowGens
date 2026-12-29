package com.muhammaddaffa.nextgens.generators.listeners;

import com.muhammaddaffa.nextgens.api.events.generators.GeneratorBreakEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GeneratorDupeFixListener implements Listener {

    private static final long COOLDOWN_MS = 1500L;

    public static final Map<UUID, Long> delayMap = new ConcurrentHashMap<>();

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onBreak(GeneratorBreakEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        Long timestamp = delayMap.get(uuid);
        // Check if player has opened the upgrade gui previously
        if (timestamp != null) {
            long elapsed = System.currentTimeMillis() - timestamp;
            if (elapsed >= 0 && elapsed < COOLDOWN_MS) {
                event.setCancelled(true);
            } else {
                delayMap.remove(uuid, timestamp);
            }
        }
    }

    @EventHandler
    private void onQuit(PlayerQuitEvent event) {
        delayMap.remove(event.getPlayer().getUniqueId());
    }

}
