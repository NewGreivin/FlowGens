---
id: FD-GEN-010
title: Resource Collection
status: verified
analysis_status: complete
version: 1.4.0
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/Drop.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/GeneratorTask.java
  - src/main/java/com/muhammaddaffa/nextgens/autosell/AutosellManager.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/listeners/HandSellListener.java
  - src/main/java/com/muhammaddaffa/nextgens/sellwand/listeners/SellwandListener.java
related_documents:
  - 09-resource-production.md
  - 11-storage-system.md
  - 12-economy-system.md
---

# Resource Collection

NextGens provides **no virtual collector or storage hopper** (`NOT IMPLEMENTED`). Drops are collected through vanilla mechanics or direct selling hooks:

1. **Physical World Drop**: `Drop#spawn()` drops items at `block.getLocation().add(0.5, 1, 0.5)` with `new Vector(0, 0, 0)` velocity so they settle cleanly above the block (for players, hoppers, water streams, or external collector plugins to pick up).
2. **Generator Auto-Sell (`nextgens.autosell.gens`)**: In `GeneratorTask`, if the online owner has both `nextgens.autosell.gens` and `user.isToggleGensAutoSell() == true`, NextGens calls `sellManager.sell(player, drop.getItem())`. If it succeeds, the ground item drop is suppressed (`shouldItemDrop = false`) while drop console commands still execute. *(`1.4.0`/`1.4.1`: `sell(player, ItemStack)` fires `SellCommandUseEvent`, skips command-only drops safely, updates thread-safe `earnings`/`itemsSold`, and persists dirty users in unified 3s batches + on shutdown; `normalSell` is intentionally not incremented for automated drops.)*
3. **Inventory Auto-Sell (`nextgens.autosell.inv` / `nextgens.autosell.inv.<sec>`)**: `AutosellManager` runs every second and silently sells the entire player inventory using the player's lowest positive `nextgens.autosell.inv.<sec>` interval (falling back to `autosell.inventory-interval`, default `20`), dispatching via Folia `EntityScheduler` when running on Folia. *(Fixed in `1.4.0`.)*
4. **Manual Selling**: `/sell [player]`, right-clicking a drop (`HandSellListener` — sells **entire** inventory!), or right-clicking containers/AdvancedChests with a sellwand (`SellwandListener`).
