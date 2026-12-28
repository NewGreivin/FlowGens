---
id: API-EVT-001
title: Custom Events Reference
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/api/events/PlayerCashbackEvent.java
  - src/main/java/com/muhammaddaffa/nextgens/api/events/generators/GeneratorEvent.java
  - src/main/java/com/muhammaddaffa/nextgens/api/events/generators/GeneratorLoadEvent.java
  - src/main/java/com/muhammaddaffa/nextgens/api/events/generators/GeneratorPlaceEvent.java
  - src/main/java/com/muhammaddaffa/nextgens/api/events/generators/GeneratorBreakEvent.java
  - src/main/java/com/muhammaddaffa/nextgens/api/events/generators/GeneratorUpgradeEvent.java
  - src/main/java/com/muhammaddaffa/nextgens/api/events/generators/GeneratorCorruptedEvent.java
  - src/main/java/com/muhammaddaffa/nextgens/api/events/generators/GeneratorGenerateItemEvent.java
  - src/main/java/com/muhammaddaffa/nextgens/api/events/sell/SellEvent.java
  - src/main/java/com/muhammaddaffa/nextgens/api/events/sell/SellCommandUseEvent.java
  - src/main/java/com/muhammaddaffa/nextgens/api/events/sell/SellwandUseEvent.java
related_documents:
  - 04-api-reference.md
  - ../14-TECHNICAL-REFERENCE/04-event-catalog.md
---

# Custom Bukkit Events Reference (11 Classes)

All custom events live under `com.muhammaddaffa.nextgens.api.events` and implement `org.bukkit.event.Cancellable`.

| Event Class | Superclass | Extra Fields / Mutators | Fired By | Cancellable Effect |
|---|---|---|---|---|
| `GeneratorEvent` | `Event` | `getGenerator()` | *(base class)* | Base class |
| `GeneratorLoadEvent` | `GeneratorEvent` | *(none)* | `GeneratorManager#loadGenerators()` | **Cancellation ignored** — loaded anyway |
| `GeneratorPlaceEvent` | `GeneratorEvent` | `getPlayer()` | `GeneratorPlaceListener` | Cancels placement |
| `GeneratorBreakEvent` | `GeneratorEvent` | `getPlayer()` | `GeneratorBreakListener` | Cancels pickup/break |
| `GeneratorUpgradeEvent` | `GeneratorEvent` | `getPlayer()`, `getNextGenerator()` | `GeneratorUpdateHelper` | Cancels upgrade & withdrawal |
| `GeneratorCorruptedEvent` | `GeneratorEvent` | `getActiveGenerator()` | `CorruptionTask` (inside `sync()`) | Prevents corruption |
| `GeneratorGenerateItemEvent` | `GeneratorEvent` | `getActiveGenerator()`, `getDrop()`/`setDrop()`, `getDropAmount()`/`setDropAmount()`, `isDropItem()`/`setDropItem()`, `getOwner()`, `getTimer()`/`setTimer()` | `GeneratorTask` (inside `region()`) | Skips drop, resets timer to `0` |
| `SellEvent` | `Event` | `getPlayer()`, `getUser()`, `@Nullable getBlock()`, `getSellData()`/`setSellData()`, `getMultiplier()`/`setMultiplier()` | *(base class)* | Base class |
| `SellCommandUseEvent` | `SellEvent` | *(none)* | `SellManager#sellInventories()` (`sellwand == null`) | Cancels sale (used for `/sell`, hand-sell, inv autosell) |
| `SellwandUseEvent` | `SellEvent` | *(none)* | `SellManager#sellInventories()` (`sellwand != null`) | Cancels sellwand sale |
| `PlayerCashbackEvent` | `Event` | `getPlayer()`, `getUser()`, `getPercentage()`/`setPercentage()` | `Utils#performCashback()` | Cancels cashback deposit *(message still shows old percentage if mutated!)* |

*(Note: `SellEvent#setMultiplier()` mutates `SellData#multiplier` only — it does **not** recalculate `SellData#totalValue`! Plugins must replace `SellData` via `setSellData()` to alter payout.)*
