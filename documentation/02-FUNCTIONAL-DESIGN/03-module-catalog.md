---
id: FD-003
title: Module Catalog
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 02-feature-catalog.md
  - ../03-ARCHITECTURE/04-module-architecture.md
---

# Module Catalog

All 20 real modules discovered in `src/main/java/com/muhammaddaffa/nextgens/`:

| Module ID | Name | Packages | Files | Raw Lines | Responsibility | Status |
|---|---|---|---|---|---|---|
| `MOD-CORE-001` | Bootstrap & Lifecycle | `nextgens` | 1 | 467 | `onLoad`, `onEnable`, async data load, `finishStartup`, hooks, metrics, update check, `onDisable`. | `VERIFIED` |
| `MOD-GEN-001` | Generator System | `generators`, `.action`, `.listeners`, `.listeners.helpers`, `.managers`, `.runnables` | 21 | 2,424 | Generator models, placement/break/upgrade/prevention listeners, chunk-lazy manager, task runner, particles. | `VERIFIED` |
| `MOD-CORR-001` | Corruption & Repair | `generators.runnables.CorruptionTask`, `NotifyTask`, `CorruptedHologram`, `GeneratorFixHelper`, `FixInventory` | *(shared)* | — | Periodic corruption waves, holograms, reminders, single/bulk/admin repair. | `VERIFIED` |
| `MOD-EVT-001` | Global Events | `events`, `events.managers` | 2 | 497 | Loads `events.yml`, rotates/persists active global event, broadcasts & triggers Discord alerts. | `VERIFIED` |
| `MOD-CACHE-001` | World Boost Cache | `cache` | 2 | 96 | Caches `world-multipliers.*` settings per world (sell, speed, drop, whitelist). | `VERIFIED` |
| `MOD-REQ-001` | Requirements Engine | `requirements`, `requirements.impl` | 3 | 105 | Evaluates `PERMISSION` and `PLACEHOLDER` requirements on place/upgrade. | `VERIFIED` |
| `MOD-ECON-001` | Selling, Multipliers & Worth | `sell`, `sell.listeners`, `sell.multipliers`, `sell.multipliers.providers`, `worth` | 11 | 528 | Worth lookup, additive multiplier registry (5 providers), sell execution, hand-sell, visuals. | `VERIFIED` |
| `MOD-SWAND-001` | Sellwand System | `sellwand.listeners`, `.managers`, `.models` | 3 | 316 | Creates/validates/updates PDC sellwands and executes container sales with protection checks. | `VERIFIED` |
| `MOD-AUTO-001` | Autosell System | `autosell` | 2 | 74 | Permission helpers and 1-second timer for inventory autosell (gen autosell executes in `GeneratorTask`). | `VERIFIED` |
| `MOD-SHOP-001` | Generator Shop | `gui.ShopInventory`, `commands.ShopCommand` | *(shared)* | — | Paginated generator purchase GUI + custom console command items. | `VERIFIED` |
| `MOD-USER-001` | Users, Limits & Trust | `users`, `users.models` | 3 | 538 | In-memory user cache, DB CRUD repository, max-slot calculation, member trust set. | `VERIFIED` |
| `MOD-REF-001` | Pending Refund Queue | `refund`, `refund.listeners` | 2 | 282 | Persistent `data.yml` queue delivering overflow/offline generators with Folia entity scheduling. | `VERIFIED` |
| `MOD-HOLO-001` | Hologram Abstraction | `hologram`, `hologram.imp` | 5 | 408 | Pluggable `HologramProvider` registry with DecentHolograms, FancyHolograms, HolographicDisplays. | `VERIFIED` |
| `MOD-GUI-001` | Inventory Menu Layer | `gui`, `gui.helpers` | 7 | 1,266 | 6 `FastInv` menus (`Fix`, `PlayerSettings`, `Shop`, `UpgradeGens`, `Upgrade`, `View`) + `Pagination`. | `VERIFIED` |
| `MOD-CMD-001` | Command Layer | `commands`, `commands.subcommands` | 24 | 1,185 | 8 top-level `RoutedCommand`s and 16 `/nextgens` subcommands. | `VERIFIED` |
| `MOD-DB-001` | Database & Chunk Index | `database`, `database.listeners` | 3 | 411 | HikariCP SQLite/MySQL connection, table creation, coalesced batched writes, `ChunkCoord`, chunk load listener. | `VERIFIED` |
| `MOD-API-001` | Public Developer API | `api`, `api.events`, `api.events.generators`, `api.events.sell` | 12 | 550 | `GeneratorAPI` facade and 11 custom cancellable Bukkit event classes. | `VERIFIED` |
| `MOD-HOOK-001` | External Hooks & PAPI | `hooks.bento`, `hooks.papi`, `hooks.ssb2` | 3 | 313 | PlaceholderAPI expansion (`nextgens`), BentoBox and SuperiorSkyblock2 cleanup listeners. | `VERIFIED` |
| `MOD-DISC-001` | Discord Webhooks | `discord` | 2 | 572 | Async batched webhook queue (`DiscordExecute`) and custom HTTPS client (`DiscordWebHook`). | `VERIFIED` |
| `MOD-UTIL-001` | Utilities & Config Models | `utils` | 8 | 494 | `ConfigMessage`, `FormatBalance`, `GensRunnable`, `PlayableSound`, `SellData`, `Settings`, `Utils`, `VisualAction`. | `VERIFIED` |

*(Note: Individual file line counts sum to `10,624` raw lines across all `114` Java files.)*
