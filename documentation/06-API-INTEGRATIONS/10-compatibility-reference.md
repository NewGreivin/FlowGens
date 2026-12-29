---
id: API-COMP-001
title: Compatibility Reference
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - pom.xml
  - src/main/resources/plugin.yml
  - CHANGELOG.md
  - docs/holograms.md
  - docs/refunds.md
  - AGENTS.md
related_documents:
  - ../11-DEPLOYMENT-OPERATIONS/02-server-requirements.md
---

# Compatibility Reference

| Dimension | Supported / Configured | Notes & Evidence |
|---|---|---|
| **Minecraft API Floor** | `1.21` (`api-version: '1.21'`) | Compiled against `spigot-api:1.21.11-R0.1-SNAPSHOT`. `item-model` uses `ItemMeta#setItemModel(NamespacedKey)`, which requires `1.21.4+` if configured. |
| **Java Runtime** | Java `21+` | Emitted bytecode `<release>21</release>`; built with JDK `25`. |
| **Spigot / Paper** | `1.21+` | Primary targets (`CHANGELOG.md` 1.3.7 fixed loading on 1.21). |
| **Folia** | `folia-supported: true` | `RefundManager`, `GeneratorManager`, `GeneratorTask`, `AutosellManager`, `NotifyTask`, `GeneratorParticle`, `ViewInventory`, `PickupCommand`, `SSB2Listener`, and `BentoListener` use region/entity dispatch or lazy chunk cleanup; `UpgradeGensInventory` bulk runner still uses a global sync timer (`PARTIALLY VERIFIED`). |
| **SQLite** | Server-provided `org.sqlite.JDBC` | Default backend (`<pluginDataFolder>/generators.db`). |
| **MySQL / MariaDB** | Server-provided driver | Auto-detects `com.mysql.cj.jdbc.Driver` (fallback to legacy/MariaDB/JDBC `ServiceLoader`) and uses `location VARCHAR(255) UNIQUE` on MySQL (`1.3.7`). |
| **FancyHolograms** | `2.10.0` (`pom.xml` & `docs/holograms.md`) | Optional; only loaded when enabled & selected/fallback. |
| **Live Verification** | `UNVERIFIED` | No live Minecraft, Folia, or third-party plugin session was executed during this static documentation audit. |
