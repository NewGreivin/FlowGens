---
id: ARCH-001
title: Architecture Overview
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - pom.xml
  - src/main/resources/plugin.yml
related_documents:
  - 02-technology-stack.md
  - 03-system-components.md
  - 14-lifecycle-management.md
  - ../14-TECHNICAL-REFERENCE/09-architecture-diagrams.md
---

# Architecture Overview

NextGens follows a **layered, manager-centric monolithic Bukkit plugin architecture** with **manual constructor dependency injection** anchored in `NextGens` (`JavaPlugin`). There is no DI framework (no Guice/Spring) and no multi-module Maven layout — all 114 Java classes reside in a single Maven artifact shaded with `MDLib`, `HikariCP`, and `bStats`.

## System Context Diagram

```mermaid
flowchart LR
    Player["Minecraft Players"] -->|Commands / Block Clicks / GUIs| Server["Spigot / Paper / Folia Server"]
    Admin["Server Administrators"] -->|Admin Commands / YAML| Server
    Dev["Addon Developers"] -->|GeneratorAPI & Bukkit Events| NextGens["NextGens Plugin"]
    Server <--> NextGens
    NextGens <-->|Economy| Vault["Vault Economy"]
    NextGens <-->|Placeholders| PAPI["PlaceholderAPI"]
    NextGens <-->|Holograms| Holo["DecentHolograms / FancyHolograms /\nHolographicDisplays"]
    NextGens <-->|Islands & Protections| Ext["SSB2 / BentoBox / LWC /\nBolt / AdvancedChests"]
    NextGens <-->|Prices / Sellwands| Shop["ShopGUIPlus / WildTools /\nDeluxeSellwands"]
    NextGens <-->|SQL (JDBC)| DB[("SQLite / MySQL")]
    NextGens -->|HTTPS POST JSON| Discord["Discord Webhook API"]
    NextGens -->|Telemetry / Checks| Net["bStats (19417) & Spigot API (111857)"]
```

## Architectural Layers

1. **Bootstrap & Composition Root** (`NextGens`): Instantiates managers in field initializers, injects dependencies via constructors, orchestrates staged async startup, and flushes state on disable.
2. **Presentation & Entry Layer** (`commands.*`, `gui.*`, `generators.listeners.*`, `sell.listeners.*`, `sellwand.listeners.*`, `database.listeners.*`, `refund.listeners.*`, `hooks.*`): Translates Bukkit events, commands, and menu clicks into service/manager calls.
3. **Application / Service Layer** (`GeneratorManager`, `EventManager`, `SellManager`, `SellwandManager`, `AutosellManager`, `WorthManager`, `UserManager`, `RefundManager`, `HologramManager`, `GeneratorFixHelper`, `GeneratorUpdateHelper`, `GeneratorActionHelper`, `SellDataCalculator`).
4. **Domain / Model Layer** (`Generator`, `ActiveGenerator`, `Drop`, `Event`, `User`, `SellData`, `SellwandData`, `WorldBoostSettings`, `ChunkCoord`, `InteractAction`, `GensRequirement`).
5. **Infrastructure & Integration Layer** (`DatabaseManager`, `UserRepository`, `WorldBoostCache`, `HologramProvider` impls, `DiscordExecute`, `DiscordWebHook`, `GensExpansion`, `Utils`, `Settings`, `MDLib`).
6. **Public Contract Layer** (`GeneratorAPI`, `api.events.*`, `SellMultiplierProvider`, `HologramProvider`).
