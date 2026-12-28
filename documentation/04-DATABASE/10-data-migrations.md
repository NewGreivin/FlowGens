---
id: DB-010
title: Data Migrations
status: partially_verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 02-data-model.md
  - ../11-DEPLOYMENT-OPERATIONS/05-migration-guide.md
---

# Data Migrations

NextGens has **no schema versioning table or migration framework** (no Flyway, Liquibase, or `schema_version` table).

## Observed Schema Evolution Mechanism
- In `DatabaseManager#createUserTable()` (lines 118–127), **9 sequential `ALTER TABLE nextgens_user ADD COLUMN ...` statements** execute on every startup, passing `ex -> {}` to silently swallow errors when columns already exist:
  `multiplier`, `earnings`, `items_sold`, `normal_sell`, `sellwand_sell`, `toggle_cashback` (`DEFAULT 1`), `toggle_inventory_sell`, `toggle_gens_sell`, `member_set`.
- **`nextgens_generator`** has no `ALTER TABLE` migrations.
- **SQLite ↔ MySQL migration tool**: **`NOT IMPLEMENTED`**. Switching `mysql.enabled` requires manual SQL export/import.
- **Config migrations**: Handled by MDLib's `ConfigUpdater.update(...)` (`NextGens#update()` lines 282–300) for `config.yml` (ignoring `sell-options.sound`, `world-multipliers`) and `events.yml` (ignoring `events.events`). Other YAML files (`shop.yml`, `worth.yml`, `generators.yml`, `gui/*.yml`, `webhook.yml`) are NOT auto-updated.
