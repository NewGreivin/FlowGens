---
id: PERF-004
title: Performance Benchmarks
status: unverified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references: []
related_documents:
  - 06-performance-architecture.md
  - ../10-TESTING-QA/07-performance-testing.md
---

# Performance Benchmarks

> [!NOTE]
> Status: **`UNVERIFIED`** — no benchmark harness, JMH suite, Spark profiles, or TPS measurements exist in this workspace, and no live Minecraft server was executed during this read-only documentation task.

## Vendor Claims (`EXTERNAL`, unverified in workspace)
Vendor listings on SpigotMC / BuiltByBit (`https://docs.blocksmith.studio/nextgens/features-and-installation`) describe NextGens as optimized for large networks with thousands of active generators (`EXTERNAL` claim; not independently measured here).

## Recommended Benchmark Scenarios (To Be Run Externally)
1. **Idle tick cost** of `GeneratorTask` (5-tick loop) at `1,000`, `5,000`, `20,000`, and `50,000` loaded active generators (measuring `getRandomDrop()` allocation rate via Spark).
2. **DB write flush latency** for bursts of `1,000` simultaneous placements/pickups on SQLite vs MySQL.
3. **Chunk load burst** when teleporting across `100` generator-dense chunks (measuring `IN (...)` query size and latency).
4. **Placement latency** with `generator-place-distance.enabled: true` at `10,000` active generators.
5. **Heap retention** over 24h comparing `UserManager.userMap`, `activeGenerators`, `LOADED_CHUNKS`, and `delayMap`.
