---
id: CFG-009
title: Reload Behavior
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/commands/subcommands/ReloadCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 01-configuration-overview.md
---

# `/nextgens reload` Behavior

Exact execution sequence in `ReloadCommand.java:24-44`:
1. `Config.reload()` (reloads all registered MDLib `Config` instances).
2. `Settings.init()` (refreshes static `config.yml` & `corrupt_gui.yml` fields) and `NotifyTask.start(generatorManager)` (restarts broken-generator reminder timer with the updated `corruption.notify.interval`).
3. `GeneratorTask.flush()` (destroys holograms unless `HolographicDisplays` installed).
4. `generatorManager.loadGenerators()` (synchronous clear & reload).
5. `ExecutorManager.getProvider().async(generatorManager::refreshActiveGenerator)` (updates live `ActiveGenerator` definitions asynchronously).
6. `eventManager.loadEvents(); eventManager.refresh();` (keeps active event duration if ID still exists; else `forceEnd()`).
7. `worthManager.load()` (clears non-thread-safe `HashMap`s and reloads `worth.yml`).
8. `WorldBoostCache.init()` (clears & repopulates `world-multipliers.*`).
9. Sends `messages.reload`.
10. `FastInvManager.closeAll()` (closes all open plugin GUIs, cancelling any running `UpgradeTask`).

## What Does **NOT** Reload (Restart Required)
- Command names, aliases, and `enabled` toggles (`commands.*`, `sell-command`).
- Hologram provider selection (`holograms.type` — `HologramManager#load()` runs only in `onEnable()`).
- Database backend/credentials (`mysql.*` — `DatabaseManager#connect()` runs only in `onEnable()`).
- Hook registrations (`WildTools`, `DeluxeSellwands`, `SSB2`, `BentoBox`, `Bolt`, `LWC`, `Slimefun`).
- `RefundManager` queue (preserved intentionally without clearing per `docs/refunds.md`).
