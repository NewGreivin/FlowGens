---
id: REF-006
title: Data Dictionary
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - ../04-DATABASE/02-data-model.md
---

# Data Dictionary

| Store | Field / Key | Data Type | Format / Range | Nullable | Description |
|---|---|---|---|---|---|
| `nextgens_generator` | `owner` | `VARCHAR(255)` | UUID string | No (logic) | Owning player UUID |
| `nextgens_generator` | `location` | `TEXT UNIQUE` | `x;y;z;yaw;pitch;world` | No | Serialized block location |
| `nextgens_generator` | `generator_id` | `TEXT` | Generator YAML ID | No | Template ID |
| `nextgens_generator` | `timer` | `DECIMAL(18,2)` | `>= 0.0` | No | Elapsed production seconds |
| `nextgens_generator` | `is_corrupted` | `INT` | `0` / `1` | No | Broken state flag |
| `nextgens_user` | `uuid` | `VARCHAR(255) UNIQUE` | UUID string | No | Player UUID |
| `nextgens_user` | `bonus` | `INT` | `>= 0` (expected) | No | Bonus max generator slots |
| `nextgens_user` | `multiplier` | `DOUBLE` | Finite double | No | Personal sell multiplier |
| `nextgens_user` | `earnings` | `DOUBLE` | `>= 0.0` | No | Lifetime earnings |
| `nextgens_user` | `items_sold` | `INTEGER` | 32-bit int | No | Lifetime items sold |
| `nextgens_user` | `normal_sell` | `INTEGER` | 32-bit int | No | Non-sellwand sale count |
| `nextgens_user` | `sellwand_sell` | `INTEGER` | 32-bit int | No | Sellwand sale count |
| `nextgens_user` | `toggle_cashback` | `BOOL` | default `1` (`true`) | No | Cashback notice toggle |
| `nextgens_user` | `toggle_inventory_sell` | `BOOL` | default `0` (`false`) | No | Inv autosell toggle |
| `nextgens_user` | `toggle_gens_sell` | `BOOL` | default `0` (`false`) | No | Gen autosell toggle |
| `nextgens_user` | `member_set` | `TEXT` | `;`-joined UUIDs or `""` | Yes | Trusted member UUIDs |
| `data.yml` | `items.<uuid>` | `List<String>` | Generator IDs | Absent when empty | Pending refund queue |
| `data.yml` | `events.id` | `String` | Event ID | Yes | Active event ID |
| `data.yml` | `events.timer` | `Double` | Seconds remaining | Yes | Active event remaining time |
| `data.yml` | `event-wait-time` | `Double` | Seconds (read as `int`!) | Yes | Cooldown remaining |
| `data.yml` | `event-index` | `Integer` | Index into `eventList` | Yes | Rotation cursor |
| Item PDC | `nextgens_generator_id` | `STRING` | Generator ID | — | Identifies generator item |
| Item PDC | `nextgens_drop_value` | `DOUBLE` | Unit sell price | — | Identifies generator drop item |
| Item PDC | `nextgens_sellwand_global` | `STRING` | Random UUID | — | Identifies sellwand item |
| Item PDC | `nextgens_sellwand_multiplier` | `DOUBLE` | Multiplier | — | Sellwand multiplier |
| Item PDC | `nextgens_sellwand_uses` | `INTEGER` | `-1` = unlimited, `> 0` | — | Remaining uses |
| Item PDC | `nextgens_sellwand_total_sold` | `DOUBLE` | Currency total | — | Lifetime sellwand revenue |
| Item PDC | `nextgens_sellwand_total_items` | `INTEGER` | Item count | — | Lifetime sellwand items |
