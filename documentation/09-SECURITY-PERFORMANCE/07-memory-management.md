---
id: PERF-002
title: Memory Management
status: verified
analysis_status: complete
version: 1.4.0
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorDupeFixListener.java
  - src/main/java/com/muhammaddaffa/nextgens/users/UserManager.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/managers/GeneratorManager.java
  - src/main/java/com/muhammaddaffa/nextgens/discord/DiscordExecute.java
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 06-performance-architecture.md
---

# Memory Management & Unbounded Structures

| Structure | Location | Issue | Growth Driver |
|---|---|---|---|
| `GeneratorDupeFixListener.delayMap` | `GeneratorDupeFixListener.java` | Fixed in `1.4.0` (`ConcurrentHashMap` with expired entry eviction on break and immediate removal on `PlayerQuitEvent`). | Online players within 1.5s upgrade window. |
| `UserManager.userMap` | `UserManager.java:18` | Loads ALL DB users on startup and **never evicts** offline players. | Total lifetime players in `nextgens_user`. |
| `GeneratorManager.activeGenerators` | `GeneratorManager.java:41` | **Never evicted** on `ChunkUnloadEvent` — stays resident until server restart. | Total generators in any visited chunk since boot. |
| `NextGens.LOADED_CHUNKS` | `NextGens.java:54`, `GeneratorManager.java:697` | Partially mitigated in `1.4.1`: empty chunks are no longer recorded (eliminates exploration growth); chunks that actually hold generators stay cached until restart. | Unique chunks containing generators loaded since boot. |
| `GeneratorManager.generatorCount` | `GeneratorManager.java:148` | Fixed in `1.4.0` (`computeIfPresent` removes empty `Set<String>` entries when a player picks up all generators). | Active generator owners only. |
| `DiscordExecute.messageQueue` | `DiscordExecute.java:25` | Fixed in `1.4.0` (bounded to `MAX_QUEUED_CHUNKS = 256`, silent no-op when URL is blank, cleared on `DiscordExecute.shutdown()`). | Bounded (`<= 256` chunks). |
| `UpgradeGensInventory.UPGRADE_RUNNERS` | `UpgradeGensInventory.java` | Fixed in `1.4.0` (registered before 1-tick start, synchronized `start()`/`stop()`, expected-task removal, cancelled on page/left-click/close/shutdown). | — |
| `Generator#getRandomDrop()` | `Generator.java` | Fixed in `1.4.1` (precomputed cumulative-weight `DropTable` with zero per-drop heap allocations; GC'd cleanly when generators reload). | Zero per-drop churn. |
