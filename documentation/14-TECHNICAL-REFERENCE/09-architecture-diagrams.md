---
id: REF-009
title: Architecture & Interaction Sequence Diagrams
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellManager.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/helpers/GeneratorUpdateHelper.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
related_documents:
  - ../03-ARCHITECTURE/01-architecture-overview.md
  - ../03-ARCHITECTURE/14-lifecycle-management.md
---

# Key Interaction Sequence Diagrams

*(See [`../03-ARCHITECTURE/`](../03-ARCHITECTURE/01-architecture-overview.md) for System Context, Component, Package, Class, Module Dependency, Initialization Sequence, and Gameplay Data Flow diagrams, and [`../04-DATABASE/03-entities-and-relationships.md`](../04-DATABASE/03-entities-and-relationships.md) for the ER diagram.)*

## 1. Upgrade Generator Transaction Sequence

```mermaid
sequenceDiagram
    participant P as Player
    participant L as GeneratorUpgradeListener
    participant U as GeneratorUpdateHelper
    participant A as GeneratorActionHelper
    participant GM as GeneratorManager
    participant V as VaultEconomy

    P->>L: SHIFT_RIGHT block
    L->>U: upgradeGenerator(player, active, gen, next)
    U->>GM: synchronized(generatorManager)
    U->>A: reserve(active)
    U->>U: check current(), hasAccess(), upgradeRequirements
    U->>P: fire GeneratorUpgradeEvent
    U->>A: withdraw(player, cost, currentCheck)
    A->>V: withdraw(player, cost)
    V-->>A: EconomyResponse
    alt State stale after withdraw
        A->>V: deposit(player, cost) (refund)
    end
    U->>GM: registerGenerator(owner, next, block)
    GM-->>U: queued DB save + region block update
    U->>A: release(active)
    U->>P: VisualAction + async particle + performCashback()
```

## 2. Sellwand Container Sale Sequence

```mermaid
sequenceDiagram
    participant P as Player
    participant SL as SellwandListener
    participant SW as SellwandManager
    participant SM as SellManager
    participant SC as SellDataCalculator
    participant V as VaultEconomy

    P->>SL: Right-click container with sellwand
    SL->>SL: hasAccess() (Bolt, LWC, SSB2, BentoBox, AdvancedChests)
    SL->>SW: action(player, wand, block, inventories)
    SW->>SM: performSell(player, sellwandData, block, inventories)
    SM->>SM: lock activeSales + sum GeneratorAPI.getWorth()
    SM->>SC: calculateSellData(player, user, wand, total, items)
    SM->>P: fire SellwandUseEvent
    SM->>SM: verify slots unchanged + clear slots
    SM->>V: deposit(player, finalValue)
    alt Deposit fails/throws
        SM->>SM: restore cleared slots in finally
    else Deposit succeeds
        SM->>SM: update User stats + async saveUser()
        SW->>SW: decrement uses (or break at 0) + update PDC/lore
    end
```

## 3. Pending Refund Queue Sequence

```mermaid
sequenceDiagram
    participant Caller as Command / Shop / Break / Island
    participant RM as RefundManager
    participant YAML as data.yml
    participant P as Player

    Caller->>RM: giveGeneratorItems(player, gen, amount)
    alt Online & owning thread
        RM->>P: Inventory.addItem(stack)
        P-->>RM: leftover count
    end
    opt leftover > 0 or offline
        RM->>YAML: persist items.<uuid>
        RM->>RM: schedule EntityScheduler / sync delivery
    end
    Note over RM,P: Retried on join & every 20 ticks
    RM->>P: addItem remaining stacks
    opt still leftover & >=60s since last reminder
        RM->>P: messages.pending-refund ({generators}, {slots})
    end
```
