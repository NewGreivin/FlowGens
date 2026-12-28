---
id: FD-BST-016
title: Boosters & Events System
status: partially_verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/events/Event.java
  - src/main/java/com/muhammaddaffa/nextgens/events/managers/EventManager.java
  - src/main/java/com/muhammaddaffa/nextgens/cache/WorldBoostCache.java
  - src/main/java/com/muhammaddaffa/nextgens/cache/WorldBoostSettings.java
  - src/main/resources/events.yml
related_documents:
  - 12-economy-system.md
  - ../08-CONFIGURATION/05-economy-configuration.md
---

# Boosters & Global Events System (`MOD-EVT-001`, `MOD-CACHE-001`)

> [!NOTE]
> Consumable personal/global booster **items** and `AxBoosters` integration are **`NOT IMPLEMENTED`** (`AxBoosters` appears only in `plugin.yml` `softdepend` with zero code references).

NextGens implements **three** boost mechanisms:

## 1. Rotating Global Events (`events.yml`, `EventManager`)
Only **one** event runs at a time (`events.wait-time: 900s`). Ticked every 2 ticks (0.1s) asynchronously (`EventManager#startTask()`). State persists to `data.yml` (`events.id`, `events.timer`, `event-wait-time`, `event-index`).

| Event `Type` | Bundled Examples (`events.yml`) | Effect | Key Config Field |
|---|---|---|---|
| `SELL_MULTIPLIER` | `2x_sell` (120s), `1_5x_sell` (180s) | Adds `multiplier` to sell calculator. | `multiplier` (double) |
| `GENERATOR_UPGRADE` | `1x_upgrade` (180s), `2x_upgrade` (60s) | Drops act `tier-amount` tiers higher (capped at end of chain). | `tier-amount` (int) |
| `GENERATOR_SPEED` | `2x_speed` (50%, 180s), `1_5x_speed` (25%, 300s) | Reduces drop interval by `percentage`% (unclamped!). | `percentage` (double) |
| `DROP_MULTIPLIER` | `2x_drop` (180s), `3x_drop` (60s) | Sets `dropAmount = Math.max(1, drop-amount)`. | `drop-amount` (int) |
| `MIXED_UP` | `3m_mixed_up` (180s), `5m_mixed_up` (300s, cmd-only) | Picks random generator definition per drop cycle. | *(none)* |
| `CUSTOM` | *(none)* | Enum value accepted by `Event.createEvent()`, **no built-in effect** (addon hook). | *(none)* |

> [!CAUTION]
> **Critical Bugs in `EventManager`**:
> - `getRandomEvent()` (L43-59) has an **inverted chance check** (`nextDouble(100.0) < event.getChance()` rejects matching events → `chance: 100` always causes `StackOverflowError`!).
> - `getNextEvent()` (L62-84) can recurse infinitely when all events are `only-by-command` or `count == false`, and skips `only-by-command` check on index wrap-around.
> - `load()` (L262-267) mutates the template `Event` in `eventList` instead of cloning it!

## 2. Per-World Boosts (`config.yml` `world-multipliers.*`, `WorldBoostCache`)
Each world may configure `sell-multiplier` (additive sell bonus), `speed-multiplier` (% interval reduction), `drop-multiplier` (additive extra drops), and `whitelist-generator` (applies to speed & drop only, not sell!). *(Note: `toUpperCase()` without `Locale.ROOT`.)*

## 3. Player & Permission Sell Multipliers
Stored on `User#multiplier` (`/gens addmultiplier|removemultiplier|setmultiplier`) and granted via `nextgens.multiplier.sell.<v>`.
