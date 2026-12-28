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

1. **`EventManager#getRandomEvent()` & `#getNextEvent()`** (`EventManager.java:43-84`) — Inverted chance check + `StackOverflowError` + wrap-around `onlyByCommand` bypass + `load()` mutating template event. (**CRITICAL**)
2. **`SellDataCalculator`** (`SellDataCalculator.java:34-38`) — Multiplier discontinuity cliff (`0.99 → 1.99×`, `1.0 → 1.0×`). (**CRITICAL**)
3. **`GeneratorTask`** (`GeneratorTask.java:42,59,109,148-235`) — Unsynchronized `HashMap` `hologramMap`, broken `containsValue(CorruptedHologram)`, async Bukkit calls, lag-induced duplicate drop dispatch, unclamped negative interval, NPE on command-only autosell, `flush()` skipping cleanup if HolographicDisplays installed. (**CRITICAL**)
4. **`CorruptionTask`** (`CorruptionTask.java:80-118`) — Broadcasts before deferred `sync()` increments count; ignores per-gen `corrupted.enabled`; `nextDouble(101)` bound bug. (**CRITICAL**)
5. **`NextGens#hooks()`** (`NextGens.java:274`) — `"Slimfun"` typo disables Slimefun hook. (**HIGH**)
6. **`RepairGensCommand`** (`RepairGensCommand.java:15`) — Missing `commands.repair_gens.enabled` in default `config.yml` disables `/repairgens`. (**HIGH**)
7. **`GeneratorBreakListener`** (`GeneratorBreakListener.java:111-114`) — Missing `event.setCancelled(true)` on corrupted break with `animation-break: true`. (**HIGH**)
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
