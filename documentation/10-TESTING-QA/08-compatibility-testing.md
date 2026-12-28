---
id: QA-008
title: Compatibility Testing Matrix
status: unverified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - pom.xml
  - src/main/resources/plugin.yml
  - AGENTS.md
related_documents:
  - ../06-API-INTEGRATIONS/10-compatibility-reference.md
---

# Compatibility Testing Matrix (Proposed — Not Executed)

| Target | Version | Key Checks | Status |
|---|---|---|---|
| **Paper** | `1.21.0`–`1.21.3` | Loading, bytecode remapping, confirm `item-model` skipped when unconfigured | `UNVERIFIED` |
| **Paper** | `1.21.4+` / `1.21.11` | `item-model` custom models, `FancyHolograms`, full gameplay loop | `UNVERIFIED` |
| **Spigot** | `1.21+` | Plugin enable, `/sell` override, command aliases, Vault/PAPI hooks | `UNVERIFIED` |
| **Folia** | `1.21+` | `RefundManager` `EntityScheduler`, plus reproduce known hazards in `GeneratorTask`, `AutosellManager`, `UpgradeGensInventory`, `PickupCommand`, `ViewInventory`, `NotifyTask` | `UNVERIFIED` |
| **MySQL / MariaDB** | `8.x` / `10.x` | Driver class loading (`com.mysql.jdbc.Driver` vs `cj`), strict mode `TEXT UNIQUE` DDL | `UNVERIFIED` |
| **Java Runtime** | `21` and `25` | Confirm Java 21 bytecode loads cleanly on both JVM versions | `UNVERIFIED` |
