# Changelog

## 1.3.7 — Unreleased

[+] Fixed loading on 1.21.
[+] Fixed errors when disabling the plugin.
[+] Fixed update checks continuing after shutdown.
[+] Generator auto-sell now applies the player's sell multiplier and configured multiplier cap.
[-] Removed bStats metrics reporting and Spigot/BuiltByBit production IDs and update checker.
[+] Fixed EventManager random/sequential event selection (inverted chance check, recursion/StackOverflowError, template mutation on load, and thread safety).
[+] Fixed SellDataCalculator to apply totalMultiplier directly with BigDecimal precision (finalAmount = baseAmount * totalMultiplier, supporting multipliers < 1.0 without +1 or artificial 1.0 floor, defaulting to 1.0x only when no multiplier provider is active) and reused it in PlaceholderAPI multipliers.
[+] Hardened GeneratorTask for high generator counts and concurrency (ConcurrentHashMap holograms, O(1) per-tick player/chunk caching, main-thread execution on Spigot/Paper with region dispatch on Folia, dispatch claim to prevent lag-induced duplicate drops, clamped minimum interval, null-safe command-only autosell).
[+] Fixed CorruptionTask broadcast race condition, per-generator corrupted.enabled enforcement, 0..100 chance roll, O(1) blacklist lookup, and batched sync dispatch.
[+] Fixed Slimefun hook typo ("Slimfun" -> "Slimefun") so GeneratorSlimefunPreventionListener is registered when Slimefun is enabled.
[+] Enabled /repairgens by default (added commands.repair_gens.enabled: true to config.yml and defaulted missing key to true in RepairGensCommand).
[+] Fixed ghost generators when attempting to break a corrupted generator (cancelled BlockBreakEvent and PlayerInteractEvent when active.isCorrupted()).
[+] Fixed UpgradeGensInventory repeating task leak race (register task before starting with 1-tick delay, synchronized start/stop, expected-task removal, and cancel on page change/left-click/shutdown).
[+] Capped cashback percentages to [0, 100] in Utils#getCashback and Utils#performCashback (post-event), guarded finite positive amounts, and displayed the post-event percentage in messages.cashback.
[+] Fixed GensExpansion null-player NPE on global placeholders, fixed statistics_earnings_string formatting without NumberFormatException/int overflow, added null guards, and made statistics_gens_ case-insensitive.
[+] Persisted PlayerSettingsInventory toggle changes asynchronously via UserRepository#saveUser.
[+] Fixed BentoListener and SSB2Listener (RSK-008): scoped generator removal to the affected island (inIslandSpace / isInside), removed blind TeamJoinEvent wipe in BentoBox, moved SSB2 BlockStackEvent cancellation from MONITOR to HIGHEST (ignoreCancelled = true), added bounded retries when an owner removal is already in flight, and skipped empty refund calls.
[+] Added high-scale generator pickup/removal pipeline for loaded and unloaded chunks: indexed owner in nextgens_generator (idx_nextgens_generator_owner), added nextgens_pending_removals for deferred lazy AIR cleanup on natural chunk load (never forcing chunk loads), switched GeneratorManager#getActiveGenerator(UUID) to O(k) per-owner lookup, added anti-dupe per-UUID removal lock, made /pickupgens global and async-safe with region block clearing, and grouped RefundManager#giveGeneratorItems by generator type.
[+] Moved the concurrent pickup busy notice from PickupCommand to config.yml under messages.pickup-in-progress ({player}).
[+] Moved the console player-target usage message from PickupCommand, SellCommand, and ShopCommand to config.yml under messages.console-usage ({command}).
[+] Fixed config.yml typo messages.multiplier-decrase -> messages.multiplier-decrease to match RemoveMultiplierCommand (RSK-013), and synced docs/holograms.md FancyHolograms version to 2.10.0 (matching pom.xml).
[+] Fixed /gens view without arguments to open the executing player's own generator view while keeping /gens view <player> intact (RSK-014).
[+] Removed duplicate XSound playback in PlayableSound#play and added null/blank guards (RSK-015).
[+] Wired per-player nextgens.autosell.inv.<seconds> intervals (lowest positive wins, falling back to autosell.inventory-interval) into AutosellManager with single-pass permission resolution and Folia EntityScheduler dispatch (RSK-016).
[+] Fixed bundled generator YAML typos and price/lore mismatches across generators.yml, orion_generators.yml, elemental_generators.yml, and shop.yml ("Nethrite" -> "Netherite", slime/melon/snow/space drop values & lore, coal drop lore, and tube_coral/netherite/anchor/omega/snow repair & upgrade costs) (RSK-017).
[+] Hardened SellwandManager & SellwandCommand: normalized uses == 0 on creation, prevented uses <= 0 (other than -1) from wrapping into unlimited uses, and rejected stacked sellwands (amount != 1) (RSK-019).
[+] Fixed GeneratorPreventionListener to handle EntityExplodeEvent/BlockExplodeEvent at HIGHEST with ignoreCancelled = true, block lava/liquid/dragon-egg flow into generators, and filter absorbed generator blocks in SpongeAbsorbEvent (RSK-020).
[+] Moved GeneratorUpgradeListener from MONITOR to HIGHEST with ignoreCancelled = true so cancelled interactions do not open GUIs or mutate generators (RSK-021).
[+] Replaced GeneratorDupeFixListener.delayMap with ConcurrentHashMap and evicted expired/disconnected entries on break and PlayerQuitEvent (RSK-024).
[+] Hardened SellManager: added SellCommandUseEvent dispatch, pre-deposit stack zeroing, post-credit exception check, non-overwriting slot rollback, thread-safe User stats, and coalesced 5s batch persistence + shutdown flush for generator autosales (RSK-025).
[+] Fixed nullable Double unboxing NPE in DeluxeSellwands and WildTools price provider hooks (RSK-027).
[+] Fixed /gens repair <player|all> to repair both loaded and unloaded corrupted generators safely, destroy corrupted holograms, persist repaired state to SQL, and support the global "all" target (RSK-018).
[+] Hardened DiscordWebHook and DiscordExecute: skipped notifications silently when webhook-event.url is blank, enforced HTTPS Discord domains without redirects (URI#toURL), escaped full RFC 8259 control characters, added allowed_mentions={"parse":[]}, bounded the queue, and stopped cleanly on shutdown (RSK-022).
[+] Hardened DatabaseManager: kept SQLite generators.db inside NextGens#getDataFolder() (creating parent folders if needed), auto-detected modern MySQL/MariaDB JDBC drivers (com.mysql.cj.jdbc.Driver fallback), and used VARCHAR(255) UNIQUE on MySQL to satisfy strict key-length rules (RSK-023).
[+] Eliminated main-thread lag and NPEs in /gens trust and User lookups: added O(1) UUID<->name caching in UserManager/User, moved uncached OfflinePlayer(String) lookups off the main thread with syntax validation and per-player spam protection, fixed null-name handling in User#getMemberNames/isMember/removeMember, and added messages.invalid-target to config.yml (RSK-026).
[+] Fixed ViewInventory pickup handling: enforced NextGens.STOPPING and broken-pickup (sending messages.pickup-broken), read generator-break-options from main config.yml instead of view_gui.yml, guarded nullable user/world names, and cleared blocks via GeneratorManager#clearGeneratorBlock for Folia/lazy-chunk safety (RSK-028).
[+] Dispatched generator particles and corruption reminder sounds on their owning main/region/entity threads (GeneratorParticle with cached BlockData, GeneratorPlaceListener, GeneratorBreakListener, GeneratorFixHelper, GeneratorUpdateHelper, and NotifyTask with Folia EntityScheduler + reload support) (RSK-029).
[+] Switched UserRepository to explicit column selection and named ResultSet reads, added transactional chunked batch saves (250 rows/batch) serialized under a write lock, and synchronized User#bonus accessors (RSK-030).
[+] Removed unused Settings.AUTO_SAVE_ENABLED (auto-save.enabled) and stale imports from Settings.java (RSK-030).
[+] Added quintillion ("Qi", 10^18) suffix to FormatBalance and made its suffix map static final (RSK-030).
[+] Fixed UpgradeInventory to pass the viewing player (instead of null) to PlaceholderAPI and isolated PlaceholderAPI calls behind an isPluginEnabled check so servers without PAPI never fail (RSK-030).
[+] Validated ShopInventory costs to block negative/non-finite prices (logging a warning and failing safely) and skip Vault withdraw calls for free (cost == 0) shop items (RSK-030).
[+] Implemented /gens resetmax all (in-memory bonus reset + single serialized SQL UPDATE using messages.global-reset) and /gens give all <generator> [amount] (amount capped to 1..10,000, batched 50 players/tick with Folia EntityScheduler support using messages.give-all), and synced config.yml messages.help (including /gens startcorruption).

## 1.3.6 — Released

Previous release; its approved customer-facing release notes remain in the published update history.
