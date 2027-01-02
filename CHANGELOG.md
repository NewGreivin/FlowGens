# Changelog

## 1.4.1 — Unreleased

### Changed
- Replaced per-drop `ArrayList` allocation and `Collections.shuffle()` in `Generator#getRandomDrop()` with a precomputed cumulative-weight table (`WeightedDropList` / `DropTable`), preserving the 13-arg `Generator` API and `Generator#addDrop()` mutability with zero allocations per drop.
- Staggered `GeneratorTask` across 5 tick buckets (`period = 1`, `TICK_STEP_SECONDS = 0.25`), added an `online-only` fast path iterating `1/5` of online owners via `GeneratorManager#getActiveLocationsForOwner()` (skipping offline owners when no generator overrides `online-only: false`), maintained pre-sharded active buckets for fallback mode, cached blacklisted worlds and per-world `WorldBoostSettings`, and replaced boxed `HashMap<Long, Boolean>` chunk checks with a zero-boxing stamped primitive `ChunkStampTable` (pruned every 1,200 ticks and on `clearHologram()`).
- Coalesced `RefundManager` `data.yml` writes onto its existing 1-second (20-tick) timer via `dirtyPlayers` and `flushPendingSaves()` to eliminate synchronous disk/YAML spikes during burst overflows (e.g. `/gens give all`), while still flushing immediately when stopped, before `start()`, and during `stop()`/`saveAll()`.
- Stopped recording empty chunks (chunks with no generators in `generatorsByChunk`) in `NextGens.LOADED_CHUNKS` and bypassed `loadingChunks` churn inside `GeneratorManager#requestChunkLoad()`, eliminating unbounded exploration memory growth with zero extra SQL queries.
- Unified all sell paths (`/sell`, sellwand, inventory autosell, and generator autosell) in `SellManager` onto the coalesced dirty-user batch flush and lowered `DIRTY_USER_FLUSH_TICKS` from `100L` (`5s`) to `60L` (`3s`), eliminating per-sale SQL writes and console spam while tightening the hard-crash stats window.

## 1.4.0 — Released (2026-12-30)

### Added
- High-scale generator pickup/removal pipeline across loaded and unloaded chunks: indexed `owner` in `nextgens_generator` (`idx_nextgens_generator_owner`), added `nextgens_pending_removals` for lazy AIR cleanup on natural chunk load (never forcing chunk loads), switched `GeneratorManager#getActiveGenerator(UUID)` to `O(k)` per-owner lookups, added a per-UUID anti-duplication removal lock, and grouped `RefundManager#giveGeneratorItems` by generator type.
- Global `/pickupgens` support across all worlds and unloaded chunks with async SQL removal and region-safe block clearing.
- Global admin command modes:
  - `/gens repair all` — repairs loaded and unloaded corrupted generators, removes corrupted holograms, persists to SQL, and sends `messages.global-repair`.
  - `/gens resetmax all` — resets bonus slots in memory and persists with a single serialized SQL `UPDATE`, sending `messages.global-reset`.
  - `/gens give all <generator> [amount]` — snapshots online players, caps `amount` to `1..10,000`, delivers in batches of `50` players/tick (with Folia `EntityScheduler` dispatch), and sends `messages.give-all`.
- New configurable keys in `config.yml`: `commands.repair_gens.enabled: true` (enables `/repairgens` by default), `messages.pickup-in-progress` (`{player}`), `messages.console-usage` (`{command}`), and `messages.invalid-target`.
- Quintillion (`"Qi"`, `10^18`) suffix in `FormatBalance` covering the full `long` range, with a shared `static final` suffix map.
- Support for free (`cost: 0`) promotional items in `/genshop` without calling `VaultEconomy.withdraw(0)`.
- `O(1)` bidirectional `UUID <-> name` caching in `UserManager`/`User`, populated on user load and `PlayerJoinEvent`.
- `SellCommandUseEvent` dispatch in generator auto-sell (`SellManager#sell(Player, ItemStack)`).
- `DiscordExecute.shutdown()` called cleanly during `NextGens#onDisable()`.

### Changed
- Rebranded plugin authorship from `aglerr` to `NewGreivin` in `plugin.yml`, `config.yml` headers, `messages.help`, `messages.help-normal`, and `GensExpansion#getAuthor()`, and synced `GensExpansion#getVersion()` to the plugin version.
- Updated `MDLib` to `2.4.9` (from `2.4.5` in `1.3.6`) and kept emitted bytecode at Java `21` (`<release>21</release>`) while building with JDK `25`.
- Generator auto-sell now applies the player's sell multiplier and configured multiplier cap.
- Activated per-player `nextgens.autosell.inv.<seconds>` intervals (lowest positive wins, falling back to `autosell.inventory-interval`) in `AutosellManager` with single-pass permission resolution and Folia `EntityScheduler` dispatch.
- `/gens reload` now restarts `NotifyTask` to apply updated `corruption.notify.interval` values without requiring a restart.
- `GiveCommand` now resolves targets via `StringArg` (sending `messages.target-not-found` for offline/unknown players) and clamps `amount` to `1..10,000`.
- Synced `config.yml` `messages.help` with `/gens give <player|all> <generator> [amount]`, `/gens resetmax <player|all>`, `/gens repair <player|all>`, and `/gens startcorruption`.
- Synced `docs/holograms.md` FancyHolograms version reference to `2.10.0` (matching `pom.xml`).

### Fixed
- Restored loading on Minecraft `1.21` and fixed errors during plugin shutdown.
- Fixed `EventManager` random/sequential event selection (inverted chance check, recursion/`StackOverflowError`, template mutation on load, and thread safety).
- Fixed `SellDataCalculator` to apply `totalMultiplier` directly with `BigDecimal` precision (`finalAmount = baseAmount * totalMultiplier`, supporting multipliers `< 1.0` without `+1` or an artificial `1.0` floor, defaulting to `1.0x` only when no multiplier provider is active) and reused it in PlaceholderAPI multipliers.
- Hardened `GeneratorTask` for high generator counts and concurrency (`ConcurrentHashMap` holograms, `O(1)` per-tick player/chunk caches, main-thread execution on Spigot/Paper with region dispatch on Folia, dispatch claim to prevent lag-induced duplicate drops, `0.25s` minimum interval clamp, and null-safe command-only autosell).
- Fixed `CorruptionTask` broadcast race condition, per-generator `corrupted.enabled` enforcement, `0..100` chance roll, `O(1)` blacklist lookup, and batched sync dispatch.
- Fixed Slimefun hook typo (`"Slimfun"` -> `"Slimefun"`) so `GeneratorSlimefunPreventionListener` registers properly.
- Fixed ghost generators when attempting to break a corrupted generator (cancelled both `BlockBreakEvent` and `PlayerInteractEvent` when `active.isCorrupted()`).
- Fixed `UpgradeGensInventory` repeating task leak race (register before 1-tick start, synchronized start/stop, expected-task removal, and cancel on page change/left-click/shutdown).
- Capped cashback percentages to `[0, 100]` in `Utils#getCashback` and `Utils#performCashback` (post-event), guarded finite positive amounts, and displayed the post-event percentage in `messages.cashback`.
- Fixed `GensExpansion` null-player NPE on global placeholders, fixed `statistics_earnings_string` formatting without `NumberFormatException`/int overflow, added null guards, and made `statistics_gens_` case-insensitive.
- Persisted `PlayerSettingsInventory` toggle changes asynchronously via `UserRepository#saveUser`.
- Fixed `BentoListener` and `SSB2Listener`: scoped generator removal to the affected island (`inIslandSpace` / `isInside`), removed blind `TeamJoinEvent` wipe in BentoBox, moved SSB2 `BlockStackEvent` cancellation from `MONITOR` to `HIGHEST` (`ignoreCancelled = true`), added bounded retries when an owner removal is in flight, and skipped empty refund calls.
- Fixed `config.yml` typo `messages.multiplier-decrase` -> `messages.multiplier-decrease` to match `RemoveMultiplierCommand`.
- Fixed `/gens view` without arguments to open the executing player's own generator view while keeping `/gens view <player>` intact.
- Removed duplicate `XSound` playback in `PlayableSound#play` and added null/blank guards.
- Fixed bundled generator YAML typos and price/lore mismatches across `generators.yml`, `orion_generators.yml`, `elemental_generators.yml`, and `shop.yml` (`"Nethrite"` -> `"Netherite"`, slime/melon/snow/space drop values & lore, coal drop lore, and `tube_coral`/`netherite`/`anchor`/`omega`/`snow` repair & upgrade costs).
- Hardened `SellwandManager` & `SellwandCommand`: normalized `uses == 0` on creation, prevented `uses <= 0` (other than `-1`) from wrapping into unlimited uses, and rejected stacked sellwands (`amount != 1`).
- Fixed `GeneratorPreventionListener` to handle `EntityExplodeEvent`/`BlockExplodeEvent` at `HIGHEST` with `ignoreCancelled = true`, block lava/liquid/dragon-egg flow into generators, and filter absorbed generator blocks in `SpongeAbsorbEvent`.
- Moved `GeneratorUpgradeListener` from `MONITOR` to `HIGHEST` with `ignoreCancelled = true` so cancelled interactions do not open GUIs or mutate generators.
- Replaced `GeneratorDupeFixListener.delayMap` with `ConcurrentHashMap` and evicted expired/disconnected entries on break and `PlayerQuitEvent`.
- Hardened `SellManager`: pre-deposit stack zeroing, post-credit exception detection, non-overwriting slot rollback, thread-safe `User` stats, and coalesced 5s batch persistence + shutdown flush for generator autosales.
- Fixed nullable `Double` unboxing NPE in `DeluxeSellwands` and `WildTools` price provider hooks.
- Hardened `DiscordWebHook` and `DiscordExecute`: skipped notifications silently when `webhook-event.url` is blank, enforced HTTPS official Discord domains without redirects (`URI#toURL`), escaped full RFC 8259 control characters, added `"allowed_mentions":{"parse":[]}`, and bounded the queue to `256` chunks.
- Hardened `DatabaseManager`: kept SQLite `generators.db` inside `NextGens#getDataFolder()` (creating parent directories if needed), auto-detected modern MySQL/MariaDB JDBC drivers (`com.mysql.cj.jdbc.Driver` fallback), and used `VARCHAR(255) UNIQUE` on MySQL for strict key-length compliance.
- Eliminated main-thread lag and NPEs in `/gens trust` and `User` lookups: moved uncached `OfflinePlayer(String)` lookups off the main thread with username syntax validation and per-player spam protection, and added null-safe handling in `User#getMemberNames`/`isMember`/`removeMember`.
- Fixed `ViewInventory` pickup handling: enforced `NextGens.STOPPING` and `broken-pickup` (sending `messages.pickup-broken`), read `generator-break-options` from main `config.yml` instead of `view_gui.yml`, guarded nullable user/world names, and cleared blocks via `GeneratorManager#clearGeneratorBlock` for Folia/lazy-chunk safety.
- Dispatched generator particles and corruption reminder sounds on their owning main/region/entity threads (`GeneratorParticle` with cached `BlockData`, `GeneratorPlaceListener`, `GeneratorBreakListener`, `GeneratorFixHelper`, `GeneratorUpdateHelper`, and `NotifyTask` with Folia `EntityScheduler`).
- Switched `UserRepository` to explicit column selection and named `ResultSet` reads, added transactional chunked batch saves (`250` rows/batch) serialized under a write lock, and synchronized `User#bonus` accessors.
- Fixed `UpgradeInventory` to pass the viewing player (instead of `null`) to PlaceholderAPI, isolated PlaceholderAPI calls behind `isPluginEnabled("PlaceholderAPI")`, and added null-safe `title`/`display-name` fallbacks.
- Validated `ShopInventory` costs to block negative/non-finite prices (logging a warning and failing safely) and added `NextGens.STOPPING` and null `items` section guards.

### Removed
- Removed `bStats` metrics reporting (`org.bstats:bstats-bukkit:3.1.0`), Spigot/BuiltByBit production IDs, the Spigot `UpdateChecker` (and its `nextgens.notifyupdate` permission), and the legacy author Discord link from `config.yml`.
- Removed unused `Settings.AUTO_SAVE_ENABLED` (`auto-save.enabled`) and stale imports from `Settings.java`.

### Migration Notes
- **Multipliers `< 1.0`**: Payouts now follow `baseAmount * totalMultiplier` directly (e.g., `0.5x` pays `50%` instead of `150%`). Review custom multiplier configs before deploying.
- **`/repairgens` default**: Now enabled by default when `commands.repair_gens.enabled` is omitted. Set `commands.repair_gens.enabled: false` explicitly to keep it disabled.
- **Discord webhooks**: Only `https://` URLs pointing to official Discord webhook hosts (`/api/webhooks/...`) are accepted; non-HTTPS or custom proxy hosts are rejected.
- **Removed telemetry/field**: `nextgens.notifyupdate` no longer has effect, and internal `utils.Settings.AUTO_SAVE_ENABLED` has been removed.

## 1.3.6 — Released

Previous release; its approved customer-facing release notes remain in the published update history.
