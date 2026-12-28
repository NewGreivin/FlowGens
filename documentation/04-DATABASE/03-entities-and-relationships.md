---
id: DB-003
title: Entities and Relationships
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
  - src/main/java/com/muhammaddaffa/nextgens/events/managers/EventManager.java
related_documents:
  - 02-data-model.md
---

# Entities and Relationships (ER Diagram)

Relationships below are **logical/application-enforced** — there are **no SQL foreign key constraints**.

```mermaid
erDiagram
    NEXTGENS_USER {
        varchar uuid UK
        int bonus
        double multiplier
        double earnings
        int items_sold
        int normal_sell
        int sellwand_sell
        bool toggle_cashback
        bool toggle_inventory_sell
        bool toggle_gens_sell
        text member_set "semicolon-delimited UUIDs"
    }

    NEXTGENS_GENERATOR {
        varchar owner "logical FK to user.uuid"
        text location UK "x;y;z;yaw;pitch;world"
        text generator_id "logical FK to YAML Generator.id"
        decimal timer
        int is_corrupted
    }

    DATA_YML_REFUNDS {
        string player_uuid PK
        list generator_ids "List of Generator.id"
    }

    DATA_YML_EVENT_STATE {
        string events_id
        double events_timer
        double event_wait_time
        int event_index
    }

    GENERATOR_YAML_DEF {
        string id PK
        string display_name
        double interval
        string next_generator "self-reference"
        double upgrade_cost
        bool corrupted_enabled
        double fix_cost
        double corrupt_chance
    }

    NEXTGENS_USER ||--o{ NEXTGENS_GENERATOR : "owns"
    NEXTGENS_USER ||--o{ NEXTGENS_USER : "trusts (member_set)"
    NEXTGENS_USER ||--o| DATA_YML_REFUNDS : "pending delivery"
    GENERATOR_YAML_DEF ||--o{ NEXTGENS_GENERATOR : "defines"
    GENERATOR_YAML_DEF ||--o| GENERATOR_YAML_DEF : "upgrades to"
```
