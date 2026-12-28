---
id: FD-GEN-009
title: Resource Production
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/GeneratorTask.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/Drop.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/Generator.java
related_documents:
  - 10-resource-collection.md
  - ../03-ARCHITECTURE/13-concurrency-and-threading.md
---

# Resource Production

Production is driven by a single global repeating task: `GeneratorTask` (`GensRunnable#runTaskTimerAsynchronously(plugin, 20L, 5L)` — every **0.25 seconds**).

## Per-Tick Decision Pipeline (`GeneratorTask#run()`)

1. Iterate every `ActiveGenerator` in `generatorManager.getActiveGenerator()`.
2. Skip if `generator == null`, `!active.isChunkLoaded()`, `world == null`, or world name is in `Settings.BLACKLISTED_WORLDS`.
3. Resolve `onlineOnly = generator.onlineOnly() != null ? generator.onlineOnly() : Settings.ONLINE_ONLY`; skip if true and owner is offline.
4. If `Settings.CORRUPTION_ENABLED && active.isCorrupted()`: spawn `CorruptedHologram` (if enabled) and skip production. Otherwise destroy any existing hologram.
5. Calculate effective interval:
   - Start with `interval = generator.interval()` (note: read as `int` from YAML!).
   - World speed boost: if `worldDiscount > 0` and generator is whitelisted (or whitelist empty), subtract `(generator.interval() * worldDiscount) / 100`.
   - Active `Event` modifiers:
     - `GENERATOR_SPEED` (unless generator ID is in `blacklisted_generators`): subtract `(generator.interval() * boost) / 100`. *(No floor clamp — can become `<= 0`!)*
     - `GENERATOR_UPGRADE`: walk `nextTier()` up to `tierUpgrade` times.
     - `MIXED_UP`: replace `chosenGenerator` with `generatorManager.getRandomGenerator()`.
     - `DROP_MULTIPLIER`: set `dropAmount = Math.max(1, event.getDropMultiplier())`.
6. Advance `active.addTimer(0.25)`.
7. If `active.getTimer() >= interval`, dispatch `ExecutorManager.getProvider().region(world, x >> 4, z >> 4, ...)` to:
   - Re-verify active generator is still registered, chunk loaded, and not corrupted.
   - If `force-update-blocks: true` and block material differs from `generator.item().getType()`, restore block material.
   - Select random drop via `finalChosenGenerator.getRandomDrop()` (integer-rounded weighted shuffle!).
   - Fire `GeneratorGenerateItemEvent(finalChosenGenerator, active, drop, dropAmount)`. If cancelled, reset timer to `0` and return.
   - Execute `dropAmount` iterations (drop spawn or gens autosell + console commands).
   - Reset `active.setTimer(0)`. *(Bug: resetting inside deferred region task allows duplicate dispatch under lag!)*

## Drop Representation (`Drop.java`)
- Optional `ItemStack` built via `ItemBuilder.fromConfig` (+ optional `item.item-model` `NamespacedKey`, requires 1.21.4+ if set).
- Optional `sell-value` stored in `NextGens.drop_value` PDC (`DOUBLE`) when `getItem()` is called.
- Console `commands` list dispatched via `Bukkit.dispatchCommand(console, cmd)` with `{x}`, `{y}`, `{z}`, `{world}`, `{world_lower}`, `{player}`.
- *(Unused bug: `Drop#shouldUse()` uses `nextDouble(101)` and is never called.)*
