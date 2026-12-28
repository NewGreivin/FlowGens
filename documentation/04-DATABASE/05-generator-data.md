---
id: DB-005
title: Generator Data Storage
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/database/ChunkCoord.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/managers/GeneratorManager.java
related_documents:
  - 02-data-model.md
  - 09-caching-strategy.md
---

# Generator Data (`nextgens_generator`)

## Location Serialization Format
Serialized by MDLib's `LocationUtils.serialize(Location)` and parsed by `ChunkCoord#fromSerializedLocation(String)`:
`x;y;z;yaw;pitch;world` (6 semicolon-delimited fields).
`ChunkCoord` validates:
- Exactly 6 parts; non-blank world name.
- All 5 numbers finite (`Double.isFinite`).
- `x, y, z` within `[Integer.MIN_VALUE, Integer.MAX_VALUE + 1)`.
- `|yaw|, |pitch| <= Float.MAX_VALUE`.
- Computes chunk coordinates via `(int) Math.floor(coord) >> 4`.

## Write Coalescing & Batching (`DatabaseManager.java:142-222`)
1. `saveGenerator(active)` and `deleteGenerator(active)` call `queueGenerator(serializedLoc, new GeneratorWrite(...))` (`owner == null` signals delete).
2. `pendingGenerators` (`LinkedHashMap`) retains only the **latest** state per serialized location.
3. Schedules `asyncLater(1L, this::flushGeneratorWrites)` if not already scheduled.
4. `flushGeneratorWrites()` acquires `generatorWriteLock`, pulls up to **100 entries** per batch, opens a JDBC connection with `autoCommit = false`, runs `delete.executeBatch()` then `save.executeBatch()`, and calls `connection.commit()`.
5. On `SQLException`: rolls back, restores failed entries with `putIfAbsent` (newer queued state takes precedence!), logs severe error, and retries after `100` ticks (5s).

## Missing Persistence Call
- `RepairCommand` (`/gens repair <player>`) mutates `active.setCorrupted(false)` without calling `saveActiveGenerator(active)`!
- `GeneratorTask` never persists ticking `timer` increments (only saved on place/upgrade/repair/corrupt).
