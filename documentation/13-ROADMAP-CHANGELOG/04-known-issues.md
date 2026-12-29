---
id: RM-004
title: Known Issues Register
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - ../14-TECHNICAL-REFERENCE/08-risk-register.md
  - ../11-DEPLOYMENT-OPERATIONS/08-troubleshooting.md
---

# Known Issues Register (Verified in Source)

All issues below were discovered directly during static analysis of commit `bf537ab`:

1. ~~**`EventManager#getRandomEvent()` & `#getNextEvent()`**~~ — **FIXED in `1.3.7`** (non-recursive weighted selection, `CopyOnWriteArrayList`, `volatile` state, template cloning).
2. ~~**`SellDataCalculator`**~~ — **FIXED in `1.3.7`** (direct `BigDecimal` `baseAmount * totalMultiplier`, supports `< 1.0`, defaults to `1.0x` only when no provider contributes, respects `player-multiplier-limit`, reused by `GensExpansion`).
3. ~~**`GeneratorTask`**~~ — **FIXED in `1.3.7`** (`ConcurrentHashMap`, `dispatchPending` lag-dupe guard, `0.25s` interval floor, per-tick caches, safe Paper/Spigot main thread + Folia region dispatch, command-only drop null check).
4. ~~**`CorruptionTask`**~~ — **FIXED in `1.3.7`** (checks `corrupted.enabled`, `nextDouble(100.0) < chance`, `HashSet` blacklist, batched `sync()` before broadcast).
5. ~~**`NextGens#hooks()`** (`NextGens.java:267`)~~ — **FIXED in `1.3.7`** (corrected `"Slimfun"` typo to `"Slimefun"`).
6. ~~**`RepairGensCommand`** (`RepairGensCommand.java:15`)~~ — **FIXED in `1.3.7`** (added `commands.repair_gens.enabled: true` in `config.yml` and defaulted missing key to `true` in `RepairGensCommand`).
7. ~~**`GeneratorBreakListener`** (`GeneratorBreakListener.java:111-115,132-136`)~~ — **FIXED in `1.3.7`** (cancels `BlockBreakEvent` and `PlayerInteractEvent` when `active.isCorrupted()`).
8. **`BentoListener` & `SSB2Listener`** — Wipes all generators across all worlds/islands instead of island-scoped; leaks holograms; `SSB2Listener` cancels `BlockStackEvent` at `MONITOR`. (**HIGH**)
9. **`UpgradeGensInventory`** (`UpgradeGensInventory.java:125-128`) — Delay-0 `runTaskTimer` race before `UPGRADE_RUNNERS.put()`; stale slot writes on page change; Folia thread hazard. (**HIGH**)
10. **`Utils#performCashback()`** (`Utils.java:82-125`) — No `<= 100` cap on `nextgens.cashback.<n>`; message displays pre-event `cashback`. (**HIGH**)
11. **`GensExpansion`** (`GensExpansion.java:65,99-105,148-159,167`) — NPE on null player; `statistics_earnings_string` always `"0"`; missing null checks; case-sensitive `statistics_gens_`. (**HIGH**)
12. **`PlayerSettingsInventory`** — Never calls `userRepository.saveUser(user)`. (**HIGH**)
13. **`RemoveMultiplierCommand` vs `config.yml:409`** — `multiplier-decrease` vs `multiplier-decrase`. (**MEDIUM**)
14. **`ViewCommand`** (`ViewCommand.java:26-27`) — `/gens view` without arg fails with `invalid-user`. (**MEDIUM**)
15. **`PlayableSound`** (`PlayableSound.java:25-26`) — Plays every `XSound` twice. (**MEDIUM**)
16. **`AutosellManager`** (`AutosellManager.java:14-30`) — Ignores per-player `nextgens.autosell.inv.<sec>` interval. (**MEDIUM**)
17. **`RepairCommand`** (`RepairCommand.java:20-27`) — Async unsynchronized, never calls `saveActiveGenerator`, ignores `"all"`. (**MEDIUM**)
18. **`SellwandManager`** (`SellwandManager.java:65-77`) — `uses == 0` becomes `-1` (unlimited); no stack-size guard. (**MEDIUM**)
19. **`ViewInventory`** (`ViewInventory.java:98`) — Reads `generator-break-options` from `view_gui.yml` instead of `config.yml`; skips `broken-pickup` & `STOPPING`. (**MEDIUM**)
20. **`DatabaseManager`** (`DatabaseManager.java:58,95`) — Legacy `com.mysql.jdbc.Driver`; `location TEXT UNIQUE` strict MySQL DDL failure; hardcoded SQLite path. (**MEDIUM**)
21. **Bundled generator YAMLs** — `slime_generator` drop `'1'` = `40` (lore `$3600`); `netherite_generator` upgrade `10000` / repair `5000` (lore `$50M`), typo `"Nethrite"`; `space_generator` swapped drops; `melon`/`coal`/`tube_coral`/`anchor`/`snow`/`omega`/`earth` lore mismatches. (**MEDIUM**)
