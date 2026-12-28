---
id: QA-007
title: Performance Testing Plan
status: unverified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/GeneratorTask.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
related_documents:
  - ../09-SECURITY-PERFORMANCE/06-performance-architecture.md
---

# Performance Testing Plan (Proposed — Not Executed)

1. **Generator Scale Test**: Seed `10,000`+ active generators across 100 chunks; capture Spark CPU & allocation profile for `GeneratorTask#run()` and `Generator#getRandomDrop()`.
2. **Database Throughput Test**: Trigger 1,000 rapid placements/upgrades within 5 ticks; verify `DatabaseManager` batch size (100), SQLite lock contention (`SQLITE_BUSY`), and clean shutdown flush.
3. **Chunk Load Stress Test**: Place 1,200 generators in a single chunk (exceeding SQLite's 999 parameter limit) and reload chunk.
4. **Long-Run Memory Leak Test**: Cycle 1,000 unique UUIDs through login/place/break/logout and unload chunks; inspect retained heap for `delayMap`, `userMap`, `activeGenerators`, `LOADED_CHUNKS`.
5. **Placement Distance Test**: Enable `generator-place-distance` with 5,000 active gens and measure `BlockPlaceEvent` duration.
