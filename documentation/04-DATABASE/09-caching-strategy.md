---
id: DB-009
title: Caching Strategy
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/managers/GeneratorManager.java
  - src/main/java/com/muhammaddaffa/nextgens/users/UserManager.java
  - src/main/java/com/muhammaddaffa/nextgens/cache/WorldBoostCache.java
  - src/main/java/com/muhammaddaffa/nextgens/worth/WorthManager.java
related_documents:
  - 04-player-data.md
  - 05-generator-data.md
---

# Caching Strategy

| Cache | Data Structure | Population | Eviction / Refresh |
|---|---|---|---|
| `GeneratorManager.generatorMap` | `ConcurrentHashMap<String, Generator>` | `loadGenerators()` | Cleared & reloaded on `/gens reload` (+ 40 ticks after startup). |
| `GeneratorManager.activeGenerators` | `ConcurrentHashMap<String, ActiveGenerator>` | `registerGenerator()` + chunk load | Removed on `unregisterGenerator()` only (never evicted on chunk unload!). |
| `GeneratorManager.generatorsByChunk` | `ConcurrentHashMap<ChunkCoord, List<String>>` | `loadChunkCoords()` + `addChunkCoord()` | Removed on `removeChunkCoord()`. |
| `GeneratorManager.generatorCount` | `ConcurrentHashMap<UUID, Set<String>>` | `loadChunkCoords()` + `addGeneratorCount()` | Set entry removed, empty `Set` never pruned. |
| `NextGens.LOADED_CHUNKS` | `ConcurrentHashMap.newKeySet()` | `requestChunkLoad()` / `loadActiveGenerator()` | Cleared on `onEnable()` only (**never evicted on chunk unload!**). |
| `UserManager.userMap` | `ConcurrentHashMap<UUID, User>` | `UserRepository#loadUsers()` + lazy `computeIfAbsent` | **Never evicted** (unbounded lifetime growth). |
| `WorldBoostCache.worldBoostSettingsMap` | `ConcurrentHashMap<String, WorldBoostSettings>` | `init()` | Cleared & repopulated on `/gens reload`. *(Brief default window during clear!)* |
| `WorthManager.materialWorth` / `itemWorth` | `HashMap` (non-thread-safe!) | `load()` | Cleared & repopulated on `/gens reload`. |
| `RefundManager.itemMap` | `HashMap<UUID, List<String>>` (`synchronized`) | `load()` + `refundGenerators()` | Entry removed once all items delivered. |
| `GeneratorDupeFixListener.delayMap` | `ConcurrentHashMap<UUID, Long>` | `onBreak()` & `onQuit()` | Evicts expired entries (`>= 1500 ms`) on break and removes UUID on `PlayerQuitEvent` *(fixed in `1.3.7`)*. |

> [!WARNING]
> Because `activeGenerators` and `LOADED_CHUNKS` are never evicted on `ChunkUnloadEvent`, long-running servers with many explored chunks keep all visited generators in memory until restart (even though `GeneratorTask` skips unloaded chunks via `active.isChunkLoaded()`).
