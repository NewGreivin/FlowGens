---
id: GD-009
title: Gameplay Restrictions
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorPlaceListener.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorPreventionListener.java
  - src/main/java/com/muhammaddaffa/nextgens/sellwand/listeners/SellwandListener.java
related_documents:
  - ../01-REQUIREMENTS/03-business-rules.md
---

# Gameplay Restrictions

| Restriction | Config Key (Default) | Enforced By | Exceptions / Gaps |
|---|---|---|---|
| Blacklisted worlds | `blacklisted-worlds` (`disablegen`, `notagenworld`) | `GeneratorPlaceListener`, `GeneratorTask` | Checks `player.getWorld()` rather than `block.getWorld()` on place. |
| Max placed generators | `default-max-generator.*` (`10`), `player-generator-limit.*` (`false`/`50`) | `GeneratorPlaceListener`, `UserManager#getMaxSlot()` | No bypass permission. |
| Generator placement permission | `place-permission` (`false`) | `GeneratorPlaceListener` | `nextgens.generator.<id>` or `nextgens.generator.*`. |
| Minimum spacing between generators | `generator-place-distance.*` (`false`/`3`) | `GeneratorPlaceListener` | O(N) scan; integer truncation. |
| Place / upgrade requirements | `place-requirements`, `upgrade-requirements` | `GeneratorPlaceListener`, `GeneratorUpdateHelper` | `PERMISSION` or `PLACEHOLDER`. |
| Block crafting with gen/drop items | `disable-crafting.*` (`true`, `ALL`) | `GeneratorPreventionListener` (`CraftItemEvent`) | Checks result slot 0 too. |
| Block placing drop items | `disable-drop-place` (`true`) | `GeneratorPreventionListener` (`BlockPlaceEvent`) | — |
| Block grindstone on gen items | *(always on)* | `GeneratorPreventionListener` (`PrepareGrindstoneEvent`) | — |
| Prevent explosion damage | `anti-explosion` (`true`) | `GeneratorPreventionListener` | Mutates at `MONITOR` without `ignoreCancelled`. |
| Prevent water/piston/decay/fade/falling/sponge | *(always on)* | `GeneratorPreventionListener` | **Lava not blocked!** Sponge checks sponge block, not absorbed blocks. |
| Prevent Slimefun explosive tools | *(always on when Slimefun enabled)* | `GeneratorSlimefunPreventionListener` | Enabled when `Slimefun` is enabled (`NextGens.java:267`; typo fixed in `1.3.7`). |
| Prevent SSB2 block stacking | *(always on)* | `SSB2Listener#onPlayerPlace()` | Cancels at `HIGHEST` with `ignoreCancelled = true` *(Fixed in `1.3.7`)*. |
| Repair owner-only | `repair-owner-only` (`true`) | `GeneratorActionHelper#canRepair()` | Owner + trusted members allowed. |
| Sellwand same-chunk enforcement | `sellwand.force-same-chunk` (`false`) | `SellwandListener` | — |
| Sellwand container protections | *(auto-detected)* | `SellwandListener#hasAccess()` | Bolt, LWC, SSB2, BentoBox, AdvancedChests. |
| Sellwand vanilla tool durability | *(always on)* | `SellwandListener#onLoseDurability()` | Cancels `PlayerItemDamageEvent`. |
| Online-only generation | `online-only` (`true`) + per-gen override | `GeneratorTask` | — |
