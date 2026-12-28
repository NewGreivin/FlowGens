---
id: PERF-001
title: Performance Architecture
status: verified
analysis_status: complete
version: 1.3.7-unreleased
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
1. **`Generator#getRandomDrop()` (`Generator.java:54-68`)**: Rebuilds and shuffles an `ArrayList<Drop>` of size $\sum \text{round}(\text{chance})$ **on every single drop generation**! With default `60 + 20 = 80` elements per drop, thousands of gens allocate millions of list entries/minute.
2. **`GeneratorTask#run()` (`GeneratorTask.java:70-175`)**: Runs 4×/second (`period = 5L`) iterating **every** loaded active generator globally, calling `Bukkit.getPlayer(UUID)` and `world.isChunkLoaded()` per generator.
3. **`GeneratorPlaceListener#isTooCloseToOtherGenerators()`**: O(N) scan with `Math.sqrt` over all active generators when enabled.
4. **`UserManager#getUser(String)`**: Linear scan calling `Bukkit.getOfflinePlayer(uuid).getName()` across every cached lifetime user.
5. **`WorthManager#getItemWorth()`**: Linear scan calling `Utils#isSimilar()` over all custom worth items on every inventory slot during `/sell` or autosell.
6. **`GeneratorManager#loadActiveGenerator()`**: Builds one SQL `IN (?, ?, ...)` with all chunk rows (no chunking for >999 rows on SQLite).
7. **`RefundManager#savePlayerData()`**: Rewrites entire `data.yml` synchronously on every refund enqueue or partial delivery (under `synchronized`).
8. **`GeneratorAPI#getWorth()`**: Evaluates all 4 worth sources eagerly (including ShopGUIPlus API call!) *before* checking `isGeneratorItem(stack)`.
