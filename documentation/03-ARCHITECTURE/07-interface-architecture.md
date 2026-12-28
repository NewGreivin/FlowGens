---
id: ARCH-007
title: Interface Architecture
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/hologram/HologramProvider.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/multipliers/SellMultiplierProvider.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
related_documents:
  - 06-class-architecture.md
  - ../06-API-INTEGRATIONS/06-hooks-and-extensions.md
---

# Interface Architecture

NextGens defines **2 top-level extension interfaces** and **1 nested functional interface**:

| Interface | Package | Methods | Implementations |
|---|---|---|---|
| `HologramProvider` | `hologram` | `id()`, `pluginName()`, `default isAvailable()`, `spawn(name, loc, lines)`, `destroy(name, loc)` | `DecentHologramsProvider`, `FancyHologramProvider`, `HolographicDisplaysProvider` |
| `SellMultiplierProvider` | `sell.multipliers` | `getMultiplier(Player, User, SellwandData)` | `EventSellMultiplierProvider`, `PermissionSellMultiplierProvider`, `SellwandSellMultiplierProvider`, `UserSellMultiplierProvider`, `WorldSellMultiplierProvider` |
| `DatabaseManager.QueryConsumer<T>` | `database` | `accept(T value) throws SQLException` | Lambda callbacks in `GeneratorManager` |

All event listeners implement Bukkit's `org.bukkit.event.Listener`; all custom events implement `org.bukkit.event.Cancellable` (via `GeneratorEvent`, `SellEvent`, or `PlayerCashbackEvent`); `Event` implements `Cloneable`; `GensRunnable` implements `Runnable`.
