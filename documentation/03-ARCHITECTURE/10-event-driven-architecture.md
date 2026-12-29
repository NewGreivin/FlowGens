---
id: ARCH-010
title: Event-Driven Architecture
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/java/com/muhammaddaffa/nextgens/api/events/generators/GeneratorEvent.java
  - src/main/java/com/muhammaddaffa/nextgens/api/events/sell/SellEvent.java
related_documents:
  - ../06-API-INTEGRATIONS/03-events-reference.md
  - ../14-TECHNICAL-REFERENCE/04-event-catalog.md
---

# Event-Driven Architecture

NextGens both **consumes** Bukkit/third-party events (14 listener classes) and **emits** 10 concrete custom cancellable events (plus base classes `GeneratorEvent` and `SellEvent` — 11 event classes in total under `api.events.*`).

## Registered Listener Classes (`NextGens#listeners()`, `#hooks()`)

| Listener | Registered Condition | Key Events | Priority Notes |
|---|---|---|---|
| `GeneratorBreakListener` | Always | `BlockBreakEvent`, `PlayerInteractEvent` | `HIGHEST`, `ignoreCancelled=true` |
| `GeneratorPlaceListener` | Always | `BlockPlaceEvent` | `HIGHEST`, `ignoreCancelled=true` |
| `GeneratorPreventionListener` | Always | 13 world/inventory events | **`MONITOR` mutation bug** on explosions; `HIGHEST` conflict on `BlockBreakEvent` |
| `GeneratorUpgradeListener` | Always | `PlayerInteractEvent` | `HIGHEST`, `ignoreCancelled = true` *(fixed in `1.3.7`)* |
| `GeneratorLoadChunkListener` | Always | `ChunkLoadEvent`, `PlayerMoveEvent` | `MONITOR` |
| `GeneratorDupeFixListener` | Always | `GeneratorBreakEvent` | `HIGHEST`, `ignoreCancelled=true` |
| `PlayerJoinListener` | Always | `PlayerJoinEvent` | **`MONITOR`** (modifies inventory/runs cmds) |
| `SellwandListener` | Always | `PlayerInteractEvent`, `PlayerItemDamageEvent` | `HIGHEST` |
| `HandSellListener` | Always | `PlayerInteractEvent` | `HIGHEST`, `ignoreCancelled=true` (skips air click?) |
| `RefundListener` | Always | `PlayerJoinEvent` | Default (`NORMAL`) |
| `GeneratorWorldDropMultiplier` | Always | `GeneratorGenerateItemEvent` | Default (`NORMAL`) |
| `SSB2Listener` | `SuperiorSkyblock2` present | 4 island events (`MONITOR`) + `BlockStackEvent` (`HIGHEST`, `ignoreCancelled=true`) | Island-scoped async removal (`isInside`) *(Fixed in `1.3.7`)* |
| `BentoListener` | `BentoBox` present | 3 island/team events (`HIGHEST`, `ignoreCancelled=true`) | Island-scoped async removal (`inIslandSpace`); `TeamJoinEvent` wipe removed *(Fixed in `1.3.7`)* |
| `GeneratorSlimefunPreventionListener` | `"Slimefun"` enabled *(Fixed in `1.3.7`)* | `ExplosiveToolBreakBlocksEvent` | Registered when Slimefun is enabled |

## Event Publication Points
- `GeneratorLoadEvent`: `GeneratorManager#loadGenerators()`
- `GeneratorPlaceEvent`: `GeneratorPlaceListener#generatorPlace()`
- `GeneratorBreakEvent`: `GeneratorBreakListener#handleGeneratorBreak()`
- `GeneratorUpgradeEvent`: `GeneratorUpdateHelper#upgradeGenerator()`
- `GeneratorCorruptedEvent`: `CorruptionTask#corruptGenerators()` (inside `sync()`)
- `GeneratorGenerateItemEvent`: `GeneratorTask#run()` (inside `region()`)
- `SellCommandUseEvent` / `SellwandUseEvent`: `SellManager#sellInventories()`
- `PlayerCashbackEvent`: `Utils#performCashback()`
