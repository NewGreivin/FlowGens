---
id: SEC-001
title: Security Overview
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellManager.java
  - src/main/java/com/muhammaddaffa/nextgens/sellwand/listeners/SellwandListener.java
  - src/main/java/com/muhammaddaffa/nextgens/discord/DiscordWebHook.java
related_documents:
  - 02-permission-security.md
  - 04-duplication-prevention.md
  - 05-economic-exploits.md
  - 10-known-security-risks.md
---

# Security & Performance Audit Overview

This section documents **read-only static audit findings** across security, permissions, duplication prevention, economic exploits, memory, async safety, and performance. No source code was modified.

## Severity Distribution of Verified Findings

| Severity | Count | Primary Categories |
|---|---|---|
| **CRITICAL** | 0 *(4 fixed in `1.3.7`)* | Infinite recursion/inverted chance (`EventManager`), multiplier cliff (`SellDataCalculator`), `GeneratorTask` multi-thread/lag-dupe, `CorruptionTask` race/ignored flag |
| **HIGH** | 0 *(8 fixed in `1.3.7`)* | Slimefun typo, `/repairgens` disabled by default, corrupted break ghost generator, skyblock global wipe, `UpgradeGensInventory` delay-0 task leak, uncapped cashback exploit, PAPI null-player NPE + earnings bug, unsaved settings toggles |
| **MEDIUM** | 0 *(17 fixed in `1.3.7`)* | `RSK-013`–`RSK-029` all resolved in `1.3.7` (`RepairCommand`, `DiscordWebHook`/`DiscordExecute`, `DatabaseManager` MySQL DDL/driver, `TrustCommand`/`UserManager` `O(1)` name cache + async lookup, `ViewInventory`, Folia/main-thread particles & `NotifyTask`, sellwands, prevention/upgrade listeners, `SellManager` rollback + dirty-user batching, price hooks) |
| **LOW** | 0 *(resolved in `1.3.7`)* | `RSK-030` resolved in `1.3.7` (named `UserRepository` reads + transactional 250-row batches, removed dead `Settings.AUTO_SAVE_ENABLED`/`LinkerServices`, added `FormatBalance` `Qi` suffix, isolated PAPI player parsing in `UpgradeInventory`, validated `ShopInventory` costs, implemented `resetmax all` & batched `give all`, synced `messages.help`). |

*(Detailed risk register in [`10-known-security-risks.md`](10-known-security-risks.md) and [`../14-TECHNICAL-REFERENCE/08-risk-register.md`](../14-TECHNICAL-REFERENCE/08-risk-register.md).)*
