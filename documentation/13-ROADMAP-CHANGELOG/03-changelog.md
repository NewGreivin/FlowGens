---
id: RM-003
title: Changelog (Mirror of Repo CHANGELOG.md)
status: verified
analysis_status: complete
version: 1.4.0
created: 2026-12-28
updated: 2026-12-30
source_references:
  - CHANGELOG.md
related_documents:
  - 02-version-history.md
---

# Changelog

Summary mirror of [`../../CHANGELOG.md`](../../CHANGELOG.md) (authoritative source of release notes):

## 1.4.0 — Released (2026-12-30)

- **Added**: High-scale global `/pickupgens` & lazy unloaded-chunk cleanup (`idx_nextgens_generator_owner`, `nextgens_pending_removals`), global `/gens repair all`, `/gens resetmax all`, and batched `/gens give all` (`50`/tick, capped `1..10,000`), new `config.yml` keys (`commands.repair_gens.enabled`, `messages.pickup-in-progress`, `messages.console-usage`, `messages.invalid-target`), `FormatBalance` `"Qi"` (`10^18`) suffix, free `/genshop` items (`cost: 0`), `O(1)` `UserManager` name cache, `SellCommandUseEvent` in generator auto-sell, and `DiscordExecute.shutdown()`.
- **Changed**: Rebranded to `NewGreivin` (`plugin.yml`, `config.yml`, `GensExpansion`), synced `GensExpansion#getVersion()` to plugin version, bumped `MDLib` to `2.4.9` (bytecode `21`), applied sell multipliers + cap in generator auto-sell, activated per-player `nextgens.autosell.inv.<n>` intervals with Folia `EntityScheduler`, restarted `NotifyTask` on `/gens reload`, updated `GiveCommand` target handling, and synced `config.yml` `messages.help` and `docs/holograms.md`.
- **Fixed**: Resolved all baseline audit findings (`RSK-001`–`RSK-030`) across 1.21 loading, shutdown, events, multipliers (`BigDecimal` direct formula), `GeneratorTask`, `CorruptionTask`, Slimefun typo, corrupted breaks, `UpgradeGensInventory`, cashback `[0, 100]` cap, `GensExpansion`, `PlayerSettingsInventory`, skyblock listeners, `/gens view`, `PlayableSound`, bundled generator YAMLs, sellwands, prevention/upgrade listeners, `delayMap`, `SellManager`, price hooks, Discord webhooks (HTTPS + RFC 8259 escaping + `allowed_mentions`), `DatabaseManager` (SQLite data folder + MySQL driver/DDL), non-blocking `/gens trust`, `ViewInventory`, thread-safe particles/`NotifyTask`, `UserRepository` named reads + transactional batches, `UpgradeInventory` isolated PAPI, and `ShopInventory` cost validation.
- **Removed**: `bStats` metrics (`bstats-bukkit:3.1.0`), Spigot/BuiltByBit IDs, Spigot `UpdateChecker` (`nextgens.notifyupdate`), legacy author Discord link, and dead `Settings.AUTO_SAVE_ENABLED`.

### Key Git Commits Included in `1.4.0` (above `1.3.6` / `7af6807`)
- `bf537ab` — `fix(selling): integrate generator multipliers with payment checks` (base `master` merge incl. `5f3b4f1`, `6bacd0e`, `f6139ba`)
- `3f64fd9` — `chore: remove bStats/Spigot telemetry and sync docs`
- `ee605dd` — `fix(core): resolve critical event, multiplier, generator, and corruption bugs`
- `18b4f15` — `fix(core): fix Slimefun hook typo, enable /repairgens by default, and prevent corrupted break ghost gens`
- `8ba8a79` — `fix(core): fix upgrade task leak, cap cashback, harden PAPI expansion, and persist player settings`
- `49e8b27` — `fix(hooks): scope skyblock cleanup to island with indexed lazy unloaded removal`
- `aeb5c1e` — `refactor(messages): move pickup-in-progress and console-usage messages to config.yml`
- `9b622f8` — `fix(config): fix multiplier-decrease key typo and sync FancyHolograms doc version`
- `01330dd` — `fix(core): fix self /gens view, deduplicate XSound playback, and honor per-player autosell intervals`
- `8ff42ae` — `fix(config): align bundled generator prices, drop values, lore, and Netherite spelling`
- `370bcfb` — `fix(security): harden sellwands, prevention/upgrade listeners, dupe cooldown map, sell rollback, and price hooks`
- `c755259` — `fix(core): harden repair command, discord webhooks, database setup, trust lookups, view pickup, and thread-safe effects`
- `d815ea0` — `fix(core): resolve RSK-030 cleanup and add high-scale resetmax/give all commands`

## 1.3.6 — Released
Previous release; customer-facing release notes maintained in published update history.
