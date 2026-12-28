---
id: DB-002
title: Data Model & SQL Schema
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/users/UserRepository.java
related_documents:
  - 03-entities-and-relationships.md
  - 04-player-data.md
  - 05-generator-data.md
---

# Data Model & Exact SQL Schema

## Table 1: `nextgens_generator` (`DatabaseManager.java:93-101`)

```sql
CREATE TABLE IF NOT EXISTS nextgens_generator (
    owner VARCHAR(255),
    location TEXT UNIQUE,
    generator_id TEXT,
    timer DECIMAL(18,2),
    is_corrupted INT
);
```

- **Upsert (MySQL)**: `INSERT ... ON DUPLICATE KEY UPDATE owner=VALUES(owner), generator_id=VALUES(generator_id), timer=VALUES(timer), is_corrupted=VALUES(is_corrupted)`
- **Upsert (SQLite)**: `INSERT ... ON CONFLICT(location) DO UPDATE SET owner=excluded.owner, generator_id=excluded.generator_id, timer=excluded.timer, is_corrupted=excluded.is_corrupted`
- **Delete**: `DELETE FROM nextgens_generator WHERE location=?`

> [!WARNING]
> **MySQL DDL Risk**: `location TEXT UNIQUE` fails in MySQL/MariaDB strict mode without a key prefix length (`ERROR 1170: BLOB/TEXT column 'location' used in key specification without a key length`).

## Table 2: `nextgens_user` (`DatabaseManager.java:103-128`)

```sql
CREATE TABLE IF NOT EXISTS nextgens_user (
    uuid VARCHAR(255) UNIQUE,
    bonus INT,
    multiplier DOUBLE,
    earnings DOUBLE,
    items_sold INTEGER,
    normal_sell INTEGER,
    sellwand_sell INTEGER,
    toggle_cashback BOOL,
    toggle_inventory_sell BOOL,
    toggle_gens_sell BOOL,
    member_set TEXT
);
```

- **Explicit Primary Keys / Foreign Keys / Secondary Indexes**: **NONE declared** (only `UNIQUE` constraints on `location` and `uuid`). Note: `owner` on `nextgens_generator` has **no index** and **no foreign key** to `nextgens_user.uuid`.

## YAML Schema: `data.yml`
```yaml
items:
  <player-uuid>:
    - wheat_generator
    - pumpkin_generator
events:
  id: 2x_sell
  timer: 84.3
event-wait-time: 900.0
event-index: 2
```

## Item PDC Keys (`NextGens.java:218-226`)
| Constant | Key Name | `PersistentDataType` | Attached To |
|---|---|---|---|
| `generator_id` | `nextgens_generator_id` | `STRING` | Generator items |
| `drop_value` | `nextgens_drop_value` | `DOUBLE` | Generator drop items |
| `sellwand_global` | `nextgens_sellwand_global` | `STRING` (random UUID) | Sellwands |
| `sellwand_multiplier` | `nextgens_sellwand_multiplier` | `DOUBLE` | Sellwands |
| `sellwand_uses` | `nextgens_sellwand_uses` | `INTEGER` (`-1` = unlimited) | Sellwands |
| `sellwand_total_sold` | `nextgens_sellwand_total_sold` | `DOUBLE` | Sellwands |
| `sellwand_total_items` | `nextgens_sellwand_total_items` | `INTEGER` | Sellwands |
