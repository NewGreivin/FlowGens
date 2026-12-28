---
id: ARCH-009
title: Main Gameplay Data Flow
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/GeneratorTask.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellManager.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
related_documents:
  - 01-architecture-overview.md
  - ../04-DATABASE/07-data-lifecycle.md
---

# Main Gameplay Data Flow

```mermaid
flowchart TD
    Cfg["YAML Definitions\n(generators.yml, generators/*.yml,\nevents.yml, worth.yml, config.yml)"]
    Load["Managers\n(GeneratorManager, EventManager,\nWorthManager, WorldBoostCache)"]
    Place["Player Places Generator\n(PDC: nextgens_generator_id)"]
    Mem["ActiveGenerator in Memory\n(activeGenerators + generatorsByChunk\n+ generatorCount)"]
    DBQ["DatabaseManager Queue\n(coalesced by location, batch 100)"]
    SQL[("SQLite / MySQL\nnextgens_generator")]

    Task["GeneratorTask (5-tick async)"]
    Reg["Region Task\n(Spawn Drop / Run Cmds / Gens Autosell)"]
    Sell["SellManager / SellDataCalculator\n(5 Multiplier Providers + Cap)"]
    Vault["Vault Economy Deposit"]
    UM["User Stats Update\n(nextgens_user async save)"]
    Ref["RefundManager\n(data.yml items.<uuid>)"]

    Cfg --> Load --> Mem
    Place --> Mem
    Mem --> DBQ --> SQL
    SQL -->|ChunkLoadEvent| Mem
    Mem --> Task --> Reg
    Reg -->|Physical Drop| Sell
    Reg -->|Gens Autosell| Sell
    Sell --> Vault & UM
    Place -.->|Pickup / Overflow| Ref
```

Notice that **generator state** flows through the coalesced write queue (`DatabaseManager`), **player profile/stats** flow through `UserRepository#saveUser()`, and **overflow/offline generator items** flow synchronously to YAML (`data.yml`) via `RefundManager`.
