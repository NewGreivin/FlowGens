---
id: REQ-FR-001
title: Functional Requirements
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/managers/GeneratorManager.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellManager.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
related_documents:
  - 02-non-functional-requirements.md
  - 03-business-rules.md
  - 08-requirements-traceability.md
---

# Functional Requirements (Reverse-Engineered)

> [!NOTE]
> All requirements below are **reconstructed from existing implemented behavior** (`VERIFIED`) unless marked `PARTIALLY VERIFIED` or `NOT IMPLEMENTED`.

## Generator Core (`FR-001` – `FR-012`)

| ID | Requirement | Primary Evidence | Status |
|---|---|---|---|
| `FR-001` | Load generator definitions from `generators.yml` and all files under `plugins/NextGens/generators/`, auto-seeding `elemental_generators.yml` and `orion_generators.yml` on first run. | `GeneratorManager#loadGenerators()` | `VERIFIED` |
| `FR-002` | Allow players to place generator items tagged with PDC `nextgens_generator_id`, enforcing slot limit, optional per-gen permission, blacklisted worlds, optional spacing distance, and `place-requirements`. | `GeneratorPlaceListener#generatorPlace()` | `VERIFIED` |
| `FR-003` | Prevent placement of generator drop items when `disable-drop-place: true`. | `GeneratorPreventionListener` (`BlockPlaceEvent`) | `VERIFIED` |
| `FR-004` | Allow owners, trusted members, or players with `nextgens.break.others` to pick up uncorrupted generators via configured interaction (`animation-break: false`) or block break (`animation-break: true`), applying a 1,500 ms break cooldown. | `GeneratorBreakListener`, `GeneratorDupeFixListener` | `VERIFIED` |
| `FR-005` | Protect placed generators from explosions (if `anti-explosion: true`), pistons, falling blocks, water flow, leaf decay, block fade, sponge absorption, crafting, and grindstones. | `GeneratorPreventionListener` | `VERIFIED` |
| `FR-006` | Generate weighted random drops on a per-generator interval when chunk is loaded, world is not blacklisted, owner is online (if `online-only`), and generator is uncorrupted. | `GeneratorTask#run()` | `VERIFIED` |
| `FR-007` | Support item drops tagged with `nextgens_drop_value` PDC, custom `item-model`, skull `head;<base64>` textures, and console command drops with coordinate/world/player placeholders. | `Drop#fromConfig()`, `Drop#spawn()` | `VERIFIED` |
| `FR-008` | Allow owners/trusted members to upgrade uncorrupted generators to `next-generator` via direct action or Upgrade GUI, enforcing `upgrade-requirements`, Vault cost, and firing `GeneratorUpgradeEvent`. | `GeneratorUpgradeListener`, `GeneratorUpdateHelper`, `UpgradeInventory` | `VERIFIED` |
| `FR-009` | Provide a bulk Upgrade Generators GUI (`/upgradegens`) grouping active generators by ID with single (left-click) and animated batch (right-click) upgrades. | `UpgradeGensCommand`, `UpgradeGensInventory` | `VERIFIED` |
| `FR-010` | Provide `/pickupgens [player]` to pick up all (optionally excluding corrupted) generators for a player via `RefundManager`. | `PickupCommand` | `VERIFIED` |
| `FR-011` | Provide `/gens view [player]` GUI displaying placed generators with coordinates and click-to-pickup actions. | `ViewCommand`, `ViewInventory` | `PARTIALLY VERIFIED` (self-view bug when arg omitted) |
| `FR-012` | Give configured starter generator(s) and execute welcome console commands once on a player's first join. | `PlayerJoinListener#onJoin()` | `VERIFIED` |

## Corruption & Repair (`FR-013` – `FR-017`)

| ID | Requirement | Primary Evidence | Status |
|---|---|---|---|
| `FR-013` | Periodically sample uncorrupted generators (`corruption.percentage`) and corrupt them by `corruptChance`, skipping blacklisted IDs and optionally offline owners. | `CorruptionTask` | `PARTIALLY VERIFIED` (ignores `corrupted.enabled`; broadcast race) |
| `FR-014` | Spawn and destroy holograms above corrupted generators using configured or fallback hologram provider (`DecentHolograms`, `FancyHologram`, `HolographicDisplays`). | `CorruptedHologram`, `HologramManager` | `VERIFIED` |
| `FR-015` | Periodically notify online owners with counts of their corrupted generators. | `NotifyTask` | `VERIFIED` |
| `FR-016` | Allow repairing single corrupted generators via GUI (`FixInventory`) or direct interaction, charging `fixCost` and respecting `repair-owner-only`. | `GeneratorUpgradeListener`, `GeneratorFixHelper#fixGenerator()` | `VERIFIED` |
| `FR-017` | Allow owners to bulk-repair all corrupted generators via `/repairgens` and admins to force-repair a player's generators via `/gens repair <player>` or trigger a wave via `/gens startcorruption`. | `RepairGensCommand`, `RepairCommand`, `StartCorruptionCommand` | `PARTIALLY VERIFIED` (`/repairgens` disabled by default; `RepairCommand` omits save & `"all"`) |

## Global Events & World Boosts (`FR-018` – `FR-021`)

| ID | Requirement | Primary Evidence | Status |
|---|---|---|---|
| `FR-018` | Load and rotate global events (`SELL_MULTIPLIER`, `GENERATOR_UPGRADE`, `GENERATOR_SPEED`, `DROP_MULTIPLIER`, `MIXED_UP`, `CUSTOM`) sequentially or randomly with persisted active event state in `data.yml`. | `Event`, `EventManager` | `PARTIALLY VERIFIED` (inverted random chance & recursion bugs) |
| `FR-019` | Allow admins to force-start (`/gens startevent <id|random>`) and force-stop (`/gens stopevent`) global events. | `StartEventCommand`, `StopEventCommand` | `VERIFIED` |
| `FR-020` | Send queued Discord webhook notifications (embed or plain text) when global events start and end. | `EventManager`, `DiscordExecute`, `DiscordWebHook` | `VERIFIED` |
| `FR-021` | Apply per-world `sell-multiplier`, `speed-multiplier`, and `drop-multiplier` with optional generator whitelist. | `WorldBoostCache`, `WorldSellMultiplierProvider`, `GeneratorTask`, `GeneratorWorldDropMultiplier` | `VERIFIED` |

## Economy, Shop, Sellwands, Autosell & Cashback (`FR-022` – `FR-030`)

| ID | Requirement | Primary Evidence | Status |
|---|---|---|---|
| `FR-022` | Override `/sell [player]` to sell all sellable inventory items using Vault, updating user stats and sending visual actions. | `SellCommand`, `SellManager` | `VERIFIED` |
| `FR-023` | Compute item worth in priority order: reject generator items → ShopGUIPlus (if enabled & no `drop_value` PDC) → `drop_value` PDC → `worth.yml` custom item → `worth.yml` material. | `GeneratorAPI#getWorth()`, `WorthManager` | `VERIFIED` |
| `FR-024` | Provide `/worth` to display the sell worth of the held main-hand item. | `WorthCommand` | `VERIFIED` |
| `FR-025` | Stack additive sell multipliers from 5 providers (event, permission, sellwand, user, world) and optionally cap via `player-multiplier-limit`. | `SellMultiplierRegistry`, `SellDataCalculator` | `PARTIALLY VERIFIED` (discontinuity cliff at `1.0`) |
| `FR-026` | Allow players to trigger full-inventory sell by interacting while holding a generator drop item (`hand-sell`). | `HandSellListener` | `VERIFIED` |
| `FR-027` | Create, give, and execute persistent PDC sellwands on vanilla containers and AdvancedChests with protection checks (`Bolt`, `LWC`, `SuperiorSkyblock2`, `BentoBox`) and optional same-chunk enforcement. | `SellwandCommand`, `SellwandManager`, `SellwandListener` | `VERIFIED` |
| `FR-028` | Support permission-gated inventory autosell and generator-drop autosell toggled via `/genssettings`. | `Autosell`, `AutosellManager`, `GeneratorTask`, `PlayerSettingsInventory` | `PARTIALLY VERIFIED` (ignores per-player interval; toggles not saved) |
| `FR-029` | Provide paginated Generator Shop GUI (`/genshop [player]`) with Vault purchases, pending delivery overflow handling, and optional custom command items. | `ShopCommand`, `ShopInventory` | `VERIFIED` |
| `FR-030` | Award permission-based cashback percentage (`nextgens.cashback.<int>`) on upgrades and repairs, firing `PlayerCashbackEvent`. | `Utils#performCashback()` | `PARTIALLY VERIFIED` (no `<= 100` cap) |

## Users, Trust, Refunds, Admin & Integrations (`FR-031` – `FR-039`)

| ID | Requirement | Primary Evidence | Status |
|---|---|---|---|
| `FR-031` | Persist per-UUID bonus slots, multiplier, sell statistics, toggles, and trusted members in `nextgens_user`. | `User`, `UserManager`, `UserRepository` | `VERIFIED` |
| `FR-032` | Allow players to manage trusted members via `/gens trust add/remove/list`. | `TrustCommand` | `VERIFIED` |
| `FR-033` | Queue undeliverable generator items under `items.<uuid>` in `data.yml`, retry online players every second, and remind once per minute. | `RefundManager`, `RefundListener` | `VERIFIED` |
| `FR-034` | Provide admin commands for giving generators, modifying bonus max/multipliers, removing all generators of a player, and reloading configs. | `GiveCommand`, `AddMaxCommand`, `RemoveMaxCommand`, `ResetMaxCommand`, `AddMultiplierCommand`, `RemoveMultiplierCommand`, `SetMultiplierCommand`, `RemoveGeneratorsCommand`, `ReloadCommand` | `VERIFIED` |
| `FR-035` | Refund/remove player generators on SuperiorSkyblock2 and BentoBox disband/kick/leave/ban events according to `island-pickup`. | `SSB2Listener`, `BentoListener` | `VERIFIED` *(island-scoped across loaded/unloaded chunks with lazy cleanup in `1.3.7`; `TeamJoinEvent` wipe removed)* |
| `FR-036` | Expose 23 PlaceholderAPI placeholders under `%nextgens_*%`. | `GensExpansion` | `VERIFIED` *(null-player NPE and `statistics_earnings_string` fixed in `1.3.7`)* |
| `FR-037` | Expose `GeneratorAPI` and 11 custom Bukkit events for third-party plugins. | `GeneratorAPI`, `api.events.*` | `VERIFIED` |
| `FR-038` | Integrate WildTools and DeluxeSellwands price providers using `GeneratorAPI#getWorth()`. | `NextGens#hooks()` | `VERIFIED` |
| `FR-039` | Provide quests, missions, leaderboards, or virtual storage collectors. | — | `NOT IMPLEMENTED` |
