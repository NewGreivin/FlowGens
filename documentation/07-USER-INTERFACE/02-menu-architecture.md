---
id: UI-002
title: Menu Architecture
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/gui/helpers/Pagination.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/subcommands/ReloadCommand.java
related_documents:
  - 03-menu-catalog.md
---

# Menu Architecture

All 6 menus extend **MDLib's `FastInv`** (`com.muhammaddaffa.mdlib.fastinv.FastInv`, shaded under `com.muhammaddaffa.nextgens.mdlib`), which manages inventory click cancellation, slot-level callbacks, close listeners, and global `FastInvManager.closeAll()` invoked during `/nextgens reload`.

```mermaid
flowchart TB
    FI["MDLib FastInv (EXTERNAL/Shaded)"]
    FI --> Shop["ShopInventory (shop.yml)\ncustom paginationMap"]
    FI --> Up["UpgradeInventory (gui/upgrade_gui.yml)\nsingle confirm/cancel"]
    FI --> Fix["FixInventory (gui/corrupt_gui.yml)\nsingle confirm/cancel"]
    FI --> Set["PlayerSettingsInventory (gui/settings_gui.yml)\ntoggles"]
    FI --> View["ViewInventory (gui/view_gui.yml)\nuses Pagination&lt;ActiveGenerator&gt;"]
    FI --> UpGens["UpgradeGensInventory (gui/upgrade_gens_gui.yml)\nuses Pagination&lt;MergedGenerator&gt; + UpgradeTask"]
```

`Pagination<T>` (`gui/helpers/Pagination.java`, 48 lines) chunks a list into 1-indexed pages matching `slots.size()`, returning empty page `1` when empty. Note that `currentPage` is a `public` mutable field without lower-bound clamping.
