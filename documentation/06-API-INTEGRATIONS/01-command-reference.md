---
id: API-CMD-001
title: Complete Command Reference
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/commands/MainCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/PickupCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/PlayerSettingsCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/RepairGensCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/SellCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/ShopCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/UpgradeGensCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/WorthCommand.java
related_documents:
  - 02-permissions-reference.md
  - ../02-FUNCTIONAL-DESIGN/20-admin-management.md
---

# Complete Command Reference

Cross-referenced with vendor documentation [Commands & Permissions](https://docs.blocksmith.studio/nextgens/commands-and-permissions) (`EXTERNAL`). All command names and aliases are configurable in `config.yml` `commands.*` (restart required).

## Top-Level Commands (8)

| Command | Aliases (Default) | Enabled Gate | Permission | Sender | Syntax | Implementation |
|---|---|---|---|---|---|---|
| `/nextgens` | `nextgen`, `ngens`, `ngen`, `gens`, `gen`, `generator`, `generators` | Always | *(none; `help` switches on `nextgens.admin`)* | Any | `/nextgens [help]` | `MainCommand` |
| `/pickupgens` | `pickupgen`, `pickgens`, `pickgen` | `commands.pickup.enabled` (`true`) | `nextgens.pickup` (+ `.others`) | Player (or Console w/ target) | `/pickupgens [player]` | `PickupCommand` |
| `/genssettings` | `setting`, `settings`, `gensetting`, `gensettings`, `options`, `option` | `commands.player_settings.enabled` (`true`) | `nextgens.settings` | Player only | `/genssettings` | `PlayerSettingsCommand` |
| `/repairgens` | `repairgen`, `genrepair`, `gensrepair` | `commands.repair_gens.enabled` (`true`; default fallback `true`) | `nextgens.repairgens` | Player only | `/repairgens` | `RepairGensCommand` |
| `/sell` | `[]` | Top-level `sell-command` (`true`) | `nextgens.sell` (+ `.others`) | Player (or Console w/ target) | `/sell [player]` | `SellCommand` *(overrides existing `/sell` next tick)* |
| `/genshop` | `gensshop` | `commands.shop.enabled` (`true`) | `nextgens.shop` (+ `.others`) | Player (or Console w/ target) | `/genshop [player]` | `ShopCommand` |
| `/upgradegens` | `[]` | `commands.upgrade_gens.enabled` (`true`) | `nextgens.upgradegens` | Player only | `/upgradegens` | `UpgradeGensCommand` |
| `/worth` | `genworth`, `gensworth`, `itemworth`, `itemsworth` | `commands.worth.enabled` (`true`) | `nextgens.worth` | Player only | `/worth` | `WorthCommand` |

## `/nextgens` Subcommands (16)

| Subcommand | Aliases | Syntax | Permission | Sender | Tab Complete | Class | Notes / Bugs |
|---|---|---|---|---|---|---|---|
| `give` | — | `give <player\|all> <id> [amount]` | `nextgens.admin` | Any | `"all"` + online players, generator IDs | `GiveCommand` | Capped to `1..10,000`; `all` batches `50` players/tick (+ Folia `EntityScheduler`) using `messages.give-all` *(updated in `1.3.7`)*. |
| `addmax` | — | `addmax <player> <amount>` | `nextgens.admin` | Any | Online players | `AddMaxCommand` | Accepts negative int (unclamped!). |
| `removemax` | — | `removemax <player> <amount>` | `nextgens.admin` | Any | Online players | `RemoveMaxCommand` | Negative int adds bonus. |
| `resetmax` | — | `resetmax <player\|all>` | `nextgens.admin` | Any | `"all"` + online players | `ResetMaxCommand` | `all` resets in memory + single serialized SQL `UPDATE` using `messages.global-reset` *(fixed in `1.3.7`)*. |
| `addmultiplier` | `addmulti` | `addmultiplier <player> <amount>` | `nextgens.admin` | Any | Online players | `AddMultiplierCommand` | No NaN/Inf/neg/limit check. |
| `removemultiplier` | `removemulti` | `removemultiplier <player> <amount>` | `nextgens.admin` | Any | Online players | `RemoveMultiplierCommand` | Reads `messages.multiplier-decrease` (fixed in `1.3.7`). |
| `setmultiplier` | `setmulti` | `setmultiplier <player> <amount>` | `nextgens.admin` | Any | Online players | `SetMultiplierCommand` | No NaN/Inf/neg/limit check. |
| `repair` | — | `repair <player\|all>` | `nextgens.admin` | Any | `"all"` + online players | `RepairCommand` | Synchronized + persisted repair across loaded/unloaded chunks *(fixed in `1.3.7`)*. |
| `removegenerators` | — | `removegenerators <player>` | `nextgens.admin` | Any | Online players | `RemoveGeneratorsCommand` | No `STOPPING` check. *(Historically called `removeall` in `1.1.1.yml`.)* |
| `sellwand` | `sellwands` | `sellwand <player> <multiplier> <uses>` | `nextgens.admin` | Any | Online players | `SellwandCommand` | `< 0` → `-1` (unlimited); `0` normalized to `1` *(fixed in `1.3.7`)*. |
| `startevent` | — | `startevent <event\|random>` | `nextgens.admin` | Any | Event IDs + `random` | `StartEventCommand` | `event` ID case-sensitive; `random` hits `EventManager` bug. |
| `stopevent` | — | `stopevent` | `nextgens.admin` | Any | — | `StopEventCommand` | — |
| `startcorruption` | — | `startcorruption` | `nextgens.admin` | Any | — | `StartCorruptionCommand` | Listed in `config.yml` `messages.help` *(synced in `1.3.7`)*. |
| `view` | — | `view [player]` | `nextgens.view` (+ `.others`) | Player only | Cached user names | `ViewCommand` | Opens own view when `[player]` is omitted *(fixed in `1.3.7`)*. |
| `trust` | — | `trust <add\|remove\|list> [player]` | **NONE** | Player only | `add`: online players; `remove`: members | `TrustCommand` | `O(1)` cached lookup + non-blocking async fallback for uncached offline players *(fixed in `1.3.7`)*. |
| `reload` | — | `reload` | `nextgens.admin` | Any | — | `ReloadCommand` | Doesn't reload commands or `HologramManager`. |

*(Console missing `[player]` on `/pickupgens`, `/sell`, `/genshop` sends `messages.console-usage` (`{command}`) from `config.yml`. Player-only commands silently ignore console.)*
