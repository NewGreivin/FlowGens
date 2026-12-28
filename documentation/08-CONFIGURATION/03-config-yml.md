---
id: CFG-003
title: config.yml Complete Key Reference
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/config.yml
  - src/main/java/com/muhammaddaffa/nextgens/utils/Settings.java
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 07-messages-configuration.md
  - 08-configuration-validation.md
---

# `config.yml` Complete Key Reference (Non-Message Keys)

| Key | Type | Default | Required | Description | Consumer | Invalid Value Behavior |
|---|---|---|---|---|---|---|
| `auto-config-update` | Boolean | `true` | No | Auto-merge new keys into `config.yml` & `events.yml` | `NextGens#update()` | Defaults `true` |
| `mysql.enabled` | Boolean | `false` | Yes | Use MySQL instead of SQLite | `DatabaseManager#connect()` | `false` (SQLite) |
| `mysql.host` | String | `localhost` | If MySQL | DB host | `DatabaseManager#connect()` | Connection failure |
| `mysql.port` | Integer | `3306` | If MySQL | DB port | `DatabaseManager#connect()` | Connection failure |
| `mysql.database` | String | `db_nextgens` | If MySQL | DB schema name | `DatabaseManager#connect()` | Connection failure |
| `mysql.user` | String | `root` | If MySQL | DB username | `DatabaseManager#connect()` | Connection failure |
| `mysql.password` | String | `''` | If MySQL | DB password | `DatabaseManager#connect()` | Connection failure |
| `mysql.useSSL` | Boolean | `false` | If MySQL | JDBC `useSSL` flag | `DatabaseManager#connect()` | `false` |
| `database.immediate-saving` | Boolean | `false` | No | **UNUSED / DEAD KEY** | *(none)* | Ignored |
| `corruption.enabled` | Boolean | `true` | Yes | Enable corruption waves & blocking | `Settings`, `CorruptionTask`, `GeneratorTask` | `false` |
| `corruption.interval` | Integer | `180` | Yes | Minutes between waves | `CorruptionTask#getCorruptionTime()` | `0` triggers continuously |
| `corruption.online-only` | Boolean | `true` | Yes | Corrupt only online players' gens | `CorruptionTask#corruptGenerators()` | `false` |
| `corruption.percentage` | Integer | `10` | Yes | % of uncorrupted gens sampled | `CorruptionTask` | Clamped `[0, 100]` |
| `corruption.gui-fix` | Boolean | `true` | Yes | Open `FixInventory` vs direct repair | `GeneratorUpgradeListener` | `false` |
| `corruption.broadcast` | List<String> | *(6 lines)* | No | Wave broadcast (`{amount}`) | `Settings`, `CorruptionTask` | Empty disables |
| `corruption.notify.interval` | Integer | `5` | Yes | Reminder interval (minutes) | `NotifyTask#start()` | `0` schedules period `0` |
| `corruption.notify.messages` | List<String> | *(5 lines)* | No | Owner reminder (`{amount}`) | `Settings`, `NotifyTask` | Empty disables |
| `corruption.hologram.enabled` | Boolean | `true` | No | Spawn broken holograms | `GeneratorTask` | `false` |
| `corruption.hologram.height` | Double | `1.85` | No | Y offset above block | `CorruptedHologram` | `0.0` |
| `corruption.hologram.lines` | List<String> | `['&c&lBROKEN', '&7(Shift + Right Click)']` | No | Hologram lines | `CorruptedHologram` | Empty |
| `corruption.blacklisted-generators` | List<String> | `['disabled_generator','unbreakable_generator']` | No | IDs exempt from corruption | `CorruptionTask` | Empty |
| `holograms.type` | String | `DecentHolograms` | No | `DecentHolograms`, `FancyHologram(s)`, `HolographicDisplays` | `HologramManager#load()` | Falls back in order |
| `holograms.fancyholograms.billboard` | String | `CENTER` | No | `CENTER`, `VERTICAL`, `HORIZONTAL`, `FIXED` | `FancyHologramProvider` | Warns, defaults `CENTER` |
| `holograms.fancyholograms.scale` | Double | `1.0` | No | Uniform scale (`> 0`) | `FancyHologramProvider` | `<= 0` → `1.0` |
| `holograms.fancyholograms.text-alignment` | String | `CENTER` | No | `LEFT`, `CENTER`, `RIGHT` | `FancyHologramProvider` | Warns, defaults `CENTER` |
| `holograms.fancyholograms.text-shadow` | Boolean | `false` | No | Drop shadow | `FancyHologramProvider` | `false` |
| `holograms.fancyholograms.see-through` | Boolean | `false` | No | Visible through blocks | `FancyHologramProvider` | `false` |
| `holograms.fancyholograms.background` | String | `transparent` | No | `transparent`, `default`, `#RRGGBB` | `FancyHologramProvider` | Warns, keeps default |
| `commands.<key>.enabled` | Boolean | `true` | Yes* | Command toggle (*missing on `repair_gens`!*) | `*Command#registerCommand()` | `false` |
| `commands.<key>.command` | String | *(varies)* | Yes | Primary command label (restart req.) | `*Command#registerCommand()` | — |
| `commands.<key>.aliases` | List<String> | *(varies)* | No | Aliases (restart req.) | `*Command#registerCommand()` | Empty |
| `default-max-generator.enabled` | Boolean | `true` | Yes | Enable default slot base | `UserManager#getMaxSlot()` | `false` |
| `default-max-generator.amount` | Integer | `10` | Yes | Default base slots | `UserManager#getMaxSlot()` | `0` |
| `sell-command` | Boolean | `true` | Yes | Enable & override `/sell` | `SellCommand#registerCommand()` | `false` |
| `hand-sell.enabled` | Boolean | `true` | No | Enable drop right-click sell | `HandSellListener` | `false` |
| `hand-sell.interaction` | String | `RIGHT` | No | `LEFT`, `SHIFT_LEFT`, `RIGHT`, `SHIFT_RIGHT` | `HandSellListener` | Defaults `RIGHT` |
| `place-permission` | Boolean | `false` | No | Require `nextgens.generator.<id>` | `GeneratorPlaceListener` | `false` |
| `online-only` | Boolean | `true` | No | Tick only when owner online | `GeneratorTask` | `false` |
| `anti-explosion` | Boolean | `true` | No | Block explosions from destroying gens | `GeneratorPreventionListener` | `false` |
| `disable-drop-place` | Boolean | `true` | No | Ban placing drop items | `GeneratorPreventionListener` | `false` |
| `interaction.gens-pickup` | String | `LEFT` | Yes | Pickup interaction | `GeneratorBreakListener` | Defaults `LEFT` |
| `interaction.gens-upgrade` | String | `SHIFT_RIGHT` | Yes | Upgrade interaction | `GeneratorUpgradeListener` | Defaults `SHIFT_RIGHT` |
| `interaction.gens-fix` | String | `SHIFT_RIGHT` | Yes | Repair interaction | `GeneratorUpgradeListener` | Defaults `SHIFT_RIGHT` |
| `island-pickup` | Boolean | `true` | No | Refund gens on island leave/disband | `SSB2Listener`, `BentoListener` | `false` (deletes!) |
| `upgrade-gui` | Boolean | `true` | No | Open `UpgradeInventory` vs direct | `GeneratorUpgradeListener` | `false` |
| `close-on-purchase` | Boolean | `false` | No | Close shop after buy | `ShopInventory` | `false` |
| `close-on-no-money` | Boolean | `false` | No | Close shop if unaffordable | `ShopInventory` | `false` |
| `drop-on-break` | Boolean | `false` | No | Drop item on ground instead of queue | `GeneratorBreakListener` | `false` |
| `broken-pickup` | Boolean | `true` | No | Allow `/pickupgens` on broken gens | `PickupCommand` | `false` |
| `animation-break` | Boolean | `false` | No | Require block break vs tap | `GeneratorBreakListener` | `false` |
| `repair-owner-only` | Boolean | `true` | No | Restrict repair to owner/members | `GeneratorActionHelper#canRepair()` | `false` |
| `force-update-blocks` | Boolean | `true` | No | Restore block type on drop cycle | `GeneratorTask` | `false` |
| `advancedchests-member-sell` | Boolean | `false` | No | Allow members to sell AdvancedChests | `SellwandListener` | `false` |
| `disable-crafting.enabled` | Boolean | `true` | No | Ban crafting with gen/drop items | `GeneratorPreventionListener` | `false` |
| `disable-crafting.type` | String | `ALL` | No | `ALL`, `GENERATOR`, `DROP` | `GeneratorPreventionListener` | No match |
| `disable-crafting.message` | String | *(red warning)* | No | Message sent on blocked craft | `GeneratorPreventionListener` | Null/empty |
| `generator-place-distance.enabled` | Boolean | `false` | No | Enable spacing check (O(N)) | `GeneratorPlaceListener` | `false` |
| `generator-place-distance.distance` | Integer | `3` | No | Min block distance | `GeneratorPlaceListener` | `0` |
| `blacklisted-worlds` | List<String> | `['disablegen','notagenworld']` | No | Disallow placement & production | `GeneratorPlaceListener`, `GeneratorTask` | Empty |
| `player-generator-limit.enabled` | Boolean | `false` | No | Hard max slot cap | `UserManager#getMaxSlot()` | `false` |
| `player-generator-limit.limit` | Integer | `50` | No | Hard cap value | `UserManager#getMaxSlot()` | `0` |
| `player-multiplier-limit.enabled` | Boolean | `false` | No | Cap total sell multiplier | `SellDataCalculator` | `false` |
| `player-multiplier-limit.limit` | Double | `5.0` | No | Cap value (unvalidated for `< 0`) | `SellDataCalculator` | `0.0` |
| `autosell.inventory-interval` | Integer | `20` | No | Seconds between inv autosell (clamped `>= 1`) | `AutosellManager` | `1` |
| `sellwand.hooks.wildtools` | Boolean | `true` | No | Register WildTools price hook | `NextGens#hooks()` | `false` |
| `sellwand.force-same-chunk` | Boolean | `false` | No | Require player in container's chunk | `SellwandListener` | `false` |
| `sellwand.unlimited-placeholder` | String | `Unlimited` | No | Text when `uses == -1` | `SellwandManager` | Null |
| `sellwand.item.*` | Section | `STICK` + lore | Yes | Sellwand item template | `SellwandManager` | NPE if missing |
| `first-join-generator.enabled` | Boolean | `true` | No | Starter grant on first join | `PlayerJoinListener` | `false` |
| `first-join-generator.generator` | String | `wheat_generator` | No | Starter generator ID | `PlayerJoinListener` | Skips if invalid |
| `first-join-generator.amount` | Integer | `3` | No | Starter quantity | `PlayerJoinListener` | `1` |
| `first-join-generator.commands` | List<String> | `['eco give {player} 500']` | No | Starter console commands | `PlayerJoinListener` | Empty |
| `sell-options.hook_shopguiplus` | Boolean | `true` | No | Query ShopGUIPlus prices | `GeneratorAPI#getShopGuiPlusWorth()` | `false` |
| `sell-options.*`, `generator-place-options.*`, `generator-break-options.*`, `generator-upgrade-options.*`, `corrupt-fix-options.*` | Sections | *(enabled + visuals)* | No | `titles`, `messages`, `action-bar`, `sound`, `particles` | `VisualAction`, listeners | Disabled if absent |
| `world-multipliers.<world>.*` | Section | `example_world` | No | `sell-multiplier`, `speed-multiplier`, `drop-multiplier`, `whitelist-generator` | `WorldBoostCache` | `0` / empty |
