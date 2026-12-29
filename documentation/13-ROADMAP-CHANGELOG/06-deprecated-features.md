---
id: RM-006
title: Deprecated, Unused & Stale Features
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/java/com/muhammaddaffa/nextgens/utils/Settings.java
  - src/main/java/com/muhammaddaffa/nextgens/discord/DiscordWebHook.java
  - update_logs/1.0.9.yml
  - update_logs/1.1.1.yml
related_documents:
  - 07-technical-debt-register.md
---

# Deprecated, Removed & Unused Items

| Item | Location | Status | Notes |
|---|---|---|---|
| Toggle cashback command | `update_logs/1.0.9.yml` | Removed | Replaced by `/genssettings` GUI. |
| Periodic auto-save & save-on-stop | `update_logs/1.1.1.yml` | Removed | Replaced by coalesced async writes (`DatabaseManager`). |
| `bStats` metrics & Spigot/BuiltByBit updater | `NextGens.java`, `pom.xml` | Removed (`1.3.7`) | Deleted `BSTATS_ID`, `SPIGOT_ID`, `BUILTBYBIT_ID`, `bstats-bukkit`, and `UpdateChecker` hook. |
| `auto-save.enabled`, `shift-pickup` | `Settings.java:47` | Dead key | `auto-save.enabled` still read by `Settings` despite removal from `config.yml`. (`shift-pickup` was only read by removed bStats.) |
| `database.immediate-saving` | `config.yml:36` | Dead key | Present in YAML, never read in Java. |
| `commands.removeall` | `update_logs/1.1.1.yml` | Renamed | Now `/gens removegenerators`. |
| `FabledSkyblock` hook | `plugin.yml:23`, `update_logs/1.0.9.yml` | Removed/Absent | Still in `plugin.yml` `softdepend`; zero Java code. |
| `PlotSquared` & `SquirrelID` | `pom.xml:213-229` | Unused deps | Zero Java references; not in `plugin.yml`. |
| `com.mysql.jdbc.Driver` | `DatabaseManager.java` | Replaced (`1.3.7`) | Prefers `com.mysql.cj.jdbc.Driver` with fallback to legacy/MariaDB driver or JDBC `ServiceLoader`. |
| `new URL(String)` | `DiscordWebHook.java` | Replaced (`1.3.7`) | Replaced with `URI.create(...).toURL()` + HTTPS Discord host validation. |
| `User#invitationMap` & invite methods | `User.java:30,256-291` | Unused | Never called by `TrustCommand`. |
| `Drop#shouldUse()` | `Drop.java:60` | Unused | Never called. |
| `GeneratorPreventionListener#getTopInventory()` | `GeneratorPreventionListener.java:220-229` | Unused | Private dead method. |
| `HologramManager#unregister()` | `HologramManager.java:59` | Unused internally | Public extension hook. |
| `DiscordWebHook` rich embed helpers | `DiscordWebHook.java` | Unused internally | `Footer`, `Thumbnail`, `Image`, `Author`, `Field`, `avatarUrl`, `tts`. |
| `messages.global-reset`, `give-all` | `config.yml` | Unused keys | No matching command paths (`messages.global-repair` is now used by `/gens repair all` as of `1.3.7`). |
