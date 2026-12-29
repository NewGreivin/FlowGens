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
| **CRITICAL** | 4 | Infinite recursion/inverted chance (`EventManager`), multiplier cliff (`SellDataCalculator`), `GeneratorTask` multi-thread/lag-dupe, `CorruptionTask` race/ignored flag |
| **HIGH** | 8 | Slimefun typo, `/repairgens` disabled by default, corrupted break ghost generator, skyblock global wipe, `UpgradeGensInventory` delay-0 task leak, uncapped cashback exploit, PAPI null-player NPE + earnings bug, unsaved settings toggles |
| **MEDIUM** | 10 | `RepairCommand` async/unsaved, `DiscordWebHook` SSRF/escaping/mentions, `SellwandManager` `uses == 0` unlimited, `GeneratorPreventionListener` `MONITOR` explosion mutation, `UpgradeListener` `MONITOR`, `ViewInventory` bypasses, `HandSellListener` air-click/full-inv, `User` linear lookups, `delayMap` leak, MySQL DDL *(`PlayableSound` double play & `AutosellManager` interval fixed in `1.3.7`)* |
| **LOW** | 9+ | Minor config typos, dead fields/imports, unused `database.immediate-saving`, deprecated `new URL(String)`, double formatting limits |

*(Detailed risk register in [`10-known-security-risks.md`](10-known-security-risks.md) and [`../14-TECHNICAL-REFERENCE/08-risk-register.md`](../14-TECHNICAL-REFERENCE/08-risk-register.md).)*
