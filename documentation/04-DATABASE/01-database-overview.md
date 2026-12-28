---
id: DB-001
title: Database Overview
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/users/UserRepository.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
  - src/main/java/com/muhammaddaffa/nextgens/events/managers/EventManager.java
related_documents:
  - 02-data-model.md
  - 03-entities-and-relationships.md
  - 08-storage-providers.md
---

# Database & Persistence Overview

NextGens uses a **hybrid SQL + YAML** persistence strategy (plus Bukkit `PersistentDataContainer` on items):

| Mechanism | Provider | Location / Name | Data Stored | Manager |
|---|---|---|---|---|
| **SQL Relational** | SQLite (default) | `plugins/NextGens/generators.db` *(hardcoded!)* | `nextgens_generator`, `nextgens_user` | `DatabaseManager`, `UserRepository`, `GeneratorManager` |
| **SQL Relational** | MySQL (optional) | `mysql.host:port/database` | `nextgens_generator`, `nextgens_user` | `DatabaseManager`, `UserRepository`, `GeneratorManager` |
| **YAML State** | Bukkit YAML | `plugins/NextGens/data.yml` | Pending refunds (`items.<uuid>`), active event state (`events.*`, `event-wait-time`, `event-index`) | `RefundManager`, `EventManager` |
| **Item NBT / PDC** | Bukkit PDC | ItemStack `ItemMeta` | Generator ID, drop sell value, 5 sellwand keys | `NextGens.java:71-78` |

*(No MongoDB, MariaDB-specific driver, Redis, or JSON persistence exists in the codebase.)*
