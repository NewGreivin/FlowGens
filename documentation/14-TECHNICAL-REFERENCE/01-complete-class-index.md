---
id: REF-001
title: Complete Class Index (All 114 Java Files)
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 02-package-index.md
  - 03-method-index.md
  - 11-source-code-reference.md
---

# Complete Class Index (114/114 Java Source Files)

**Total**: `114` Java files | `10,624` raw lines (`9,020` non-blank lines).

| # | Type | Kind | Lines | Path (`src/main/java/com/muhammaddaffa/nextgens/...`) | Role |
|---|---|---|---|---|---|
| 1 | `NextGens` | class | 467 | `NextGens.java` | Main `JavaPlugin` entry point & composition root |
| 2 | `GeneratorAPI` | class | 239 | `api/GeneratorAPI.java` | Public developer facade |
| 3 | `PlayerCashbackEvent` | class | 62 | `api/events/PlayerCashbackEvent.java` | Cancellable cashback event |
| 4 | `GeneratorEvent` | class | 45 | `api/events/generators/GeneratorEvent.java` | Base cancellable generator event |
| 5 | `GeneratorBreakEvent` | class | 19 | `api/events/generators/GeneratorBreakEvent.java` | Generator pickup/break event |
| 6 | `GeneratorCorruptedEvent` | class | 19 | `api/events/generators/GeneratorCorruptedEvent.java` | Generator corruption event |
| 7 | `GeneratorGenerateItemEvent` | class | 63 | `api/events/generators/GeneratorGenerateItemEvent.java` | Drop generation event |
| 8 | `GeneratorLoadEvent` | class | 11 | `api/events/generators/GeneratorLoadEvent.java` | Definition load event |
| 9 | `GeneratorPlaceEvent` | class | 19 | `api/events/generators/GeneratorPlaceEvent.java` | Generator placement event |
| 10 | `GeneratorUpgradeEvent` | class | 25 | `api/events/generators/GeneratorUpgradeEvent.java` | Generator upgrade event |
| 11 | `SellEvent` | class | 85 | `api/events/sell/SellEvent.java` | Base cancellable sell event |
| 12 | `SellCommandUseEvent` | class | 13 | `api/events/sell/SellCommandUseEvent.java` | Non-sellwand sell event |
| 13 | `SellwandUseEvent` | class | 14 | `api/events/sell/SellwandUseEvent.java` | Sellwand sell event |
| 14 | `Autosell` | class | 42 | `autosell/Autosell.java` | Autosell permission helpers |
| 15 | `AutosellManager` | record | 32 | `autosell/AutosellManager.java` | 1s inventory autosell task |
| 16 | `WorldBoostCache` | class | 53 | `cache/WorldBoostCache.java` | Per-world boost cache |
| 17 | `WorldBoostSettings` | class | 43 | `cache/WorldBoostSettings.java` | World boost model |
| 18 | `MainCommand` | class | 89 | `commands/MainCommand.java` | `/nextgens` router |
| 19 | `PickupCommand` | class | 105 | `commands/PickupCommand.java` | `/pickupgens` |
| 20 | `PlayerSettingsCommand` | class | 41 | `commands/PlayerSettingsCommand.java` | `/genssettings` |
| 21 | `RepairGensCommand` | class | 40 | `commands/RepairGensCommand.java` | `/repairgens` |
| 22 | `SellCommand` | class | 70 | `commands/SellCommand.java` | `/sell` override |
| 23 | `ShopCommand` | class | 60 | `commands/ShopCommand.java` | `/genshop` |
| 24 | `UpgradeGensCommand` | class | 38 | `commands/UpgradeGensCommand.java` | `/upgradegens` |
| 25 | `WorthCommand` | class | 57 | `commands/WorthCommand.java` | `/worth` |
| 26 | `AddMaxCommand` | class | 42 | `commands/subcommands/AddMaxCommand.java` | `/gens addmax` |
| 27 | `AddMultiplierCommand` | class | 41 | `commands/subcommands/AddMultiplierCommand.java` | `/gens addmultiplier` |
| 28 | `GiveCommand` | class | 54 | `commands/subcommands/GiveCommand.java` | `/gens give` |
| 29 | `ReloadCommand` | class | 47 | `commands/subcommands/ReloadCommand.java` | `/gens reload` |
| 30 | `RemoveGeneratorsCommand` | class | 24 | `commands/subcommands/RemoveGeneratorsCommand.java` | `/gens removegenerators` |
| 31 | `RemoveMaxCommand` | class | 42 | `commands/subcommands/RemoveMaxCommand.java` | `/gens removemax` |
| 32 | `RemoveMultiplierCommand` | class | 41 | `commands/subcommands/RemoveMultiplierCommand.java` | `/gens removemultiplier` |
| 33 | `RepairCommand` | class | 31 | `commands/subcommands/RepairCommand.java` | `/gens repair` |
| 34 | `ResetMaxCommand` | class | 37 | `commands/subcommands/ResetMaxCommand.java` | `/gens resetmax` |
| 35 | `SellwandCommand` | class | 38 | `commands/subcommands/SellwandCommand.java` | `/gens sellwand` |
| 36 | `SetMultiplierCommand` | class | 39 | `commands/subcommands/SetMultiplierCommand.java` | `/gens setmultiplier` |
| 37 | `StartCorruptionCommand` | class | 17 | `commands/subcommands/StartCorruptionCommand.java` | `/gens startcorruption` |
| 38 | `StartEventCommand` | class | 49 | `commands/subcommands/StartEventCommand.java` | `/gens startevent` |
| 39 | `StopEventCommand` | class | 20 | `commands/subcommands/StopEventCommand.java` | `/gens stopevent` |
| 40 | `TrustCommand` | class | 135 | `commands/subcommands/TrustCommand.java` | `/gens trust` |
| 41 | `ViewCommand` | class | 43 | `commands/subcommands/ViewCommand.java` | `/gens view` |
| 42 | `ChunkCoord` | record | 44 | `database/ChunkCoord.java` | Chunk coordinate parser/key |
| 43 | `DatabaseManager` | class | 335 | `database/DatabaseManager.java` | HikariCP + coalesced SQL batch writer |
| 44 | `GeneratorLoadChunkListener` | record | 32 | `database/listeners/GeneratorLoadChunkListener.java` | Chunk load/move lazy loader |
| 45 | `DiscordExecute` | class | 157 | `discord/DiscordExecute.java` | Async batched webhook queue |
| 46 | `DiscordWebHook` | class | 415 | `discord/DiscordWebHook.java` | HTTPS JSON webhook client |
| 47 | `Event` | class | 187 | `events/Event.java` | Global event model + `Type` enum |
| 48 | `EventManager` | class | 310 | `events/managers/EventManager.java` | Event scheduler & persistence |
| 49 | `ActiveGenerator` | class | 81 | `generators/ActiveGenerator.java` | Live placed generator instance |
| 50 | `CorruptedHologram` | class | 49 | `generators/CorruptedHologram.java` | Broken generator hologram wrapper |
| 51 | `Drop` | record | 97 | `generators/Drop.java` | Generator drop definition & spawner |
| 52 | `Generator` | record | 89 | `generators/Generator.java` | Generator template definition |
| 53 | `InteractAction` | enum | 50 | `generators/action/InteractAction.java` | Click interaction enum |
| 54 | `GeneratorBreakListener` | record | 188 | `generators/listeners/GeneratorBreakListener.java` | Break/pickup listener |
| 55 | `GeneratorDupeFixListener` | class | 30 | `generators/listeners/GeneratorDupeFixListener.java` | 1.5s break cooldown |
| 56 | `GeneratorPlaceListener` | record | 164 | `generators/listeners/GeneratorPlaceListener.java` | Placement validation & registration |
| 57 | `GeneratorPreventionListener` | record | 235 | `generators/listeners/GeneratorPreventionListener.java` | World/item protection handlers |
| 58 | `GeneratorSlimefunPreventionListener` | record | 27 | `generators/listeners/GeneratorSlimefunPreventionListener.java` | Slimefun explosive tool guard *(typo disables!)* |
| 59 | `GeneratorUpgradeListener` | record | 106 | `generators/listeners/GeneratorUpgradeListener.java` | Upgrade/repair interaction listener |
| 60 | `GeneratorWorldDropMultiplier` | class | 28 | `generators/listeners/GeneratorWorldDropMultiplier.java` | World drop boost handler |
| 61 | `PlayerJoinListener` | record | 38 | `generators/listeners/PlayerJoinListener.java` | First-join starter grant |
| 62 | `GeneratorActionHelper` | class | 85 | `generators/listeners/helpers/GeneratorActionHelper.java` | Reservations & guarded withdrawals |
| 63 | `GeneratorFixHelper` | class | 102 | `generators/listeners/helpers/GeneratorFixHelper.java` | Single & bulk repair helpers |
| 64 | `GeneratorParticle` | class | 14 | `generators/listeners/helpers/GeneratorParticle.java` | Particle effect helper |
| 65 | `GeneratorUpdateHelper` | class | 97 | `generators/listeners/helpers/GeneratorUpdateHelper.java` | Generator upgrade transaction helper |
| 66 | `GeneratorManager` | class | 622 | `generators/managers/GeneratorManager.java` | Core generator registry & loader |
| 67 | `CorruptionTask` | class | 132 | `generators/runnables/CorruptionTask.java` | Periodic corruption wave task |
| 68 | `GeneratorTask` | class | 260 | `generators/runnables/GeneratorTask.java` | 5-tick drop generation task |
| 69 | `NotifyTask` | class | 78 | `generators/runnables/NotifyTask.java` | Broken generator reminder task |
| 70 | `FixInventory` | class | 142 | `gui/FixInventory.java` | Corruption repair GUI |
| 71 | `PlayerSettingsInventory` | class | 104 | `gui/PlayerSettingsInventory.java` | Player settings GUI |
| 72 | `ShopInventory` | class | 172 | `gui/ShopInventory.java` | Paginated shop GUI |
| 73 | `UpgradeGensInventory` | class | 326 | `gui/UpgradeGensInventory.java` | Bulk upgrade GUI + `UpgradeTask` |
| 74 | `UpgradeInventory` | class | 176 | `gui/UpgradeInventory.java` | Single upgrade confirmation GUI |
| 75 | `ViewInventory` | class | 144 | `gui/ViewInventory.java` | Placed generator list GUI |
| 76 | `Pagination` | class | 48 | `gui/helpers/Pagination.java` | Generic list pagination helper |
| 77 | `HologramManager` | class | 182 | `hologram/HologramManager.java` | Provider registry & selector |
| 78 | `HologramProvider` | interface | 32 | `hologram/HologramProvider.java` | Hologram strategy interface |
| 79 | `DecentHologramsProvider` | class | 36 | `hologram/imp/DecentHologramsProvider.java` | DecentHolograms adapter |
| 80 | `FancyHologramProvider` | class | 109 | `hologram/imp/FancyHologramProvider.java` | FancyHolograms adapter |
| 81 | `HolographicDisplaysProvider` | class | 49 | `hologram/imp/HolographicDisplaysProvider.java` | HolographicDisplays adapter |
| 82 | `BentoListener` | record | 58 | `hooks/bento/BentoListener.java` | BentoBox cleanup hook |
| 83 | `GensExpansion` | class | 183 | `hooks/papi/GensExpansion.java` | PlaceholderAPI expansion (`nextgens`) |
| 84 | `SSB2Listener` | record | 72 | `hooks/ssb2/SSB2Listener.java` | SuperiorSkyblock2 hook |
| 85 | `RefundManager` | class | 261 | `refund/RefundManager.java` | Pending delivery queue & Folia scheduler |
| 86 | `RefundListener` | class | 21 | `refund/listeners/RefundListener.java` | Join refund trigger |
| 87 | `GensRequirement` | abstract class | 13 | `requirements/GensRequirement.java` | Base requirement strategy |
| 88 | `PermissionRequirement` | class | 35 | `requirements/impl/PermissionRequirement.java` | Permission requirement |
| 89 | `PlaceholderRequirement` | class | 57 | `requirements/impl/PlaceholderRequirement.java` | PlaceholderAPI requirement |
| 90 | `SellDataCalculator` | class | 43 | `sell/SellDataCalculator.java` | Additive multiplier & payout math |
| 91 | `SellManager` | class | 195 | `sell/SellManager.java` | Selling executor & inventory lock |
| 92 | `HandSellListener` | record | 57 | `sell/listeners/HandSellListener.java` | Drop right-click full-inv sell |
| 93 | `SellMultiplierProvider` | interface | 16 | `sell/multipliers/SellMultiplierProvider.java` | Multiplier strategy interface |
| 94 | `SellMultiplierRegistry` | class | 29 | `sell/multipliers/SellMultiplierRegistry.java` | Multiplier provider registry |
| 95 | `EventSellMultiplierProvider` | class | 22 | `sell/multipliers/providers/EventSellMultiplierProvider.java` | Event sell bonus |
| 96 | `PermissionSellMultiplierProvider` | class | 39 | `sell/multipliers/providers/PermissionSellMultiplierProvider.java` | Permission sell bonus |
| 97 | `SellwandSellMultiplierProvider` | class | 15 | `sell/multipliers/providers/SellwandSellMultiplierProvider.java` | Sellwand bonus |
| 98 | `UserSellMultiplierProvider` | class | 15 | `sell/multipliers/providers/UserSellMultiplierProvider.java` | User persistent bonus |
| 99 | `WorldSellMultiplierProvider` | class | 20 | `sell/multipliers/providers/WorldSellMultiplierProvider.java` | World boost bonus |
| 100 | `SellwandListener` | class | 154 | `sellwand/listeners/SellwandListener.java` | Container sellwand listener + protection hooks |
| 101 | `SellwandManager` | class | 139 | `sellwand/managers/SellwandManager.java` | Sellwand PDC factory/executor/updater |
| 102 | `SellwandData` | class | 23 | `sellwand/models/SellwandData.java` | Sellwand call context DTO |
| 103 | `UserManager` | class | 107 | `users/UserManager.java` | User cache & max-slot calculator |
| 104 | `UserRepository` | class | 136 | `users/UserRepository.java` | `nextgens_user` SQL repository |
| 105 | `User` | class | 295 | `users/models/User.java` | Player data model |
| 106 | `ConfigMessage` | class | 42 | `utils/ConfigMessage.java` | String/list message wrapper |
| 107 | `FormatBalance` | class | 39 | `utils/FormatBalance.java` | K/M/B/T/Q formatter |
| 108 | `GensRunnable` | abstract class | 52 | `utils/GensRunnable.java` | MDLib timer wrapper |
| 109 | `PlayableSound` | record | 46 | `utils/PlayableSound.java` | XSound/custom sound wrapper |
| 110 | `SellData` | class | 48 | `utils/SellData.java` | Sell transaction DTO |
| 111 | `Settings` | class | 110 | `utils/Settings.java` | Cached static config fields |
| 112 | `Utils` | class | 136 | `utils/Utils.java` | Cashback, `isSimilar`, PAPI, formatting |
| 113 | `VisualAction` | class | 44 | `utils/VisualAction.java` | Title/msg/action-bar/sound dispatcher |
| 114 | `WorthManager` | class | 79 | `worth/WorthManager.java` | Material & custom worth tables |
