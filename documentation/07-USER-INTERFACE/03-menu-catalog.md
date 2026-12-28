---
id: UI-003
title: Complete Menu Catalog
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/gui/ShopInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/UpgradeInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/UpgradeGensInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/FixInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/ViewInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/PlayerSettingsInventory.java
related_documents:
  - 04-inventory-interactions.md
  - ../08-CONFIGURATION/06-menus-configuration.md
---

# Complete Menu Catalog (6 Menus)

| Menu Class | Config File | Default Size / Title | Trigger | Pagination | Key Placeholders |
|---|---|---|---|---|---|
| `ShopInventory` | `shop.yml` | `54` / `"&8Generator Shop"` | `/genshop [player]` | Custom `paginationMap` (2 pages) | `{player}` (cmds), `{gen}`, `{cost}` (msgs) |
| `UpgradeInventory` | `gui/upgrade_gui.yml` | `27` / `"Upgrade Menu"` | `SHIFT_RIGHT` uncorrupted gen (`upgrade-gui: true`) | None | `{current}`, `{speed}`, `{corruption}`, `{repair}`, `{next}`, `{next_speed}`, `{next_corruption}`, `{next_repair}`, `{cost}`, `{balance}` |
| `UpgradeGensInventory` | `gui/upgrade_gens_gui.yml` | `45` / `"Upgrade Generators"` | `/upgradegens` | `Pagination<MergedGenerator>` | `{amount}`, `{amount_short}`, `{cost}`, `{cost_short}`, `{total_cost}`, `{total_cost_short}`, `{upgraded}`, `{total}` |
| `FixInventory` | `gui/corrupt_gui.yml` | `27` / `"Corrupt Menu"` | `SHIFT_RIGHT` broken gen (`corruption.gui-fix: true`) | None | `{current}`, `{speed}`, `{cost}`, `{balance}` |
| `ViewInventory` | `gui/view_gui.yml` | `36` / `"Generator List ({player})"` | `/gens view [player]` | `Pagination<ActiveGenerator>` | `{player}` (title/cmds), `{x}`, `{y}`, `{z}`, `{world}` |
| `PlayerSettingsInventory` | `gui/settings_gui.yml` | `27` / `"Player Settings"` | `/genssettings` | None | `{status_cashback}`, `{status_inventory_autosell}`, `{status_gens_autosell}` |
