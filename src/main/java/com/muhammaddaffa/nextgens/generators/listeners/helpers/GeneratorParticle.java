package com.muhammaddaffa.nextgens.generators.listeners.helpers;

import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.mdlib.xseries.particles.XParticle;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.generators.Generator;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GeneratorParticle {

    private static final Map<Material, BlockData> BLOCK_DATA_CACHE = new ConcurrentHashMap<>();

    public static void successParticle(Block block, Generator generator) {
        if (block == null || generator == null || generator.item() == null) {
            return;
        }
        Material material = generator.item().getType();
        Location base = block.getLocation();
        runAtLocation(base, world -> {
            Location center = base.clone().add(0.5, 0.85, 0.5);
            Particle blockParticle = XParticle.BLOCK.get();
            if (blockParticle != null && material.isBlock()) {
                BlockData blockData = BLOCK_DATA_CACHE.computeIfAbsent(material, Material::createBlockData);
                world.spawnParticle(blockParticle, center, 30, 0.5, 0.5, 0.5, 2.5, blockData);
            }
            Particle villagerParticle = XParticle.HAPPY_VILLAGER.get();
            if (villagerParticle != null) {
                world.spawnParticle(villagerParticle, center, 50, 0.5, 0.5, 0.5, 2.5);
            }
        });
    }

    public static void breakParticle(Block block) {
        if (block == null) {
            return;
        }
        Location base = block.getLocation();
        runAtLocation(base, world -> {
            Particle cloudParticle = XParticle.CLOUD.get();
            if (cloudParticle != null) {
                world.spawnParticle(cloudParticle, base.clone().add(0.5, 0.0, 0.5), 30, 0.25, 0.25, 0.25, 3);
            }
        });
    }

    private static void runAtLocation(Location location, java.util.function.Consumer<World> action) {
        if (NextGens.STOPPING || location == null) {
            return;
        }
        World world = location.getWorld();
        if (world == null) {
            return;
        }
        int chunkX = location.getBlockX() >> 4;
        int chunkZ = location.getBlockZ() >> 4;

        if (!ExecutorManager.isFolia()) {
            if (Bukkit.isPrimaryThread()) {
                if (world.isChunkLoaded(chunkX, chunkZ)) {
                    action.accept(world);
                }
            } else {
                ExecutorManager.getProvider().sync(() -> {
                    if (!NextGens.STOPPING && world.isChunkLoaded(chunkX, chunkZ)) {
                        action.accept(world);
                    }
                });
            }
            return;
        }

        ExecutorManager.getProvider().region(world, chunkX, chunkZ, () -> {
            if (!NextGens.STOPPING && world.isChunkLoaded(chunkX, chunkZ)) {
                action.accept(world);
            }
        });
    }

}
