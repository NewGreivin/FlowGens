---
id: UI-008
title: Interface Limitations
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/gui/UpgradeInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/UpgradeGensInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/FixInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/ViewInventory.java
related_documents:
  - 03-menu-catalog.md
---

# Interface Limitations & Verified UI Bugs

1. **`UpgradeInventory`**: Calls `PlaceholderAPI.setPlaceholders(null, ...)` with `null` player (player placeholders fail); ignores `enchantments`/`flags` YAML keys on display items; confirm button still triggers upgrade error on maxed generators; doesn't visually preview failing `upgrade-requirements`.
2. **`FixInventory`**: Ignores `enchantments`/`flags` YAML keys on display items; no `PlaceholderAPI` parsing; `{remaining}` shows negative value.
3. **`UpgradeGensInventory`**: Silent left-click gives zero feedback; delay-0 `UpgradeTask` race can leak repeating task; changing page during bulk upgrade causes progress item to overwrite wrong slots; `totalSpent == 0` suppresses completion message.
4. **`ViewInventory`**: `title.replace("{player}", user.getName())` NPEs on null name; reads `generator-break-options` from `view_gui.yml` instead of `config.yml`; accepts any click type despite `"Left-Click"` lore; lets players pick up corrupted gens regardless of `broken-pickup`.
5. **`ShopInventory` / `ViewInventory`**: Any `DUMMY` or nav item carrying `commands:` runs as console on click.
6. **`PlayerSettingsInventory`**: Toggles are not persisted to database on click.
7. **No Dialog/Anvil/Chat Search**: No search bar, sorting, or bulk quantity selector in any GUI.
8. **No Built-in MiniMessage**: Uses legacy `&` and `#RRGGBB` format via MDLib (`UNVERIFIED` whether MDLib supports MiniMessage).
