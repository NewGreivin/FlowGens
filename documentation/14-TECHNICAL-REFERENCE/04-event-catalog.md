---
id: REF-004
title: Complete Event Catalog (Consumed & Emitted)
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - ../06-API-INTEGRATIONS/03-events-reference.md
  - ../03-ARCHITECTURE/10-event-driven-architecture.md
---

# Complete Event Catalog

## Emitted Custom Events (10 Concrete + 2 Base — 11 Classes)
`GeneratorEvent` (base), `GeneratorLoadEvent`, `GeneratorPlaceEvent`, `GeneratorBreakEvent`, `GeneratorUpgradeEvent`, `GeneratorCorruptedEvent`, `GeneratorGenerateItemEvent`, `SellEvent` (base), `SellCommandUseEvent`, `SellwandUseEvent`, `PlayerCashbackEvent`. *(Details in [`../06-API-INTEGRATIONS/03-events-reference.md`](../06-API-INTEGRATIONS/03-events-reference.md).)*

## Consumed Events

| Event | Listener Class | Priority | `ignoreCancelled` |
|---|---|---|---|
| `BlockPlaceEvent` | `GeneratorPlaceListener`, `GeneratorPreventionListener` | `HIGHEST`, `HIGHEST` | `true`, `false` |
| `BlockBreakEvent` | `GeneratorBreakListener`, `GeneratorPreventionListener` | `HIGHEST`, `HIGHEST` | `true`, `true` |
| `PlayerInteractEvent` | `GeneratorBreakListener`, `GeneratorUpgradeListener`, `HandSellListener`, `SellwandListener` | `HIGHEST`, `MONITOR`, `HIGHEST`, `HIGHEST` | `true`, `false`, `true`, `true` |
| `PlayerJoinEvent` | `PlayerJoinListener`, `RefundListener` | `MONITOR`, `NORMAL` | `false`, `false` |
| `ChunkLoadEvent` / `PlayerMoveEvent` | `GeneratorLoadChunkListener` | `MONITOR` | `false` |
| `EntityExplodeEvent` / `BlockExplodeEvent` | `GeneratorPreventionListener` | `MONITOR` | `false` |
| `BlockPistonExtendEvent` / `BlockPistonRetractEvent` | `GeneratorPreventionListener` | `HIGHEST` | `false` |
| `SpongeAbsorbEvent` | `GeneratorPreventionListener` | `HIGHEST` | `false` |
| `CraftItemEvent` | `GeneratorPreventionListener` | `HIGHEST` | `true` |
| `PrepareGrindstoneEvent` | `GeneratorPreventionListener` | `NORMAL` | `true` |
| `PlayerBucketEmptyEvent` / `BlockFromToEvent` / `BlockPhysicsEvent` / `EntityChangeBlockEvent` / `LeavesDecayEvent` / `BlockFadeEvent` | `GeneratorPreventionListener` | `NORMAL` | `false` |
| `PlayerItemDamageEvent` | `SellwandListener` | `HIGHEST` | `false` |
| `GeneratorBreakEvent` | `GeneratorDupeFixListener` | `HIGHEST` | `true` |
| `GeneratorGenerateItemEvent` | `GeneratorWorldDropMultiplier` | `NORMAL` | `false` |
| `ExplosiveToolBreakBlocksEvent` *(Slimefun)* | `GeneratorSlimefunPreventionListener` *(dead typo!)* | `NORMAL` | `false` |
| `IslandPreclearEvent`, `TeamKickEvent`, `TeamJoinEvent`, `TeamLeaveEvent` *(BentoBox)* | `BentoListener` | `HIGHEST` | `true` |
| `IslandDisbandEvent`, `IslandKickEvent`, `IslandQuitEvent`, `IslandBanEvent`, `BlockStackEvent` *(SSB2)* | `SSB2Listener` | `MONITOR` | `true` (except `BlockStackEvent`: `false`) |
