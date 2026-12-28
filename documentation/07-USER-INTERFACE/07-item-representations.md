---
id: UI-007
title: Item Representations
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/Generator.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/Drop.java
  - src/main/java/com/muhammaddaffa/nextgens/sellwand/managers/SellwandManager.java
related_documents:
  - ../04-DATABASE/02-data-model.md
---

# Item Representations

All configurable items are built via MDLib's `ItemBuilder.fromConfig(...)` supporting `material` (including `head;<base64>` custom skull textures), `display-name`, `lore`, `custom-model-data`, `enchantments` (`ENCHANT;LEVEL`), `flags`, `color` (`r/g/b` for tipped arrows/leather), and (for generators & drops) optional `item-model` (`namespace:key`, requires `1.21.4+`).

| Item Type | PDC Tags Attached | Special Notes |
|---|---|---|
| **Generator Item** | `nextgens_generator_id` (`STRING`) | Cloned with amount `Math.max(1, amount)` by `Generator#createItem()`. Unsellable (`getWorth` returns `null`). |
| **Generator Drop Item** | `nextgens_drop_value` (`DOUBLE`, if `sell-value` set) | Blocked from placement when `disable-drop-place: true`. Triggers full-inv hand-sell on right-click. |
| **Sellwand** | `nextgens_sellwand_global` (`STRING` UUID), `nextgens_sellwand_multiplier` (`DOUBLE`), `nextgens_sellwand_uses` (`INTEGER`), `nextgens_sellwand_total_sold` (`DOUBLE`), `nextgens_sellwand_total_items` (`INTEGER`) | Protected from `PlayerItemDamageEvent`. Lore updated on every sale. |
| **Custom Worth Item** | *(none)* | Matched via `Utils#isSimilar()` (material + display name + lore equality). |
