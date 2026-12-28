---
id: CFG-006
title: Menus Configuration
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/shop.yml
  - src/main/resources/gui/corrupt_gui.yml
  - src/main/resources/gui/settings_gui.yml
  - src/main/resources/gui/upgrade_gens_gui.yml
  - src/main/resources/gui/upgrade_gui.yml
  - src/main/resources/gui/view_gui.yml
related_documents:
  - ../07-USER-INTERFACE/03-menu-catalog.md
---

# Menus Configuration (`shop.yml` & `gui/*.yml`)

All 6 menu files share `title` (String) and `size` (multiple of 9, 9–54):

| File | Key Sections | Notable Defaults & Issues |
|---|---|---|
| `shop.yml` | `items.<id>.{type, generator, page, cost, slots, commands, ItemBuilder...}` | `size: 54`, 24 generators across pages 1–2; duplicate slot `47` in fillers; `"Coming Soon!"` on page 2 next button. |
| `gui/corrupt_gui.yml` | `display-slots`, `display-enough-money`, `display-no-money`, `confirm-slots`/`confirm-button`, `cancel-slots`/`cancel-button` | `size: 27`; `enchantments`/`flags` on display items ignored by `FixInventory`. |
| `gui/upgrade_gui.yml` | Same as corrupt GUI + `no-upgrade-button` | `size: 27`; `enchantments`/`flags` on display items ignored by `UpgradeInventory`. |
| `gui/upgrade_gens_gui.yml` | `item-slots`, `upgrade-speed` (`5` ticks), `stop-when-finished` (`true`), `lore`, `upgrade-progress`, `items.*` | `size: 45`; tipped arrow nav buttons (`r/g/b` color). |
| `gui/settings_gui.yml` | `placeholder-on` (`&aOn`), `placeholder-off` (`&cOff`), `items.*` (`toggle_cashback`, `toggle_inventory_autosell`, `toggle_gens_autosell`, `DUMMY`) | `size: 27`. |
| `gui/view_gui.yml` | `slots`, `pickup-own` (`nextgens.pickupgui`), `pickup-others` (`nextgens.pickupgui.others`), `additional-lore`, `items.*` | `size: 36`; missing `generator-break-options` section that `ViewInventory` looks up here instead of `config.yml`! |
