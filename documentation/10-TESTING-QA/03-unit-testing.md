---
id: QA-003
title: Unit Testing Recommendations
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellDataCalculator.java
  - src/main/java/com/muhammaddaffa/nextgens/database/ChunkCoord.java
  - src/main/java/com/muhammaddaffa/nextgens/utils/FormatBalance.java
  - src/main/java/com/muhammaddaffa/nextgens/events/managers/EventManager.java
related_documents:
  - 09-test-cases.md
---

# Unit Testing Recommendations (Proposed — Not Executed)

Pure-logic targets well-suited for fast unit tests:
1. **`ChunkCoord#fromSerializedLocation()`**: Valid coords, negative coords, blank world, wrong arity, `NaN`, `Infinity`, integer bounds, rotation bounds.
2. **`FormatBalance#format()`**: `0`, `999`, `1000`, `1500`, `10^6`, `10^9`, `10^12`, `10^15`, `10^18`, negative values, `Long.MIN_VALUE`.
3. **`SellDataCalculator#calculateSellData()`**: Zero/negative/NaN providers, cap enabled/disabled, **boundary at `0.99` vs `1.0` vs `1.01`** (cliff bug!), negative cap.
4. **`EventManager#getRandomEvent()` / `getNextEvent()`**: Empty list, single event, `chance: 100`, `chance: 0`, all `only-by-command: true`, wrap-around index 0.
5. **`Generator#getRandomDrop()`**: Empty drops, fractional chances (`0.2`, `0.6`), zero chances, high weights.
6. **`InteractAction#find()`**: Null string, invalid string, all 4 actions, `PHYSICAL` pressure plate.
7. **`GensExpansion#onRequest()`**: Null player, `statistics_earnings_string`, missing YAML keys, case sensitivity on `statistics_gens_`.
8. **`SellwandManager#action()`**: `uses == -1`, `uses == 1`, **`uses == 0`**, stacked sellwand (`amount == 2`).
9. **`DiscordWebHook.JSONObject#quote()`**: `\t`, `\b`, `\f`, control chars, quotes, backslashes, newlines.
