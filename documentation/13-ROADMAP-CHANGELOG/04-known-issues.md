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
8. ~~**`BentoListener` & `SSB2Listener`**~~ — **FIXED in `1.3.7`** (scoped to affected island via `inIslandSpace`/`isInside` across loaded and unloaded chunks with lazy `nextgens_pending_removals` cleanup, `owner` SQL index, `O(k)` lookup, per-UUID lock, removed `TeamJoinEvent` wipe, moved `BlockStackEvent` to `HIGHEST` with `ignoreCancelled = true`; holograms were already destroyed via `GeneratorTask.destroy`).
9. ~~**`UpgradeGensInventory`** (`UpgradeGensInventory.java`)~~ — **FIXED in `1.3.7`** (registers task before 1-tick start, synchronized `start()`/`stop()`, removes by expected instance, cancels on page change/left-click/shutdown; Folia global timer still applies).
10. ~~**`Utils#performCashback()`** (`Utils.java:82-137`)~~ — **FIXED in `1.3.7`** (clamps permission & post-event percentage to `[0, 100]`, guards finite positive amounts, displays post-event percentage).
11. ~~**`GensExpansion`** (`GensExpansion.java:62-171`)~~ — **FIXED in `1.3.7`** (global placeholders run before player/user lookup, `statistics_earnings_string` returns `(long) earnings`, null guards, case-insensitive `statistics_gens_`).
12. ~~**`PlayerSettingsInventory`**~~ — **FIXED in `1.3.7`** (persists changed toggles asynchronously via `userRepository.saveUser(user)`).
13. ~~**`RemoveMultiplierCommand` vs `config.yml:422`**~~ — **FIXED in `1.3.7`** (renamed `multiplier-decrase` → `multiplier-decrease`).
14. ~~**`ViewCommand`** (`ViewCommand.java:26-29`)~~ — **FIXED in `1.3.7`** (`/gens view` without arg opens sender's own view; `/gens view <player>` still queries target user).
15. ~~**`PlayableSound`** (`PlayableSound.java:19-30`)~~ — **FIXED in `1.3.7`** (plays each `XSound` once with null/blank guards).
16. ~~**`AutosellManager`** (`AutosellManager.java`, `Autosell.java`)~~ — **FIXED in `1.3.7`** (honors lowest positive `nextgens.autosell.inv.<sec>` with fallback to `autosell.inventory-interval`, and dispatches on Folia `EntityScheduler`).
17. ~~**`RepairCommand`** (`RepairCommand.java`)~~ — **FIXED in `1.3.7`** (synchronized + persisted repair across loaded and unloaded chunks, hologram cleanup, and `<player|all>` support).
18. ~~**`SellwandManager`** (`SellwandManager.java`, `SellwandCommand.java`)~~ — **FIXED in `1.3.7`** (normalizes `uses >= 1` or `-1`, breaks `uses <= 0 && != -1`, rejects `stack.getAmount() != 1`).
19. ~~**`ViewInventory`** (`ViewInventory.java`)~~ — **FIXED in `1.3.7`** (reads `generator-break-options` from main `config.yml`, enforces `broken-pickup` and `NextGens.STOPPING`, null-safe display/world names, Folia/lazy-chunk-safe block clearing).
20. ~~**`DatabaseManager`** (`DatabaseManager.java`)~~ — **FIXED in `1.3.7`** (SQLite `generators.db` inside `NextGens#getDataFolder()`, auto-detected `com.mysql.cj.jdbc.Driver` with fallback, and `location VARCHAR(255) UNIQUE` on MySQL).
21. ~~**Bundled generator YAMLs**~~ — **FIXED in `1.3.7`** (aligned `slime_generator`, `netherite_generator`, `anchor_generator`, `melon_generator`, `coal_generator`, `tube_coral_generator`, `omega_generator`, `space_generator`, `snow_generator`, and `earth_generator` values/lore and fixed `"Nethrite"` typo in `generators.yml` and `shop.yml`).
