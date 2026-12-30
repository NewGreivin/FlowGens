---
id: DB-012
title: Data Integrity Analysis
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/users/UserRepository.java
  - src/main/java/com/muhammaddaffa/nextgens/database/ChunkCoord.java
related_documents:
  - 02-data-model.md
  - 04-player-data.md
  - 05-generator-data.md
---

# Data Integrity Analysis

| Integrity Concern | Assessment | Source Evidence |
|---|---|---|
| **SQL Transactions (Generators)** | **Yes** — `writeGeneratorBatch()` sets `autoCommit = false`, executes delete + save batches, commits, and rolls back on failure. | `DatabaseManager.java:186-214` |
| **SQL Transactions (Users)** | **Yes (`1.3.7`)** — `UserRepository#saveUsers()` sets `autoCommit = false`, executes `250`-row batches under `writeLock`, commits, and rolls back on failure. | `UserRepository.java` |
| **Duplicate Row Prevention** | `UNIQUE` constraint on `nextgens_generator.location` (`VARCHAR(255) UNIQUE` on MySQL, `TEXT UNIQUE` on SQLite) and `nextgens_user.uuid`. | `DatabaseManager.java` |
| **Foreign Key Referential Integrity** | **None** — no FKs between `nextgens_generator.owner` and `nextgens_user.uuid`, nor validation that `generator_id` exists at SQL layer. | `DatabaseManager.java` |
| **Location Parsing Validation** | **Strong** — `ChunkCoord#fromSerializedLocation()` rejects null, wrong arity, blank world, non-finite numbers, and out-of-range block/rotation coordinates. | `ChunkCoord.java:19-42` |
| **Named `ResultSet` Reads (`1.3.7`)** | **Safe** — `UserRepository#extractUserFromResultSet()` reads explicit columns by name. | `UserRepository.java` |
| **Delete-Before-Save Order** | Within a batch, `delete.executeBatch()` runs before `save.executeBatch()`, and `pendingGenerators` holds only one entry per location so a location cannot appear in both. | `DatabaseManager.java:190-206` |
| **Persistence Coverage (`1.3.7`)** | Settings GUI toggles (`PlayerSettingsInventory`), generator autosell stats (`SellManager` 5s coalesced dirty-user flush + shutdown flush), and admin repairs (`RepairCommand` loaded + unloaded SQL update) all persist cleanly. | `PlayerSettingsInventory`, `SellManager`, `RepairCommand`, `DatabaseManager` |
| **MySQL Driver & Strict DDL (`1.3.7`)** | Auto-detects `com.mysql.cj.jdbc.Driver` with legacy/MariaDB fallback and uses `location VARCHAR(255) UNIQUE` on MySQL to satisfy strict key-length rules. | `DatabaseManager.java` |
| **Unused `database.immediate-saving`** | Present in `config.yml:36`, **never read** anywhere in Java source! | `config.yml:36` |
