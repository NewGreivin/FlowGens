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
| **SQL Transactions (Users)** | **No** — `UserRepository#saveUsers()` runs `executeBatch()` with default `autoCommit = true`. | `UserRepository.java:78-88` |
| **Duplicate Row Prevention** | `UNIQUE` constraint on `nextgens_generator.location` and `nextgens_user.uuid`. *(Note MySQL `TEXT UNIQUE` issue!)* | `DatabaseManager.java:95,105` |
| **Foreign Key Referential Integrity** | **None** — no FKs between `nextgens_generator.owner` and `nextgens_user.uuid`, nor validation that `generator_id` exists at SQL layer. | `DatabaseManager.java` |
| **Location Parsing Validation** | **Strong** — `ChunkCoord#fromSerializedLocation()` rejects null, wrong arity, blank world, non-finite numbers, and out-of-range block/rotation coordinates. | `ChunkCoord.java:19-42` |
| **Positional `ResultSet` Reads** | **Fragile** — `UserRepository#extractUserFromResultSet()` reads `1..11` positionally instead of by column name. | `UserRepository.java:95-115` |
| **Delete-Before-Save Order** | Within a batch, `delete.executeBatch()` runs before `save.executeBatch()`, and `pendingGenerators` holds only one entry per location so a location cannot appear in both. | `DatabaseManager.java:190-206` |
| **Missing `saveUser`/`saveGenerator` Paths** | Settings GUI toggles (`PlayerSettingsInventory`), generator autosell stats (`SellManager#sell`), and admin repairs (`RepairCommand`) bypass persistence! | See `04-player-data.md`, `05-generator-data.md` |
| **MySQL `TEXT UNIQUE` + Legacy Driver** | `location TEXT UNIQUE` fails in strict MySQL/MariaDB without prefix length; `com.mysql.jdbc.Driver` is deprecated. | `DatabaseManager.java:58,95` |
| **Unused `database.immediate-saving`** | Present in `config.yml:36`, **never read** anywhere in Java source! | `config.yml:36` |
