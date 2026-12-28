---
id: ARCH-015
title: Scalability Design
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/managers/GeneratorManager.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorPlaceListener.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/GeneratorTask.java
related_documents:
  - ../09-SECURITY-PERFORMANCE/06-performance-architecture.md
---

# Scalability Design & Bottlenecks

## Design Elements Supporting Scale (`VERIFIED`)
- **Chunk-lazy hydration**: Only generators in loaded chunks occupy `activeGenerators` and tick in `GeneratorTask`.
- **Coalesced DB batching**: Rapid updates to the same generator merge in `pendingGenerators` (Map keyed by location) and flush in batches of up to 100 SQL operations per transaction.
- **Immutable chunk index snapshots**: `generatorsByChunk` stores immutable lists to avoid iteration lock contention.
- **HikariCP connection pooling**: MySQL pool up to `50` connections (`minIdle: 5`), SQLite up to `10`.

## Observed Scaling Bottlenecks
1. **O(N) Placement Distance Check**: `GeneratorPlaceListener#isTooCloseToOtherGenerators()` linearly scans ALL active generators using `Math.sqrt` (`distance()`) on every placement when `generator-place-distance.enabled: true`. *(Config warns: "not recommended especially if there are a lot of generators".)*
2. **Global `GeneratorTask` Loop (Every 5 ticks / 4× per second)**: Iterates ALL loaded active generators across the entire server on a single async task, calling `Bukkit.getPlayer(UUID)` and `isChunkLoaded()` per generator.
3. **Coarse Global Lock**: `synchronized(generatorManager)` serializes all upgrades, repairs, pickups, and registrations server-wide.
4. **Full In-Memory User Table**: `UserRepository#loadUsers()` loads **every** row of `nextgens_user` into `UserManager.userMap` on startup and never evicts offline players (memory grows monotonically with unique lifetime players!).
5. **Unbounded Chunk `IN (...)` Query**: `loadActiveGenerator()` passes every location in a chunk into one SQL `IN` clause (can hit SQLite's 999 parameter limit).
6. **Single-Server Only**: No distributed cache or cross-server synchronization for shared MySQL.
7. **Linear Custom-Item Worth Scan**: `WorthManager#getItemWorth()` scans every `custom-item-worth` entry on every sold item.
8. **`UserManager#getUser(String)` Linear Scan**: Calls `Bukkit.getOfflinePlayer(uuid).getName()` across all cached users until a match is found!
