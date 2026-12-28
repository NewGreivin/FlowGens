---
id: CFG-002B
title: Configuration File Catalog
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 03-config-yml.md
  - 04-generators-configuration.md
  - 05-economy-configuration.md
  - 06-menus-configuration.md
  - 07-messages-configuration.md
---

# Complete Configuration File Catalog (16 Resource Files)

| Resource File | Runtime Path | Static Field | Raw Lines | Auto-Updated? | Purpose |
|---|---|---|---|---|---|
| `plugin.yml` | Inside JAR | — | 28 | N/A | Bukkit plugin descriptor (`${project.version}`, `api-version: '1.21'`, `folia-supported: true`). |
| `config.yml` | `plugins/NextGens/config.yml` | `DEFAULT_CONFIG` | 487 | **Yes** *(excl. `sell-options.sound`, `world-multipliers`)* | Core settings, DB, corruption, holograms, commands, sellwand, visuals, world multipliers, messages. |
| `generators.yml` | `plugins/NextGens/generators.yml` | `GENERATORS_CONFIG` | 2,301 | No | 24 core generator tiers (`wheat` → `anchor`). |
| `generators/elemental_generators.yml` | `plugins/NextGens/generators/elemental_generators.yml` | *(scanned)* | 189 | No | 2 standalone gens (`snow_generator`, `earth_generator`). |
| `generators/orion_generators.yml` | `plugins/NextGens/generators/orion_generators.yml` | *(scanned)* | 189 | No | 2 standalone gens (`omega_generator`, `space_generator`). |
| `generators_example.yml` | *(bundled reference only)* | — | 109 | No | Annotated example with `place-requirements` (`PERMISSION`, `PLACEHOLDER`). |
| `events.yml` | `plugins/NextGens/events.yml` | `EVENTS_CONFIG` | 368 | **Yes** *(excl. `events.events`)* | Global event settings, PAPI placeholders, 10 default events. |
| `shop.yml` | `plugins/NextGens/shop.yml` | `SHOP_CONFIG` | 696 | No | 2-page generator shop GUI (24 generators + nav/fillers). |
| `worth.yml` | `plugins/NextGens/worth.yml` | `WORTH_CONFIG` | 16 | No | Material & custom item worth tables. |
| `webhook.yml` | `plugins/NextGens/webhook.yml` | `WEBHOOK_CONFIG` | 17 | No | Discord webhook batching, URL, username, embed templates. |
| `data.yml` | `plugins/NextGens/data.yml` | `DATA_CONFIG` | 1 | No (`# Do not touch!`) | Runtime storage for `items.<uuid>` refunds and `events.*` state. |
| `gui/corrupt_gui.yml` | `plugins/NextGens/gui/corrupt_gui.yml` | `CORRUPT_GUI_CONFIG` | 82 | No | Corruption repair confirmation GUI. |
| `gui/settings_gui.yml` | `plugins/NextGens/gui/settings_gui.yml` | `SETTINGS_GUI_CONFIG` | 54 | No | Player settings toggle GUI. |
| `gui/upgrade_gens_gui.yml` | `plugins/NextGens/gui/upgrade_gens_gui.yml` | `UPGRADE_GENS_GUI_CONFIG` | 60 | No | Bulk upgrade GUI (`/upgradegens`). |
| `gui/upgrade_gui.yml` | `plugins/NextGens/gui/upgrade_gui.yml` | `UPGRADE_GUI_CONFIG` | 117 | No | Single-generator upgrade confirmation GUI. |
| `gui/view_gui.yml` | `plugins/NextGens/gui/view_gui.yml` | `VIEW_GUI_CONFIG` | 43 | No | Placed generator list & pickup GUI (`/gens view`). |
