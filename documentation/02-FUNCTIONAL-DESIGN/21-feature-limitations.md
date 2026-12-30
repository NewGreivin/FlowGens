---
id: FD-LIM-021
title: Feature Limitations & Absences
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/resources/plugin.yml
  - pom.xml
related_documents:
  - 01-functional-requirements.md
  - ../13-ROADMAP-CHANGELOG/04-known-issues.md
---

# Feature Limitations & Explicit Absences

## Absent Template Domains (`NOT IMPLEMENTED`)

| Feature / Domain | Status | Notes |
|---|---|---|
| Quests & Missions | `NOT IMPLEMENTED` | No code, config, commands, or GUIs. |
| Leaderboards / Top Players | `NOT IMPLEMENTED` | No ranking queries or `%nextgens_top_*%` placeholders. |
| Virtual Storage / Collectors | `NOT IMPLEMENTED` | Drops spawn in world or auto-sell directly; only generator refund overflow queue exists. |
| Consumable Booster Items / `AxBoosters` | `NOT IMPLEMENTED` | `AxBoosters` declared in `softdepend` only; zero Java references. |
| Built-in Levels / Prestige / Rebirth | `NOT IMPLEMENTED` | Externalized via `PlaceholderRequirement`. |
| Daily / Streak / Crate Rewards | `NOT IMPLEMENTED` | Only first-join starter, cashback, and drop console commands exist. |
| Standalone Profile GUI | `NOT IMPLEMENTED` | Only `/genssettings` and `/gens view`. |
| Multi-server / Proxy Sync | `NOT IMPLEMENTED` | No Redis, pub/sub, or distributed locking for shared MySQL. |
| Offline Player Admin Commands | `NOT IMPLEMENTED` | `give`, `addmax`, `removemax`, `resetmax`, `addmultiplier`, `removemultiplier`, `setmultiplier`, `repair`, `removegenerators`, `sellwand` all require `OnlinePlayerArg` (and `view` looks up cached `User` by name). |
| Global `all` Variants | `IMPLEMENTED (1.3.7)` | `/gens resetmax all` (`messages.global-reset`), `/gens repair all` (`messages.global-repair`), and batched `/gens give all` (`messages.give-all`) are implemented as of `1.3.7`. |
| Invite/Accept Trust Flow | `NOT IMPLEMENTED` | `User#invitationMap` (60s TTL) exists in model, but `TrustCommand` adds members unconditionally without consent. |
| FabledSkyblock / PlotSquared Hooks | `NOT IMPLEMENTED` | Listed in `plugin.yml` (`FabledSkyblock`) / `pom.xml` (`PlotSquared`) with zero Java hooks. |

## Functional Limitations in Existing Features

1. **Single active global event**: `EventManager` stores a single `activeEvent` field — multiple events cannot run concurrently.
2. **Shop is buy-only**: No sell-back, bulk purchase multipliers, or per-item permissions/requirements.
3. **Hardcoded SQLite path**: Always `"plugins/NextGens/generators.db"`, ignoring custom plugin folder paths.
4. **Hologram provider & commands require restart**: Not refreshed by `/nextgens reload`.
5. **No internal generator schema migration**: No version table or automated data upgrade tooling.
6. **Non-English/custom formatting**: `FormatBalance` formats up to `Qi` (`10^18`) and casts earnings to `long`; some bundled lore uses European comma decimals (`$12,5`, `$187,5`).
7. ~~**Command-line `/repairgens` disabled by default**: Missing `commands.repair_gens.enabled: true` in `config.yml`.~~ *(Fixed in `1.3.7`.)*
8. **Single-threaded/unsafe Folia gaps**: Several tasks (`CorruptionTask`, `NotifyTask`, `UpgradeGensInventory`, `ViewInventory`, particle helpers) perform non-region/async Bukkit calls. *(`GeneratorTask`, `AutosellManager`, `PickupCommand`, `SSB2Listener`, and `BentoListener` updated in `1.3.7`.)*
