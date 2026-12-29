---
id: ARCH-013
title: Concurrency and Threading Model
status: partially_verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/utils/GensRunnable.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/managers/GeneratorManager.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/GeneratorTask.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
related_documents:
  - ../09-SECURITY-PERFORMANCE/08-async-processing.md
---

# Concurrency and Threading Model

`plugin.yml` declares `folia-supported: true`, and scheduling runs through MDLib's `ExecutorManager.getProvider()` (`async`, `asyncLater`, `asyncTimer`, `sync`, `syncLater`, `syncTimer`, `region`) plus `RefundManager`'s reflective Folia `EntityScheduler` bridge.

## Task & Thread Inventory

| Task / Caller | Scheduler Call | Period / Delay | Thread Safety Assessment |
|---|---|---|---|
| `NextGens#onEnable()` load | `async` → `sync` | One-shot | **Safe** (gated by `userManager.loading` & `chunkIndexReady`). |
| `DatabaseManager` writer | `asyncLater` | `1` tick (retry `100`) | **Safe** (`pendingGenerators` lock + `generatorWriteLock`). |
| `GeneratorManager` chunk load | `async` → `sync` → `region` | On chunk load | **Safe** (uses `loadingChunks`, `synchronized(this)`, `putIfAbsent`). |
| `RefundManager` delivery | `syncTimer` + Folia `EntityScheduler` | Delay `1`, period `20` | **Safe** (`synchronized`, reflective `isOwnedByCurrentRegion`). |
| `GeneratorTask` | `asyncTimer` → `region` | Delay `20`, period `5` | **UNSAFE**: `hologramMap` plain `HashMap`, async `isChunkLoaded`/`spawn`/`destroy`/`getPlayer`, timer reset deferred to region task. |
| `CorruptionTask` | `asyncTimer` → `sync` | Delay `20`, period `20` | **UNSAFE**: broadcast runs before `sync` increments count; missing Folia region ownership check. |
| `NotifyTask` | `asyncTimer` | `interval * 20` | **UNSAFE**: calls `player.playSound(player.getLocation(), ...)` async. |
| `EventManager` | `asyncTimer` | Delay `20`, period `2` | **UNSAFE**: unsynchronized `eventList`/`activeEvent`/`waitTime`/`index`. |
| `AutosellManager` | `syncTimer` | Delay `20`, period `20` | Safe on Paper/Spigot; dispatches per-player sales onto Folia `EntityScheduler` (`1.3.7`). |
| `UpgradeGensInventory.UpgradeTask` | `syncTimer` | Delay `1`, period `upgradeSpeed` | Registered before start; synchronized `start()`/`stop()` *(still global sync timer on Folia)*. |
| `DiscordExecute` worker | `asyncTimer` | Delay `1`, period `send-interval-ticks` | **Mostly safe** (`ConcurrentLinkedQueue`, `AtomicBoolean`); reads `WEBHOOK_CONFIG` unsynchronized. |
| Particles (`Place`/`Break`/`Fix`/`Update`) | `async` | One-shot | **UNSAFE**: calls `world.spawnParticle()` / `createBlockData()` off main/region thread. |
| `RepairCommand` | `async` | One-shot | **UNSAFE**: mutates `active.setCorrupted(false)` unsynchronized. |
| `ViewInventory` | Caller thread | On GUI click | **UNSAFE on Folia**: calls `block.setType(Material.AIR)` without region dispatch. *(`PickupCommand`, `SSB2Listener`, and `BentoListener` now use `GeneratorManager#removeOwnerGeneratorsAsync` with region dispatch / lazy cleanup since `1.3.7`.)* |
| `TrustCommand` | Command thread | On command | **Blocking**: calls `Bukkit.getOfflinePlayer(String)` synchronously. |

## Locking Hierarchy Warning
- `GeneratorManager` uses `synchronized(this)` as a coarse global lock during placement upgrades, fixes, pickups, and DB queue calls (`DatabaseManager#saveGenerator()`).
- `DatabaseManager` uses `generatorWriteLock` (outer) → `pendingGenerators` (inner). Never acquire `GeneratorManager` lock inside `pendingGenerators` to avoid deadlock.
