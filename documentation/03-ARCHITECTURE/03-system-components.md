---
id: ARCH-003
title: System Components
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 01-architecture-overview.md
  - 04-module-architecture.md
---

# System Components

High-level runtime component wiring created in `NextGens.java` lines 83–95:

```mermaid
flowchart TB
    NG["NextGens (JavaPlugin)"]
    DBM["DatabaseManager"]
    EM["EventManager"]
    WM["WorthManager"]
    GM["GeneratorManager"]
    UM["UserManager"]
    UR["UserRepository"]
    SM["SellManager"]
    RM["RefundManager"]
    SWM["SellwandManager"]
    AM["AutosellManager"]
    SMR["SellMultiplierRegistry"]
    HM["HologramManager"]
    API["GeneratorAPI (lazy static)"]

    NG --> DBM & EM & WM & GM & UM & UR & SM & RM & SWM & AM & SMR & HM
    NG -.->|getApi()| API
    GM --> DBM
    UR --> DBM & UM
    SM --> UM & EM
    RM --> GM
    AM --> UM
    API --> GM & RM & UM & WM & SWM & EM
```

## Core Singleton / Field Ownership (`NextGens`)

| Field | Type | Instantiated | Exposed Getter | Notes |
|---|---|---|---|---|
| `instance` | `static NextGens` | `onEnable()` | `getInstance()` | Global singleton access. |
| `api` | `static GeneratorAPI` | Lazy in `getApi()` | `getApi()` | Public facade. |
| `dbm` | `DatabaseManager` | Field init | `getDatabaseManager()` | HikariCP + coalesced generator writer. |
| `eventManager` | `EventManager` | Field init | `getEventManager()` | Global event scheduler/state. |
| `worthManager` | `WorthManager` | Field init | `getWorthManager()` | `worth.yml` price tables. |
| `generatorManager` | `GeneratorManager` | Field init | `getGeneratorManager()` | Definitions, active gens, chunk index. |
| `userManager` | `UserManager` | Field init | `getUserManager()` | In-memory user cache + max slot logic. |
| `userRepository` | `UserRepository` | Field init | `getUserRepository()` | SQL CRUD for `nextgens_user`. |
| `sellManager` | `SellManager` | Field init | `getSellManager()` | Selling pipeline + `activeSales` lock. |
| `refundManager` | `RefundManager` | Field init | `getRefundManager()` | `data.yml` overflow queue. |
| `sellwandManager` | `SellwandManager` | Field init | `getSellwandManager()` | Sellwand PDC factory/updater. |
| `autosellManager` | `AutosellManager` | Field init | *(none)* | Internal 1s inventory autosell timer. |
| `sellMultiplierRegistry` | `SellMultiplierRegistry` | Field init | `getMultiplierRegistry()` | 5 additive multiplier providers. |
| `hologramManager` | `HologramManager` | Field init | `getHologramManager()` | Provider selection & registry. |
| `boltAPI` | `BoltAPI` | `hooks()` | `getBoltAPI()` | Optional `ServicesManager` lookup. |
