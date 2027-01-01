---
id: ARCH-013
title: Concurrency and Threading Model
status: partially_verified
analysis_status: complete
version: 1.4.0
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
| `GeneratorTask` | `syncTimer` (Spigot/Paper) / `asyncTimer` → `region` (Folia) | Delay `20`, period `1` *(5 buckets, `0.25s`/gen)* | **Safe** (`1.4.1`: 5-bucket staggering, `online-only` owner fast path, zero-boxing `ChunkStampTable` on main thread, `ConcurrentHashMap` holograms, `dispatchPending` claim). |
| `CorruptionTask` | `asyncTimer` → `sync` | Delay `20`, period `20` | Batches events + broadcast in single `sync()` (`1.4.0`). |
| `NotifyTask` | `asyncTimer` → `sync` (+ Folia `EntityScheduler`) | `interval * 20` | **Safe** (`1.4.0`: counts async, notifies/plays sound on main thread or Folia `EntityScheduler`). |
| `EventManager` | `asyncTimer` | Delay `20`, period `2` | **Safe** (`1.4.0`: `CopyOnWriteArrayList`, `volatile` active state, cloned event templates). |
| `AutosellManager` | `syncTimer` | Delay `20`, period `20` | Safe on Paper/Spigot; dispatches per-player sales onto Folia `EntityScheduler` (`1.4.0`). |
| `UpgradeGensInventory.UpgradeTask` | `syncTimer` | Delay `1`, period `upgradeSpeed` | Registered before start; synchronized `start()`/`stop()` *(still global sync timer on Folia)*. |
| `DiscordExecute` worker | `asyncTimer` | Delay `1`, period `send-interval-ticks` | **Safe** (`1.4.0`: bounded `ConcurrentLinkedQueue`, `AtomicBoolean`, silent blank-URL skip, `DiscordExecute.shutdown()`). |
| Particles (`Place`/`Break`/`Fix`/`Update`) | Inline main thread or Folia `region` | Immediate / one-shot | **Safe** (`1.4.0`: `GeneratorParticle` caches `BlockData` and dispatches on owning main/region thread). |
| `RepairCommand` | Synchronized memory + `async` SQL + `sync` reply | One-shot | **Safe** (`1.4.0`: synchronized memory repair + persisted SQL update for `<player\|all>`). |
| `ViewInventory` | Caller thread → `GeneratorManager#clearGeneratorBlock` | On GUI click | **Safe** (`1.4.0`: dispatches on Folia `region` or schedules lazy chunk cleanup). |
| `TrustCommand` | `O(1)` cached main thread + `async` fallback | On command | **Non-blocking** (`1.4.0`: resolves online/known users in `O(1)` and offloads uncached `getOfflinePlayer(String)` asynchronously). |

## Locking Hierarchy Warning
- `GeneratorManager` uses `synchronized(this)` as a coarse global lock during placement upgrades, fixes, pickups, and DB queue calls (`DatabaseManager#saveGenerator()`).
- `DatabaseManager` uses `generatorWriteLock` (outer) → `pendingGenerators` (inner). Never acquire `GeneratorManager` lock inside `pendingGenerators` to avoid deadlock.
