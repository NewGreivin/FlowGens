---
id: MOD-GEN-001
title: Generator System
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/Generator.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/ActiveGenerator.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/Drop.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/managers/GeneratorManager.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorPlaceListener.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorBreakListener.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorPreventionListener.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/GeneratorTask.java
related_documents:
  - 05-generator-types.md
  - 06-generator-management.md
  - 07-generator-upgrades.md
  - 09-resource-production.md
---

# Module: Generator System (`MOD-GEN-001`)

## A. Identification
- **Module ID**: `MOD-GEN-001` | **Status**: `VERIFIED` | **Requirements**: `FR-001`–`FR-008`, `FR-012`

## B. Purpose
Provides the core entity, registry, persistence linkage, world protection, and timed production loop for block-based resource generators.

## C. Functional Behavior
- **Registration**: Loads all sections in `generators.yml` and every file inside `plugins/NextGens/generators/` (auto-seeding `elemental_generators.yml` and `orion_generators.yml` if the directory does not exist). Each definition fires `GeneratorLoadEvent`.
- **Identification**: Generator items carry `PersistentDataType.STRING` under `NextGens.generator_id` (`nextgens_generator_id`). Placed generators are indexed by serialized location (`LocationUtils.serialize(loc)` → `x;y;z;yaw;pitch;world`).
- **Placement**: `GeneratorPlaceListener` checks max slots, `place-permission`, `blacklisted-worlds`, `generator-place-distance`, and `place-requirements`, fires `GeneratorPlaceEvent`, registers the `ActiveGenerator`, queues DB save, and triggers visual actions/particles.
- **Protection**: `GeneratorPreventionListener` cancels bucket empty, water flow (not lava!), block physics, falling block entity change, leaf decay, block fade, grindstones, crafting (per `disable-crafting.type`), non-plugin block break, explosions (if `anti-explosion: true`), drop placement (if `disable-drop-place: true`), piston extend/retract, and sponge absorption. `GeneratorSlimefunPreventionListener` is registered when `Slimefun` is enabled (`NextGens.java:267`, typo fixed in `1.3.7`).
- **Removal/Pickup**: `GeneratorBreakListener` operates in either click mode (`animation-break: false`) or break mode (`animation-break: true`). Owners, trusted members, or `nextgens.break.others` can pick up uncorrupted generators. Enforces 1,500 ms cooldown via `GeneratorDupeFixListener`.

## D. Business Logic & Validation
- `GeneratorManager#loadGenerators()` reads `interval` via `section.getInt("interval")` even though `Generator.interval()` is `double` (fractional intervals truncated).
- `GeneratorManager#refreshActiveGenerator()` updates live `ActiveGenerator` definitions by ID after reload; if an ID was deleted, `fixGenerator()` assigns the first generator matching the block's `Material`!
- `isTooCloseToOtherGenerators()` runs an O(N) linear scan over all active generators using `Location#distance()` and truncated `getInt("generator-place-distance.distance")`.
- On `EntityExplodeEvent`/`BlockExplodeEvent` with `anti-explosion: false`, `unregisterGenerator()` deletes generators from DB. *(Bug: runs at `EventPriority.MONITOR` without `ignoreCancelled = true`!)*

## E. Technical Implementation
| Class | Role |
|---|---|
| `Generator` (record) | Immutable template: `id`, `displayName`, `interval`, `item`, `drops`, `nextTier`, `cost`, `corrupted`, `fixCost`, `corruptChance`, `onlineOnly`, `placeRequirements`, `upgradeRequirements`. |
| `ActiveGenerator` | Live placed instance: `owner`, `location`, `generator`, `timer`, `corrupted`. |
| `Drop` (record) | Weighted drop entry: `id`, `chance`, `item`, `dropValue`, `commands`. |
| `InteractAction` (enum) | `LEFT`, `SHIFT_LEFT`, `RIGHT`, `SHIFT_RIGHT` parser. |
| `GeneratorManager` | Thread-safe registries (`generatorMap`, `activeGenerators`, `generatorsByChunk`, `generatorCount`, `loadingChunks`). |
| `GeneratorTask` | 5-tick async loop advancing timers and dispatching region tasks to spawn drops/autosell. |
| `GeneratorPlaceListener`, `GeneratorBreakListener`, `GeneratorDupeFixListener`, `GeneratorPreventionListener`, `GeneratorSlimefunPreventionListener`, `GeneratorUpgradeListener`, `GeneratorWorldDropMultiplier`, `PlayerJoinListener` | Event handlers. |
| `GeneratorActionHelper`, `GeneratorFixHelper`, `GeneratorUpdateHelper`, `GeneratorParticle` | Shared concurrency, economy, repair, upgrade, and particle helpers. |

## F. Data Management
- In-memory: `ConcurrentHashMap` keyed by lowercased/raw ID (`generatorMap`), serialized location (`activeGenerators`), `ChunkCoord` (`generatorsByChunk`), and owner `UUID` (`generatorCount`).
- Persistent: `nextgens_generator` table (`owner`, `location`, `generator_id`, `timer`, `is_corrupted`). Loaded lazily per chunk via `GeneratorLoadChunkListener`.

## G. Configuration
See [`../08-CONFIGURATION/04-generators-configuration.md`](../08-CONFIGURATION/04-generators-configuration.md). Key global options in `config.yml`: `place-permission`, `online-only`, `anti-explosion`, `disable-drop-place`, `interaction.*`, `drop-on-break`, `animation-break`, `force-update-blocks`, `disable-crafting.*`, `generator-place-distance.*`, `blacklisted-worlds`, `generator-place-options.*`, `generator-break-options.*`, `generator-upgrade-options.*`, `first-join-generator.*`.

## H. Integrations & Events
- **Consumed**: `BlockPlaceEvent`, `BlockBreakEvent`, `PlayerInteractEvent`, `PlayerJoinEvent`, 11 prevention events, `ExplosiveToolBreakBlocksEvent` (Slimefun).
- **Emitted**: `GeneratorLoadEvent`, `GeneratorPlaceEvent`, `GeneratorBreakEvent`, `GeneratorUpgradeEvent`, `GeneratorCorruptedEvent`, `GeneratorGenerateItemEvent`.

## I. Security & Performance Notes
- **Bugs/Risks**: Async `spawnParticle` calls (`GeneratorPlaceListener`, `GeneratorBreakListener`, `GeneratorFixHelper`, `GeneratorUpdateHelper`); `GeneratorDupeFixListener#delayMap` memory leak (`HashMap`, never evicted); `GeneratorPreventionListener` mutates explosions at `MONITOR` without `ignoreCancelled = true`; `SpongeAbsorbEvent` checks sponge block instead of absorbed blocks; `onWaterFlow` ignores lava. *(Corrupted break ghost generator fixed in `1.3.7`: `GeneratorBreakListener` now cancels both `BlockBreakEvent` and `PlayerInteractEvent` when `active.isCorrupted()`.)*
- **Performance**: `registerGenerator` calls `dbm.saveGenerator` inside `synchronized(this)`; `loadActiveGenerator` builds unbounded SQL `IN (?,?,...)` (can hit SQLite 999-param limit in mega-stacked chunks).

## J. Testing & Limitations
- No in-repo tests. See `TC-GEN-001`–`TC-GEN-009` in [`../10-TESTING-QA/09-test-cases.md`](../10-TESTING-QA/09-test-cases.md).
- `loadGenerators()` does not filter `directory.listFiles()` to `.yml` files and risks `StackOverflowError` if `mkdirs()` fails.
