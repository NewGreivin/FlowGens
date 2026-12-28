---
id: ARCH-004
title: Module Dependency Graph
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 03-system-components.md
  - 05-package-structure.md
---

# Module Architecture & Dependency Graph

```mermaid
flowchart TD
    CMD["commands"] --> GUI["gui"]
    CMD --> GEN["generators"]
    CMD --> USER["users"]
    CMD --> EVT["events"]
    CMD --> SELL["sell"]
    CMD --> SWAND["sellwand"]
    CMD --> REF["refund"]

    GUI --> GEN
    GUI --> USER
    GUI --> REF
    GUI --> AUTO["autosell"]

    GEN --> DB["database"]
    GEN --> HOLO["hologram"]
    GEN --> EVT
    GEN --> CACHE["cache"]
    GEN --> REQ["requirements"]
    GEN --> USER
    GEN --> SELL
    GEN --> AUTO
    GEN --> REF

    EVT --> DISC["discord"]
    SELL --> USER
    SELL --> EVT
    SELL --> CACHE
    SELL --> API["api"]
    SWAND --> SELL
    AUTO --> SELL
    AUTO --> USER
    HOOK["hooks"] --> GEN
    HOOK --> REF
    HOOK --> USER
    HOOK --> EVT
    HOOK --> SELL
    USER --> DB
    API --> GEN & REF & USER & WORTH["worth"] & SWAND & EVT
```

## Notable Coupling Observations
- **Circular runtime reference via `NextGens.getInstance()`**: While constructors inject many dependencies, classes frequently reach back into static `NextGens.getInstance()`, `NextGens.getApi()`, and static `NextGens.*_CONFIG` fields (e.g., `SellDataCalculator`, `SellwandManager`, `AutosellManager`, `GeneratorFixHelper`, `GeneratorUpdateHelper`, `CorruptedHologram`, `EventManager`, `SellManager`).
- **Low-coupling clean interfaces**: `HologramProvider` and `SellMultiplierProvider` cleanly decouple optional implementations.
- **Unused constructor dependency**: `SellManager` receives `EventManager` and never reads it (`SellManager.java:38`). `FixInventory` stores unused `userManager` and `generatorManager`; `UpgradeInventory` stores unused `generatorManager` and `userManager`.
