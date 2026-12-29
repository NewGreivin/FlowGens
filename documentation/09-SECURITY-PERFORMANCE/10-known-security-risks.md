---
id: SEC-010
title: Known Security & Reliability Risks Summary
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - ../14-TECHNICAL-REFERENCE/08-risk-register.md
---

# Known Security & Reliability Risks Summary

For the complete numbered Risk Register (`RSK-001`–`RSK-030`) with exact line citations, see [`../14-TECHNICAL-REFERENCE/08-risk-register.md`](../14-TECHNICAL-REFERENCE/08-risk-register.md).

## Top 10 Actionable Risks (Ordered by Impact)
1. **`RSK-001` (`CRITICAL`)**: `EventManager#getRandomEvent()` inverted chance + `StackOverflowError` in `getRandomEvent()`/`getNextEvent()`.
2. **`RSK-002` (`CRITICAL`)**: `SellDataCalculator` multiplier discontinuity cliff at `1.0` (`0.99 → 1.99×`, `1.0 → 1.0×`).
3. **`RSK-003` (`CRITICAL`)**: `GeneratorTask` async Bukkit access, plain `HashMap` `hologramMap`, lag-induced duplicate drops, unclamped negative interval, NPE on command-only autosell.
4. **`RSK-004` (`CRITICAL`)**: `CorruptionTask` broadcasts before deferred `sync()` increments count & ignores `corrupted.enabled`.
5. ~~**`RSK-010` (`HIGH`)**: Uncapped `nextgens.cashback.<n>` (>100% infinite money exploit).~~ *(Fixed in `1.3.7`.)*
6. ~~**`RSK-005` (`HIGH`)**: `"Slimfun"` typo disables Slimefun explosive tool protection completely.~~ *(Fixed in `1.3.7`.)*
7. ~~**`RSK-007` (`HIGH`)**: `GeneratorBreakListener` leaves ghost generator when breaking corrupted gen with `animation-break: true`.~~ *(Fixed in `1.3.7`.)*
8. ~~**`RSK-008` (`HIGH`)**: `BentoListener` & `SSB2Listener` wipe ALL player generators across all worlds on island events.~~ *(Fixed in `1.3.7` — island-scoped with lazy unloaded-chunk cleanup and per-UUID anti-dupe lock.)*
9. ~~**`RSK-009` (`HIGH`)**: `UpgradeGensInventory` delay-0 `runTaskTimer` race leaks repeating upgrade tasks.~~ *(Fixed in `1.3.7`.)*
10. ~~**`RSK-011` (`HIGH`)**: `GensExpansion` NPE on null player + `statistics_earnings_string` always returns `"0"`.~~ *(Fixed in `1.3.7`.)*
