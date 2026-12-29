---
id: PERF-002
title: Memory Management
status: verified
analysis_status: complete
version: 1.3.7-unreleased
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
| `GeneratorDupeFixListener.delayMap` | `GeneratorDupeFixListener.java` | Fixed in `1.3.7` (`ConcurrentHashMap` with expired entry eviction on break and immediate removal on `PlayerQuitEvent`). | Online players within 1.5s upgrade window. |
| `UserManager.userMap` | `UserManager.java:18` | Loads ALL DB users on startup and **never evicts** offline players. | Total lifetime players in `nextgens_user`. |
| `GeneratorManager.activeGenerators` | `GeneratorManager.java:41` | **Never evicted** on `ChunkUnloadEvent` — stays resident until server restart. | Total generators in any visited chunk since boot. |
| `NextGens.LOADED_CHUNKS` | `NextGens.java:60` | **Never evicted** on `ChunkUnloadEvent`. | Unique chunks loaded since boot. |
| `GeneratorManager.generatorCount` | `GeneratorManager.java:43` | Empty `Set<String>` values never removed from map when player picks up all gens. | Unique players who ever owned a generator. |
| `DiscordExecute.messageQueue` | `DiscordExecute.java:24` | Unbounded `ConcurrentLinkedQueue` (drained only on send or after 3 retries). | Event burst volume if URL misconfigured/down. |
| `UpgradeGensInventory.UPGRADE_RUNNERS` | `UpgradeGensInventory.java` | Fixed in `1.3.7` (registered before 1-tick start, synchronized `start()`/`stop()`, expected-task removal, cancelled on page/left-click/close/shutdown). | — |
| `Generator#getRandomDrop()` | `Generator.java:54-68` | Transient GC pressure allocating & shuffling list per drop. | Drop frequency × total chance weight. |
