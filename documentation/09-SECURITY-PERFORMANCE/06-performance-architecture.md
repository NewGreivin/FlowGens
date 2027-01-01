---
id: PERF-001
title: Performance Architecture
status: verified
analysis_status: complete
version: 1.4.0
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/GeneratorTask.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorPlaceListener.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/Generator.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
related_documents:
  - 07-memory-management.md
  - 08-async-processing.md
  - 09-performance-benchmarks.md
---

# Performance Architecture & Hotspots

## Positive Performance Characteristics
- Lazy chunk-indexed loading prevents scanning/loading unloaded chunks on startup.
- Async coalesced JDBC batching (100 ops/tx) prevents main-thread SQL stalls.
- HikariCP connection pooling avoids per-query connection setup overhead.
- `RefundManager` polls once per second only over keys actually present in `itemMap`.

## Verified Hotspots
1. ~~**`Generator#getRandomDrop()` (`Generator.java`)**: Rebuilds and shuffles an `ArrayList<Drop>` on every drop.~~ *(Fixed in `1.4.1` via precomputed cumulative-weight `DropTable` inside mutable `WeightedDropList` with zero allocations per drop and an allocation-free 2-pass fallback.)*
2. ~~**`GeneratorTask#run()` (`GeneratorTask.java`)**: Runs 4×/second iterating every loaded active generator globally with boxed chunk-cache keys.~~ *(Optimized in `1.4.1`: staggered across 5 buckets at `period = 1` with `online-only` owner fast path, pre-sharded fallback buckets, cached blacklist & `WorldBoostSettings`, and zero-boxing primitive `ChunkStampTable`.)*
3. **`GeneratorPlaceListener#isTooCloseToOtherGenerators()`**: O(N) scan with `Math.sqrt` over all active generators when enabled.
4. **`UserManager#getUser(String)`**: Linear scan calling `Bukkit.getOfflinePlayer(uuid).getName()` across every cached lifetime user.
5. **`WorthManager#getItemWorth()`**: Linear scan calling `Utils#isSimilar()` over all custom worth items on every inventory slot during `/sell` or autosell.
6. **`GeneratorManager#loadActiveGenerator()`**: Builds one SQL `IN (?, ?, ...)` with all chunk rows (no chunking for >999 rows on SQLite).
7. ~~**`RefundManager#savePlayerData()`**: Rewrites entire `data.yml` synchronously on every refund enqueue or partial delivery.~~ *(Coalesced in `1.4.1` onto the existing 1-second timer via `dirtyPlayers` / `flushPendingSaves()`, with immediate flush when stopped, before `start()`, and on `stop()`/`saveAll()`.)*
8. **`GeneratorAPI#getWorth()`**: Evaluates all 4 worth sources eagerly (including ShopGUIPlus API call!) *before* checking `isGeneratorItem(stack)`.
