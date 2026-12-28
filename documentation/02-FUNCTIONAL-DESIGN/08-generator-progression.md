---
id: FD-GEN-008
title: Generator Progression
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/generators.yml
  - src/main/java/com/muhammaddaffa/nextgens/generators/Generator.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/GeneratorTask.java
related_documents:
  - 05-generator-types.md
  - ../05-GAME-DESIGN/02-progression-system.md
  - ../05-GAME-DESIGN/08-progression-curves.md
---

# Generator Progression

Generator progression is a **singly linked list** formed by each `Generator`'s `nextTier` (`upgrade.next-generator`) field:

```mermaid
flowchart LR
    T1["wheat (T1)"] --> T2["melon (T2)"] --> T3["pumpkin (T3)"] --> T4["coal (T4)"] --> T5["... (T5–T22)"] --> T23["netherite (T23)"] --> T24["anchor (T24, end)"]
    E1["snow_generator\n(elemental pack, standalone)"]
    E2["earth_generator\n(elemental pack, standalone)"]
    O1["omega_generator\n(orion pack, standalone)"]
    O2["space_generator\n(orion pack, standalone)"]
```

- **No branching or downgrading**: Each generator points to at most one `nextTier` (string `"null"` or missing sets `nextTier = null`).
- **Event-driven temporary progression**: During a `GENERATOR_UPGRADE` global event, `GeneratorTask` walks `nextTier()` up to `event.getTierUpgrade()` times (stopping gracefully if a tier has `nextTier == null`) without changing the placed generator block or persisted ID.
- **No cyclic-graph guard**: `GeneratorTask` stops after `tierUpgrade` iterations (safe), and no code walks `nextTier()` unboundedly — however, admins could still configure loops (`A -> B -> A`) if desired.
- **Standalone pack tiers**: `snow_generator`, `earth_generator`, `omega_generator`, and `space_generator` are not reachable via upgrades from `anchor_generator` and are not listed in default `shop.yml`; they can only be obtained via `/gens give` or custom shop entries.
