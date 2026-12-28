---
id: OPS-005
title: Migration Guide
status: partially_verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/users/UserRepository.java
related_documents:
  - ../04-DATABASE/10-data-migrations.md
---

# Migration Guide

## SQLite ↔ MySQL Migration (`NOT IMPLEMENTED` in Plugin)
NextGens provides **no built-in SQLite ↔ MySQL migration command**. To migrate manually while the server is **stopped**:
1. Export rows from `nextgens_generator` and `nextgens_user` from the source database.
2. Prepare the target database schema (note: on strict MySQL/MariaDB, `location TEXT UNIQUE` may require changing `location` to `VARCHAR(512) UNIQUE` or adding an index prefix length before starting NextGens!).
3. Import rows preserving exact `owner`, `location` (`x;y;z;yaw;pitch;world`), `generator_id`, `timer`, `is_corrupted`, and exact column order `1..11` in `nextgens_user`.
4. Update `mysql.*` in `config.yml`, start server, and check loaded counts in console.

## Renaming or Removing Generator IDs
- Placed generators whose ID no longer exists are replaced by `GeneratorManager#fixGenerator()` with the **first** loaded generator matching the block's `Material`.
- Pending refunds in `data.yml` for missing IDs are retained and warned once until the ID is restored.
