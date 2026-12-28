---
id: FD-QST-017
title: Quests and Missions
status: not_implemented
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references: []
related_documents:
  - 21-feature-limitations.md
---

# Quests and Missions

> [!IMPORTANT]
> Status: **`NOT IMPLEMENTED`**.

No quest engine, mission definitions, objective trackers, NPC hooks, quest GUIs, or quest configuration files exist anywhere in `src/main/java` or `src/main/resources`.

*(If a server requires quests/missions based on NextGens activity, integrators can listen to custom Bukkit events such as `GeneratorPlaceEvent`, `GeneratorUpgradeEvent`, `GeneratorGenerateItemEvent`, and `SellEvent` — see [`../06-API-INTEGRATIONS/03-events-reference.md`](../06-API-INTEGRATIONS/03-events-reference.md) — or read `%nextgens_statistics_*%` placeholders via PlaceholderAPI.)*
