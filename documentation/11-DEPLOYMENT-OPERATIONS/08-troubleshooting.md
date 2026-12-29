---
id: OPS-008
title: Troubleshooting Guide
status: verified
analysis_status: complete
version: 1.3.7-unreleased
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
| `/repairgens` says unknown command *(Fixed in `1.3.7`)* | Older configs without `commands.repair_gens.enabled` previously defaulted to `false` (`RepairGensCommand.java:15`). | Upgrade to `1.3.7+` (defaults to `true`) or add `enabled: true` under `commands.repair_gens:` and restart. |
| `/gens view` (no args) says no user | `ViewCommand.java:26-27` passes `null` to `getUser((String) null)`. | Pass your own name explicitly: `/gens view <yourName>`. |
| `/gens removemultiplier` sends no sender msg *(Fixed in `1.3.7`)* | Pre-`1.3.7` `config.yml` had typo `multiplier-decrase` instead of `multiplier-decrease`. | Upgrade to `1.3.7+` or rename YAML key to `multiplier-decrease` and `/gens reload`. |
| Slimefun pickaxe breaks generators *(Fixed in `1.3.7`)* | Pre-`1.3.7` builds checked `"Slimfun"` typo instead of `"Slimefun"` (`NextGens.java:267`). | Upgrade to `1.3.7+`. |
| `%nextgens_statistics_earnings_string%` is always `0` *(Fixed in `1.3.7`)* | Pre-`1.3.7` builds replaced `.` with `,` before `Double.parseDouble`. | Upgrade to `1.3.7+` (returns `(long) earnings`). |
| `StackOverflowError` when starting random event | `EventManager#getRandomEvent()` has inverted chance check (`chance: 100` always rejected!). | Keep `events.random: false` and lower `chance` values / ensure eligible events exist. |
| Sounds play twice | `PlayableSound#play()` invokes `XSound#play()` twice. | No config workaround (other than custom sound names not matching `XSound`). |
| Corruption wave broadcasts never appear | `CorruptionTask` checks `actuallyCorrupted` before async `sync()` callback runs. | No config workaround; check player reminders (`NotifyTask`). |
| Player receives less money at `1.0x` than `0.99x` | `SellDataCalculator.java:34-38` cliff bug (`< 1` adds `+1`, `>= 1` does not). | Configure multipliers carefully around `1.0` until patched. |
| Discord warnings spamming console every event | Default `webhook-event.url: ''` still spawns worker & retries 3×. | Provide a valid Discord webhook URL in `webhook.yml`. |
| MySQL table creation fails (`ERROR 1170`) | `location TEXT UNIQUE` lacks prefix length in strict MySQL/MariaDB. | Pre-create `nextgens_generator` with `location VARCHAR(512) UNIQUE` (or SQLite). |
| Settings in `/genssettings` reset after restart | `PlayerSettingsInventory` never calls `saveUser(user)`. | Toggle only persists if player later runs `/sell`, trust, or admin max/multi command. |
| `/gens repair <player>` resets after restart | `RepairCommand` never calls `saveActiveGenerator()`. | Use `/repairgens` or GUI repair instead. |
| `FancyHolograms` shows `NoClassDefFoundError` (older 1.3.3) | Issue #16 fixed in current source via lazy lambdas (`docs/holograms.md`). | Upgrade to current build and set `holograms.type: DecentHolograms`. |
