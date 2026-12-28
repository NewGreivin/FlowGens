---
id: ARCH-006
title: Class Architecture
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/Generator.java
  - src/main/java/com/muhammaddaffa/nextgens/api/events/generators/GeneratorEvent.java
  - src/main/java/com/muhammaddaffa/nextgens/api/events/sell/SellEvent.java
  - src/main/java/com/muhammaddaffa/nextgens/requirements/GensRequirement.java
  - src/main/java/com/muhammaddaffa/nextgens/utils/GensRunnable.java
related_documents:
  - 07-interface-architecture.md
  - ../14-TECHNICAL-REFERENCE/01-complete-class-index.md
---

# Class Architecture

## Primary Inheritance Hierarchies

```mermaid
classDiagram
    class Event["org.bukkit.event.Event"]
    class GeneratorEvent {
        -Generator generator
        +getGenerator() Generator
    }
    Event <|-- GeneratorEvent
    GeneratorEvent <|-- GeneratorLoadEvent
    GeneratorEvent <|-- GeneratorPlaceEvent
    GeneratorEvent <|-- GeneratorBreakEvent
    GeneratorEvent <|-- GeneratorUpgradeEvent
    GeneratorEvent <|-- GeneratorCorruptedEvent
    GeneratorEvent <|-- GeneratorGenerateItemEvent

    class SellEvent {
        -Player player
        -User user
        -Block block
        -SellData sellData
    }
    Event <|-- SellEvent
    SellEvent <|-- SellCommandUseEvent
    SellEvent <|-- SellwandUseEvent
    Event <|-- PlayerCashbackEvent

    class GensRequirement {
        <<abstract>>
        +getId()* String
        +getMessage()* String
        +isSuccessful(Player)* boolean
    }
    GensRequirement <|-- PermissionRequirement
    GensRequirement <|-- PlaceholderRequirement

    class GensRunnable {
        <<abstract>>
        -HandleTask handleTask
        +runTaskTimer()
        +runTaskTimerAsynchronously()
        +cancel()
    }
    GensRunnable <|-- GeneratorTask
    GensRunnable <|-- CorruptionTask
    GensRunnable <|-- NotifyTask
```

## Java 21 Idioms Used
- **Records (`15`)**: Immutable value types (`ChunkCoord`, `Drop`, `Generator`, `PlayableSound`) and concise listener/manager holders (`AutosellManager`, `GeneratorLoadChunkListener`, `GeneratorBreakListener`, `GeneratorPlaceListener`, `GeneratorPreventionListener`, `GeneratorSlimefunPreventionListener`, `GeneratorUpgradeListener`, `PlayerJoinListener`, `BentoListener`, `SSB2Listener`, `HandSellListener`).
- **MDLib Base Classes**: Commands extend `RoutedCommand`; GUIs extend `FastInv`; PlaceholderAPI expansion extends `PlaceholderExpansion`.
- **Static Utility/Helper Classes**: `Utils`, `Settings`, `VisualAction`, `WorldBoostCache`, `SellDataCalculator`, `Autosell`, `GeneratorActionHelper`, `GeneratorFixHelper`, `GeneratorUpdateHelper`, `GeneratorParticle`, `DiscordExecute`.
