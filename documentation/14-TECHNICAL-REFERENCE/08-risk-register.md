---
id: REF-008
title: Complete Risk Register
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - ../09-SECURITY-PERFORMANCE/10-known-security-risks.md
  - ../13-ROADMAP-CHANGELOG/04-known-issues.md
---

# Complete Risk Register (`RSK-001` – `RSK-030`)

| ID | Severity | Location | Finding Summary |
|---|---|---|---|
| `RSK-001` | CRITICAL *(Fixed in `1.3.7`)* | `EventManager.java` | ~~Inverted random chance / `StackOverflowError` / template mutation~~ — replaced with non-recursive weighted selection, `CopyOnWriteArrayList`, `volatile` state, and template cloning. |
| `RSK-002` | CRITICAL *(Fixed in `1.3.7`)* | `SellDataCalculator.java`, `GensExpansion.java` | ~~Multiplier cliff at `1.0`~~ — now uses direct `BigDecimal` multiplication `finalAmount = baseAmount * totalMultiplier` (no `+1`, no artificial `1.0` floor; defaults to `1.0x` only when no multiplier provider is active), respects `player-multiplier-limit`, and is reused by `%nextgens_multiplier*%`. |
| `RSK-003` | CRITICAL *(Fixed in `1.3.7`)* | `GeneratorTask.java`, `ActiveGenerator.java` | ~~Async Bukkit calls, plain `HashMap`, lag dupe, negative interval, command-only autosell NPE~~ — now uses `ConcurrentHashMap`, `dispatchPending` claim + immediate timer reset, `0.25s` floor, per-tick player/chunk caches, main-thread on Paper/Spigot and region dispatch on Folia. |
| `RSK-004` | CRITICAL *(Fixed in `1.3.7`)* | `CorruptionTask.java` | ~~Broadcast race, ignored `corrupted.enabled`, `nextDouble(101)`~~ — now filters `corrupted.enabled` + `HashSet` blacklist, rolls `nextDouble(100.0) < chance`, batches events + broadcast in one `sync()` call. |
| `RSK-005` | HIGH *(Fixed in `1.3.7`)* | `NextGens.java:267` | ~~`"Slimfun"` typo disables Slimefun protection listener.~~ — corrected to `"Slimefun"`. |
| `RSK-006` | HIGH *(Fixed in `1.3.7`)* | `RepairGensCommand.java:15`, `config.yml:133` | ~~Missing `commands.repair_gens.enabled` disables `/repairgens` by default.~~ — added `enabled: true` default in `config.yml` and `getBoolean(..., true)` fallback in `RepairGensCommand`. |
| `RSK-007` | HIGH *(Fixed in `1.3.7`)* | `GeneratorBreakListener.java:111-115,132-136` | ~~Missing `event.setCancelled(true)` on corrupted break (`animation-break: true`) creates ghost generator.~~ — now cancels both `BlockBreakEvent` and `PlayerInteractEvent` when `active.isCorrupted()`. |
| `RSK-008` | HIGH *(Fixed in `1.3.7`)* | `BentoListener.java`, `SSB2Listener.java`, `GeneratorManager.java`, `DatabaseManager.java` | ~~Wipes all generators across all worlds/islands; leaks holograms; SSB2 cancels `BlockStackEvent` at `MONITOR`.~~ — now island-scoped (`inIslandSpace` / `isInside`) across loaded and unloaded chunks with lazy chunk-load AIR cleanup (`nextgens_pending_removals`), `owner` index, `O(k)` lookup, per-UUID anti-dupe lock, `TeamJoinEvent` wipe removed, `BlockStackEvent` at `HIGHEST` (`ignoreCancelled = true`). *(Holograms were already destroyed via `GeneratorTask.destroy` in `onGeneratorRemoved`.)* |
| `RSK-009` | HIGH *(Fixed in `1.3.7`)* | `UpgradeGensInventory.java` | ~~Delay-0 `runTaskTimer` race leaks repeating task before `UPGRADE_RUNNERS.put()`.~~ — registers task before 1-tick start, synchronized `start()`/`stop()`, removes by expected task, cancels on page change/left-click/shutdown. |
| `RSK-010` | HIGH *(Fixed in `1.3.7`)* | `Utils.java:82-137` | ~~Uncapped `nextgens.cashback.<n>` (>100% infinite money); displays pre-event `cashback`.~~ — clamps permission and post-event percentage to `[0, 100]`, guards finite positive amounts, displays post-event percentage. |
| `RSK-011` | HIGH *(Fixed in `1.3.7`)* | `GensExpansion.java:62-171` | ~~NPE on null player; `statistics_earnings_string` always `"0"`.~~ — handles global placeholders before player/user lookup, formats `(long) earnings` directly, adds config/null guards, makes `statistics_gens_` case-insensitive. |
| `RSK-012` | HIGH *(Fixed in `1.3.7`)* | `PlayerSettingsInventory.java` | ~~Settings toggles never persisted via `saveUser(user)`.~~ — saves asynchronously via `UserRepository#saveUser(user)` whenever a setting changes. |
| `RSK-013` | MEDIUM *(Fixed in `1.3.7`)* | `RemoveMultiplierCommand.java:31`, `config.yml:422` | ~~Reads `multiplier-decrease`; `config.yml:409` spells `multiplier-decrase`.~~ — renamed to `messages.multiplier-decrease`. |
| `RSK-014` | MEDIUM *(Fixed in `1.3.7`)* | `ViewCommand.java:26-29` | ~~`/gens view` without arg fails with `invalid-user`.~~ — defaults to `userManager.getUser(player)` when `name` is omitted/blank while preserving `/gens view <player>`. |
| `RSK-015` | MEDIUM *(Fixed in `1.3.7`)* | `PlayableSound.java:19-30` | ~~Double `XSound` playback.~~ — removed duplicate `optional.ifPresent(...)` call and added null/blank guards. |
| `RSK-016` | MEDIUM *(Fixed in `1.3.7`)* | `AutosellManager.java`, `Autosell.java` | ~~Ignores per-player `nextgens.autosell.inv.<n>` interval; Folia unsafe.~~ — resolves lowest positive `nextgens.autosell.inv.<n>` (fallback `autosell.inventory-interval`) in one pass and dispatches via Folia `EntityScheduler`. |
| `RSK-017` | MEDIUM *(Fixed in `1.3.7`)* | `generators.yml`, `orion_generators.yml`, `elemental_generators.yml`, `shop.yml` | ~~Severe lore/price mismatches (`slime_generator`, `netherite_generator`, `anchor`, `space_generator`).~~ — fixed `"Nethrite"` typo and aligned drop values, tier numbers, upgrade cost, and repair costs with lore and `shop.yml`. |
| `RSK-018` | MEDIUM | `RepairCommand.java:20-27` | Runs async unsynced; never persists repaired state; ignores `"all"`. |
| `RSK-019` | MEDIUM *(Fixed in `1.3.7`)* | `SellwandManager.java`, `SellwandCommand.java` | ~~`uses == 0` becomes `-1` (unlimited); no stack-size check.~~ — normalizes non-unlimited `uses >= 1`, breaks exhausted `uses <= 0` wands (`!= -1`), and requires `stack.getAmount() == 1`. |
| `RSK-020` | MEDIUM *(Fixed in `1.3.7`)* | `GeneratorPreventionListener.java` | ~~`MONITOR` explosion mutation without `ignoreCancelled`; ignores lava; sponge checks wrong block.~~ — explosions moved to `HIGHEST` (`ignoreCancelled = true`), blocks liquids/lava/cauldrons/dragon egg, filters `SpongeAbsorbEvent#getBlocks()`. |
| `RSK-021` | MEDIUM *(Fixed in `1.3.7`)* | `GeneratorUpgradeListener.java:29` | ~~`MONITOR` without `ignoreCancelled` mutates game state on cancelled clicks.~~ — moved to `HIGHEST` with `ignoreCancelled = true`. |
| `RSK-022` | MEDIUM | `DiscordWebHook.java` / `DiscordExecute.java` | SSRF/redirect/non-HTTPS risk, JSON escape gap, no `allowed_mentions`, blank URL retry spam, no shutdown drain. |
| `RSK-023` | MEDIUM | `DatabaseManager.java:36,58,95` | Hardcoded SQLite path, legacy `com.mysql.jdbc.Driver`, MySQL `TEXT UNIQUE` strict DDL failure. |
| `RSK-024` | MEDIUM *(Fixed in `1.3.7`)* | `GeneratorDupeFixListener.java` | ~~Non-thread-safe `HashMap` `delayMap` memory leak.~~ — switched to `ConcurrentHashMap`, evicts expired entries on break and removes UUID on `PlayerQuitEvent`. |
| `RSK-025` | MEDIUM *(Fixed in `1.3.7`)* | `SellManager.java`, `User.java`, `NextGens.java` | ~~`sell(Player, ItemStack)` bypasses lock/events/save; rollback overwrites slots/dupes on post-credit exception.~~ — fires `SellCommandUseEvent`, zeroes stack pre-deposit, detects post-credit exceptions, avoids overwriting occupied rollback slots, synchronizes `User` stats, and batches dirty-user saves every 5s + on shutdown. |
| `RSK-026` | MEDIUM | `TrustCommand.java:70`, `User.java:224-231` | Blocking `getOfflinePlayer(String)`; NPE in `User#isMember(String)`; missing `messages.invalid-target`. |
| `RSK-027` | MEDIUM *(Fixed in `1.3.7`)* | `NextGens.java:248-262` | ~~DeluxeSellwands price hook unboxes nullable `Double` (NPE risk).~~ — null/finite/positive guards added to both `DeluxeSellwands` and `WildTools` hooks. |
| `RSK-028` | MEDIUM | `ViewInventory.java:83-109` | Reads `generator-break-options` from `view_gui.yml`; skips `broken-pickup` & `STOPPING`. |
| `RSK-029` | MEDIUM | `GeneratorPlaceListener`, `FixHelper`, `UpdateHelper`, `BreakListener`, `NotifyTask` | Off-thread `spawnParticle`, `createBlockData`, and `playSound` calls. |
| `RSK-030` | LOW | `UserRepository`, `Settings`, `FormatBalance`, `UpgradeInventory`, `ShopInventory` | Positional `ResultSet` indices; dead keys; `FormatBalance` stops at `Q`; PAPI `null` player in `UpgradeInventory`; negative shop cost unvalidated. |
