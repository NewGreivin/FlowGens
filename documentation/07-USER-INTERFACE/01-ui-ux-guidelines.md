---
id: UI-001
title: UI/UX Guidelines (Observed Patterns)
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/gui/corrupt_gui.yml
  - src/main/resources/gui/settings_gui.yml
  - src/main/resources/gui/upgrade_gens_gui.yml
  - src/main/resources/gui/upgrade_gui.yml
  - src/main/resources/gui/view_gui.yml
  - src/main/resources/shop.yml
related_documents:
  - 02-menu-architecture.md
  - 03-menu-catalog.md
---

# UI/UX Guidelines (Observed Patterns)

Derived from the 6 bundled YAML menus (`VERIFIED`):
- **Color Formatting**: Legacy `&` codes combined with hex colors (`#RRGGBB`, e.g., `#D8A073&lWheat Generator`), parsed via MDLib's `Common.color` / `ItemBuilder`.
- **Visual Confirmation Split**: `UpgradeInventory` and `FixInventory` use a 27-slot symmetric confirm/cancel pane layout: red cancel glass on the left (`[0..3, 9..12, 18..22]`), generator display in the center (`[13]`), lime confirm glass on the right (`[4..8, 14..17, 23..26]`).
- **Framing & Navigation**: Larger menus (`shop.yml` 54 slots, `upgrade_gens_gui.yml` 45 slots, `view_gui.yml` 36 slots) surround active item grids with stained glass pane fillers and place `Previous Page` / `Next Page` buttons along the bottom or side borders.
- **Affordability Feedback**: Display items switch between `display-enough-money` (`&a> Click to ... <`) and `display-no-money` (`&c> You cannot afford <`), accompanied by `Utils.bassSound(player)` on failed clicks.
- **Action Hints**: Lore lines consistently explain interaction inputs (`> Click to purchase <`, `Left Click: Upgrade one`, `Right Click: Upgrade all`, `(Shift + Right Click)`).
