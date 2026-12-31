---
id: OPS-008
title: Troubleshooting Guide
status: verified
analysis_status: complete
version: 1.4.0
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/commands/RepairGensCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/subcommands/RemoveMultiplierCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/subcommands/ViewCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/java/com/muhammaddaffa/nextgens/hooks/papi/GensExpansion.java
related_documents:
  - ../13-ROADMAP-CHANGELOG/04-known-issues.md
---

# Troubleshooting Guide (Symptom → Verified Root Cause)

| Symptom | Verified Root Cause | Workaround |
|---|---|---|
| `/repairgens` says unknown command *(Fixed in `1.4.0`)* | Older configs without `commands.repair_gens.enabled` previously defaulted to `false` (`RepairGensCommand.java:15`). | Upgrade to `1.4.0+` (defaults to `true`) or add `enabled: true` under `commands.repair_gens:` and restart. |
| `/gens view` (no args) says no user *(Fixed in `1.4.0`)* | Pre-`1.4.0` `ViewCommand` passed `null` to `getUser((String) null)`. | Upgrade to `1.4.0+` or pass `/gens view <yourName>`. |
| `/gens removemultiplier` sends no sender msg *(Fixed in `1.4.0`)* | Pre-`1.4.0` `config.yml` had typo `multiplier-decrase` instead of `multiplier-decrease`. | Upgrade to `1.4.0+` or rename YAML key to `multiplier-decrease` and `/gens reload`. |
| Slimefun pickaxe breaks generators *(Fixed in `1.4.0`)* | Pre-`1.4.0` builds checked `"Slimfun"` typo instead of `"Slimefun"` (`NextGens.java:267`). | Upgrade to `1.4.0+`. |
| `%nextgens_statistics_earnings_string%` is always `0` *(Fixed in `1.4.0`)* | Pre-`1.4.0` builds replaced `.` with `,` before `Double.parseDouble`. | Upgrade to `1.4.0+` (returns `(long) earnings`). |
| `StackOverflowError` when starting random event *(Fixed in `1.4.0`)* | Pre-`1.4.0` `EventManager#getRandomEvent()` had inverted chance check (`chance: 100` always rejected). | Upgrade to `1.4.0+`. |
| Sounds play twice *(Fixed in `1.4.0`)* | Pre-`1.4.0` `PlayableSound#play()` invoked `XSound#play()` twice. | Upgrade to `1.4.0+`. |
| Corruption wave broadcasts never appear *(Fixed in `1.4.0`)* | Pre-`1.4.0` `CorruptionTask` checked `actuallyCorrupted` before deferred `sync()` ran. | Upgrade to `1.4.0+`. |
| Player receives less money at `1.0x` than `0.99x` *(Fixed in `1.4.0`)* | Pre-`1.4.0` `SellDataCalculator` added `+1` when `< 1.0`. | Upgrade to `1.4.0+`. |
| Discord warnings spamming console every event *(Fixed in `1.4.0`)* | Pre-`1.4.0` blank `webhook-event.url: ''` still spawned worker & retried 3×. | Upgrade to `1.4.0+` (skips silently when blank). |
| MySQL table creation fails (`ERROR 1170`) *(Fixed in `1.4.0`)* | Pre-`1.4.0` `location TEXT UNIQUE` lacked prefix length in strict MySQL/MariaDB. | Upgrade to `1.4.0+` (uses `VARCHAR(255) UNIQUE` on MySQL). |
| Settings in `/genssettings` reset after restart *(Fixed in `1.4.0`)* | Pre-`1.4.0` `PlayerSettingsInventory` did not call `saveUser(user)`. | Upgrade to `1.4.0+`. |
| `/gens repair <player>` resets after restart *(Fixed in `1.4.0`)* | Pre-`1.4.0` `RepairCommand` did not persist repaired state to SQL. | Upgrade to `1.4.0+` (supports `/gens repair <player\|all>` and persists loaded + unloaded gens). |
| `FancyHolograms` shows `NoClassDefFoundError` (older 1.3.3) | Issue #16 fixed in current source via lazy lambdas (`docs/holograms.md`). | Upgrade to current build and set `holograms.type: DecentHolograms`. |
