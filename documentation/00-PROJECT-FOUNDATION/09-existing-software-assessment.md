---
id: FND-009
title: Existing Software Assessment
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - pom.xml
  - src/main/resources/plugin.yml
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - CHANGELOG.md
  - docs/holograms.md
  - docs/refunds.md
related_documents:
  - ../10-TESTING-QA/10-quality-assessment.md
  - ../13-ROADMAP-CHANGELOG/04-known-issues.md
  - ../13-ROADMAP-CHANGELOG/07-technical-debt-register.md
---

# Existing Software Assessment

## 1. Repository Inventory Summary

Inspected on `2026-12-29` on branch `develop` (above commit `370bcfb`; initially baselined at `bf537ab` on `master`):

| Category | Count | Details |
|---|---|---|
| Java source files (`src/main/java`) | `114` | `12,431` raw lines (`10,703` non-blank lines), `42` packages containing `.java` files under `com.muhammaddaffa.nextgens`. |
| Resource files (`src/main/resources`) | `16` | `plugin.yml`, `config.yml`, `events.yml`, `generators.yml`, `generators_example.yml`, `generators/elemental_generators.yml`, `generators/orion_generators.yml`, `shop.yml`, `worth.yml`, `webhook.yml`, `data.yml`, 5 files under `gui/`. |
| Bundled generator definitions | `28` | `24` in `generators.yml`, `2` in `elemental_generators.yml`, `2` in `orion_generators.yml`. |
| Test files (`src/test/`) | `0` | Maintained outside the repo in a private external workspace per `AGENTS.md`. |
| Existing repo docs | `6` | `AGENTS.md`, `CHANGELOG.md`, `CODEX_WORKFLOW.md`, `docs/holograms.md`, `docs/refunds.md`, `update_logs/` (4 files: `1.0.9`, `1.1.0`, `1.1.1`, `1.2.2`). |
| CI / Build files | `5` | `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, `.github/workflows/build-test-jar.yml`. |
| Shaded dependencies | `2` | `MDLib:2.4.9`, `HikariCP:7.1.0` (relocated under `com.muhammaddaffa.nextgens.*`). *(`bstats-bukkit:3.1.0` removed in `1.3.7`.)* |
| Provided dependencies | `18` | `18` `<scope>provided</scope>` POM entries (`17` libraries counting `plotsquared-core` + `plotsquared-bukkit` together): Spigot API `1.21.11-R0.1-SNAPSHOT`, VaultAPI `1.7.1`, PlaceholderAPI `2.12.3`, ShopGUIPlus `3.2.0`, SuperiorSkyblockAPI `2026.3`, BentoBox `3.23.4`, DecentHolograms `2.10.2`, HolographicDisplays `3.0.5`, FancyHolograms `2.10.0`, WildToolsAPI `2026.3`, DeluxeSellwandsAPI `32c`, LWC `2.4.2`, AdvancedChestsAPI `3.3`, PlotSquared `7.6.0` (core+bukkit), SquirrelID `0.3.2`, Slimefun4 `RC-37`, Bolt `1.2.22`. |

## 2. Type Breakdown Across the 114 Java Files

- **Classes**: `94` (including `NextGens`, managers, listeners, commands, subcommands, GUIs, API events, providers, helpers)
- **Records**: `15` (`AutosellManager`, `ChunkCoord`, `GeneratorLoadChunkListener`, `Drop`, `Generator`, `GeneratorBreakListener`, `GeneratorPlaceListener`, `GeneratorPreventionListener`, `GeneratorSlimefunPreventionListener`, `GeneratorUpgradeListener`, `PlayerJoinListener`, `BentoListener`, `SSB2Listener`, `HandSellListener`, `PlayableSound`; see [`../14-TECHNICAL-REFERENCE/01-complete-class-index.md`](../14-TECHNICAL-REFERENCE/01-complete-class-index.md))
- **Interfaces**: `2` (`HologramProvider`, `SellMultiplierProvider`)
- **Abstract classes**: `2` (`GensRequirement`, `GensRunnable`)
- **Enums**: `1` top-level (`InteractAction`) + `1` nested (`Event.Type`)

## 3. Architectural Strengths

- **Strong modularity since v1.2.2**: Clean separation into `generators`, `events`, `sell`, `sellwand`, `autosell`, `worth`, `users`, `refund`, `hologram`, `hooks`, `discord`, `database`, `gui`, `commands`, `api`.
- **Resilient pending refund queue (`RefundManager`)**: Serialized delivery, overflow-only persistence in `data.yml`, stack-limit-aware slot calculation, Folia reflective `EntityScheduler` bridge, shutdown/disconnect safety.
- **Lazy chunk-indexed generator loading (`GeneratorManager` + `ChunkCoord`)**: Avoids loading all generators for unloaded worlds into memory at boot; startup aborts cleanly if DB load fails.
- **Coalesced transactional DB write batching (`DatabaseManager`)**: Deduplicates writes by location, batches up to 100 rows per transaction, retries on failure, flushes cleanly on disable.
- **Isolated optional hologram loading (`HologramManager`)**: Lambda factories avoid eager class resolution of missing hologram plugins; deterministic fallback order.
- **Transaction guards on selling & generator actions**: `SellManager#activeSales` prevents recursive double-selling of the same inventory instance; `GeneratorActionHelper` uses reservation sets + pre/post-withdrawal revalidation + automatic refund on stale state.

## 4. Critical & High-Severity Issues Discovered in Source

| ID | Severity | Location | Verified Finding |
|---|---|---|---|
| `RSK-001` | **CRITICAL** *(Fixed in `1.3.7`)* | `EventManager.java` | ~~**Inverted chance logic & infinite recursion**: `nextDouble(100.0) < event.getChance()` rejects `chance: 100` (causes `StackOverflowError`); `getNextEvent()` can also loop infinitely or bypass `onlyByCommand` on wrap.~~ — replaced with non-recursive weighted selection, `CopyOnWriteArrayList`, `volatile` state, and template cloning. |
| `RSK-002` | **CRITICAL** *(Fixed in `1.3.7`)* | `SellDataCalculator.java`, `GensExpansion.java` | ~~**Multiplier discontinuity cliff**: `totalMultiplier < 1` multiplies by `(m + 1)`, while `>= 1` multiplies by `m`. Thus `0.99` pays `1.99x`, whereas `1.0` pays `1.0x` (almost halving payout!).~~ — now uses direct `BigDecimal` multiplication `finalAmount = baseAmount * totalMultiplier` (no `+1`, no artificial `1.0` floor; defaults to `1.0x` only when no multiplier provider is active), respects `player-multiplier-limit`, and is reused by `%nextgens_multiplier*%`. |
| `RSK-003` | **CRITICAL** *(Fixed in `1.3.7`)* | `GeneratorTask.java`, `ActiveGenerator.java` | ~~**Multi-thread & dupe hazard**: Unsynchronized `HashMap` `hologramMap`, async Bukkit access (`isChunkLoaded`, `hologram.spawn/destroy`), duplicate region task dispatch under lag (`timer` reset occurs inside async-queued region task), negative interval possible with stacked boosts, NPE on command-only drop autosell.~~ — now uses `ConcurrentHashMap`, `dispatchPending` claim + immediate timer reset, `0.25s` floor, per-tick player/chunk caches, main-thread execution on Spigot/Paper, and region dispatch on Folia. |
| `RSK-004` | **CRITICAL** *(Fixed in `1.3.7`)* | `CorruptionTask.java` | ~~**Broken broadcast & ignored flag**: Broadcasts `actuallyCorrupted` before deferred `sync(...)` callbacks increment it; ignores per-generator `corrupted.enabled` flag!~~ — now filters `corrupted.enabled` + `HashSet` blacklist, rolls `nextDouble(100.0) < chance`, and batches events + broadcast in one `sync()` call. |
| `RSK-005` | **HIGH** *(Fixed in `1.3.7`)* | `NextGens.java:267` | ~~**Typo disables Slimefun hook**: Checks `pm.isPluginEnabled("Slimfun")` instead of `"Slimefun"`.~~ — corrected to `"Slimefun"`. |
| `RSK-006` | **HIGH** *(Fixed in `1.3.7`)* | `RepairGensCommand.java:15`, `config.yml:133` | ~~**`/repairgens` disabled by default**: Code gates registration on `commands.repair_gens.enabled`, which is absent in bundled `config.yml`.~~ — added `enabled: true` default and `getBoolean(..., true)` fallback. |
| `RSK-007` | **HIGH** *(Fixed in `1.3.7`)* | `GeneratorBreakListener.java:111-115,132-136` | ~~**Ghost generator on corrupted break (`animation-break: true`)**: Does not cancel `BlockBreakEvent` when generator is corrupted, destroying the block while keeping DB record.~~ — cancels both `BlockBreakEvent` and `PlayerInteractEvent` when `active.isCorrupted()`. |
| `RSK-008` | **HIGH** *(Fixed in `1.3.7`)* | `BentoListener.java`, `SSB2Listener.java` | ~~**Global wipe on island event**: Removes ALL generators owned by the player across all worlds/islands instead of scoping to the affected island; leaks holograms.~~ — now island-scoped (`inIslandSpace` / `isInside`) with lazy unloaded-chunk cleanup (`nextgens_pending_removals`), `owner` index, `O(k)` lookup, per-UUID lock, `TeamJoinEvent` wipe removed, and `BlockStackEvent` moved to `HIGHEST`. *(Holograms were already destroyed by `GeneratorTask.destroy` inside `GeneratorManager#onGeneratorRemoved`.)* |
| `RSK-009` | **HIGH** *(Fixed in `1.3.7`)* | `UpgradeGensInventory.java` | ~~**Delay-0 task leak race**: `runTaskTimer(..., 0, upgradeSpeed)` fires before `UPGRADE_RUNNERS.put(...)`, leaking uncancelled repeating tasks when tick 0 cancels.~~ — registered before 1-tick start with synchronized `start()`/`stop()` and expected-task removal. |
| `RSK-010` | **HIGH** *(Fixed in `1.3.7`)* | `Utils.java:82-137` | ~~**Uncapped cashback exploit & wrong display**: `nextgens.cashback.<n>` has no `<= 100` cap (`> 100` creates infinite money); message displays pre-event `cashback` instead of `cashbackEvent.getPercentage()`.~~ — clamped to `[0, 100]` pre- and post-event; displays post-event percentage. |
| `RSK-011` | **HIGH** *(Fixed in `1.3.7`)* | `GensExpansion.java:62-171` | ~~**PAPI NPE & broken placeholder**: Unconditional `userManager.getUser(player)` throws NPE on null player even for global placeholders; `statistics_earnings_string` replaces `.` with `,` before `Double.parseDouble`, always returning `"0"`.~~ — global placeholders evaluated before player/user lookup; `(long) earnings` returned directly; null guards and case-insensitive `statistics_gens_`. |
| `RSK-012` | **HIGH** *(Fixed in `1.3.7`)* | `PlayerSettingsInventory.java` | ~~**Settings never persisted**: Toggling cashback/autosell never calls `userRepository.saveUser(user)`.~~ — persists asynchronously via `userRepository.saveUser(user)` on change. |
| `RSK-013` | **MEDIUM** *(Fixed in `1.3.7`)* | `RemoveMultiplierCommand.java:31`, `config.yml:422` | ~~**Config key typo**: Code reads `messages.multiplier-decrease`; YAML defines `messages.multiplier-decrase`.~~ — renamed to `messages.multiplier-decrease`. |
| `RSK-014` | **MEDIUM** *(Fixed in `1.3.7`)* | `ViewCommand.java:26-29` | ~~**Self `/gens view` broken**: Passing no argument yields `name = null` -> `getUser((String) null)` -> `messages.invalid-user`.~~ — defaults to `userManager.getUser(player)` when `name` is omitted/blank while preserving `/gens view <player>`. |
| `RSK-015` | **MEDIUM** *(Fixed in `1.3.7`)* | `PlayableSound.java:19-30` | ~~**Double sound playback**: Calls `optional.get().play(...)` AND `optional.ifPresent(sound -> sound.play(...))`.~~ — plays once and skips null/blank sound names. |
| `RSK-016` | **MEDIUM** *(Fixed in `1.3.7`)* | `AutosellManager.java`, `Autosell.java` | ~~**Ignored permission interval**: `Autosell.getAutosellInventoryInterval(player)` is never used for timing; global `autosell.inventory-interval` always applies.~~ — resolves lowest positive `nextgens.autosell.inv.<n>` (fallback `autosell.inventory-interval`) in one pass and dispatches via Folia `EntityScheduler`. |
| `RSK-017` | **MEDIUM** *(Fixed in `1.3.7`)* | `generators.yml`, packs & `shop.yml` | ~~**Severe lore/value mismatches**: `slime_generator` drop `'1'` sells for `40` (lore `$3600`); `netherite_generator` upgrade `10000` / repair `5000` (lore `$50M`); `space_generator` swapped drop values; `"Nethrite Generator"` typo.~~ — fixed `"Nethrite"` typo and aligned drop values, upgrade cost (`$50M`), repair costs, and add-on pack lore/tiers. |

*(All CRITICAL, HIGH, and MEDIUM findings `RSK-001`–`RSK-029` have been resolved in `1.3.7`; only low-severity cleanup items grouped under `RSK-030` remain in [`../14-TECHNICAL-REFERENCE/08-risk-register.md`](../14-TECHNICAL-REFERENCE/08-risk-register.md).)*

## 5. Documentation & Internal Metadata Drift

- ~~`docs/holograms.md:21` cites `de.oliver:FancyHolograms:2.9.1`; `pom.xml:289` declares `2.10.0`.~~ *(Synced to `2.10.0` in `1.3.7`.)*
- `config.yml` `messages.help` advertises `/gens resetmax <player|all>`, which only implements `OnlinePlayerArg` (`/gens repair <player|all>` and `messages.global-repair` now work in `1.3.7`). `messages.global-reset` and `messages.give-all` remain unused, and `/gens startcorruption` is missing from `messages.help`.
- ~~`NextGens#connectMetrics()` and `shift-pickup` references.~~ *(Removed in `1.3.7`.)* `Settings.java:47` still reads the removed key `auto-save.enabled`.
- ~~`DatabaseManager.java` sets legacy MySQL driver class `com.mysql.jdbc.Driver`.~~ *(Resolved in `1.3.7` via auto-detection preferring `com.mysql.cj.jdbc.Driver` with fallback.)*

## 6. Overall Maturity Assessment

NextGens `1.3.7` (unreleased) represents a **mature, feature-rich, production-used Gens plugin** undergoing active stability/compatibility hardening (1.21 loading, shutdown safety, refund queue isolation, FancyHolograms isolation, auto-sell multipliers, telemetry removal, all `RSK-001`–`RSK-029` critical/high/medium fixes, `owner` SQL indexing with lazy unloaded-chunk cleanup, `O(1)` player name caching and non-blocking `/gens trust`, coalesced dirty-user persistence, Folia-safe particles/notifications/view pickups, and externalized `pickup-in-progress`/`console-usage`/`invalid-target` messages). Its remaining engineering debt lies in **low-severity polish (`RSK-030`)**, **minor command/help-text alignment**, and **missing in-repo automated tests**.
