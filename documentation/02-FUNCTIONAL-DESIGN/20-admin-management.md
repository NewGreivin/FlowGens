---
id: FD-ADM-020
title: Admin Management
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/commands/MainCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/subcommands/ReloadCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/subcommands/RepairCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/subcommands/GiveCommand.java
related_documents:
  - ../06-API-INTEGRATIONS/01-command-reference.md
  - ../08-CONFIGURATION/09-reload-behavior.md
---

# Admin Management (`MOD-CMD-001`)

Administrative capabilities are exposed via `nextgens.admin` subcommands under `/nextgens` (alias `/gens`) plus `*.others` overrides on player commands:

| Subcommand | Args | Action | Caveats / Bugs |
|---|---|---|---|
| `give` | `<player\|all> <id> [amount]` | Delivers generators via `RefundManager` (`1..10,000`); `all` batches `50` players/tick (+ Folia `EntityScheduler`). | Updated in `1.3.7` using `messages.give-all`. |
| `addmax` | `<player> <amount>` | `user.addBonus(amount)` + async save. | Negative `amount` accepted; `addBonus` doesn't clamp `< 0`. |
| `removemax` | `<player> <amount>` | `user.removeBonus(amount)` (clamps `< 0`) + async save. | Negative `amount` actually adds bonus! |
| `resetmax` | `<player\|all>` | Sets `bonus = 0`; `all` resets memory + single serialized SQL `UPDATE`. | Updated in `1.3.7` using `messages.global-reset`. |
| `addmultiplier` (`addmulti`) | `<player> <amount>` | `user.addMultiplier(amount)` + async save. | No NaN/Infinity/negative/limit check. |
| `removemultiplier` (`removemulti`) | `<player> <amount>` | `user.removeMultiplier(amount)` + async save. | Sender key `messages.multiplier-decrease` fixed in `1.3.7`. |
| `setmultiplier` (`setmulti`) | `<player> <amount>` | `user.setMultiplier(amount)` + async save. | No NaN/Infinity/negative/limit check. |
| `sellwand` (`sellwands`) | `<player> <multiplier> <uses>` | Gives PDC sellwand via `Common.addInventoryItem`. | Normalizes `< 0` to `-1` (unlimited) and `0` to `1` (`1.3.7`). |
| `repair` | `<player\|all>` | Synchronized + persisted repair across loaded & unloaded chunks, destroys holograms. | Updated in `1.3.7` using `messages.global-repair`. |
| `removegenerators` | `<player>` | Unregisters all player gens and sets blocks to `AIR`. | Online players only; no `STOPPING` check. |
| `startevent` | `<id\|random>` | Force-starts event if none active. | `random` vulnerable to `EventManager#getRandomEvent()` bugs. |
| `stopevent` | — | Calls `eventManager.forceEnd()`. | — |
| `startcorruption` | — | Calls `CorruptionTask.getInstance().corruptGenerators()`. | Listed in `messages.help` (`1.3.7`); no null check. |
| `reload` | — | Reloads configs, `Settings`, flushes holograms, reloads gens/events/worth/`WorldBoostCache`, closes all `FastInv` GUIs. | Does NOT reload commands or `HologramManager`; `refreshActiveGenerator` runs async. |

Also note `*.others` nodes: `nextgens.pickup.others`, `nextgens.sell.others`, `nextgens.shop.others`, `nextgens.view.others`, `nextgens.pickupgui.others`, `nextgens.break.others`.
