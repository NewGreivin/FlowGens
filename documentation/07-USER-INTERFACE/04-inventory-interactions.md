---
id: UI-004
title: Inventory Interactions
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/gui/ShopInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/UpgradeGensInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/ViewInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/PlayerSettingsInventory.java
related_documents:
  - 03-menu-catalog.md
---

# Inventory Interactions

| Menu | Element | Click Type | Action |
|---|---|---|---|
| `ShopInventory` | `GENERATOR` item | Any | Checks balance → withdraws → `RefundManager` → optional close |
| `ShopInventory` | `NEXT_PAGE` / `PREVIOUS_PAGE` | Any | Switches page if key exists in `paginationMap` |
| `ShopInventory` | `CLOSE` | Any | Closes menu |
| `ShopInventory` | Any other type (`DUMMY`) | Any | Executes `commands` as console sender! |
| `UpgradeInventory` | Display (affordable) / Confirm | Any | Calls `GeneratorUpdateHelper#upgradeGenerator()` & closes |
| `UpgradeInventory` | Display (unaffordable) | Any | Sends `messages.not-enough-money` + bass sound & closes |
| `UpgradeInventory` | Cancel | Any | Closes menu |
| `UpgradeGensInventory` | Merged generator | `LEFT` | Upgrades 1 generator silently & refreshes |
| `UpgradeGensInventory` | Merged generator | `RIGHT` | Starts animated `UpgradeTask` batch |
| `UpgradeGensInventory` | `NEXT_PAGE` / `PREVIOUS_PAGE` | Any | Changes page *(does NOT cancel active `UpgradeTask`!)* |
| `FixInventory` | Display (affordable) / Confirm | Any | Calls `GeneratorFixHelper#fixGenerator()` & closes |
| `FixInventory` | Display (unaffordable) | Any | Sends `messages.not-enough-money` + bass sound & closes |
| `FixInventory` | Cancel | Any | Closes menu |
| `ViewInventory` | Generator slot | Any *(lore says Left-Click)* | Checks `pickup-own`/`pickup-others` → unregisters → sets `AIR` → `RefundManager` |
| `ViewInventory` | Extra items (`next_page`, `previous_page`, `dummy`) | Any | Runs `commands` as console, then paginates if applicable |
| `PlayerSettingsInventory` | `toggle_cashback` / `toggle_*_autosell` | Any | Flips toggle *(not saved to DB!)* + click/villager-no sound |
