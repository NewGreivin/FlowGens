---
id: SEC-002
title: Permission Security Analysis
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/plugin.yml
  - src/main/java/com/muhammaddaffa/nextgens/commands/subcommands/TrustCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/listeners/HandSellListener.java
  - src/main/java/com/muhammaddaffa/nextgens/sellwand/listeners/SellwandListener.java
  - src/main/java/com/muhammaddaffa/nextgens/autosell/Autosell.java
related_documents:
  - ../06-API-INTEGRATIONS/02-permissions-reference.md
---

# Permission Security Analysis

| Finding | Severity | Evidence | Impact |
|---|---|---|---|
| **No `permissions:` section in `plugin.yml`** | LOW | `plugin.yml` (28 lines) | Permission plugins cannot discover default nodes automatically. |
| **`/gens trust` has NO permission check** | LOW | `TrustCommand.java`, `MainCommand.java:43` | Any player can run `/gens trust add/remove/list` (intended for players, though admins cannot revoke it by permission). |
| **`HandSellListener` & `SellwandListener` check NO permission** | MEDIUM | `HandSellListener.java`, `SellwandListener.java` | Any player holding a drop or sellwand can trigger selling even without `nextgens.sell`. |
| **Literal `getEffectivePermissions()` scan for `nextgens.autosell.inv`** | MEDIUM | `Autosell.java:31-36` | Wildcards (`nextgens.autosell.*`) and OP status may fail unless explicitly assigned; negated `nextgens.autosell.inv` doesn't block `nextgens.autosell.inv.<n>`. |
| **Single-block repair has no `nextgens.repairgens` check** | LOW | `GeneratorFixHelper#fixGenerator()` | Intended — governed by `repair-owner-only` instead. |
| ~~**`GeneratorUpgradeListener` runs at `MONITOR` without `ignoreCancelled`**~~ | MEDIUM *(Fixed in `1.3.7`)* | `GeneratorUpgradeListener.java:29` | Moved to `HIGHEST` with `ignoreCancelled = true` so cancelled region-protection interactions are respected. |
| **`ShopInventory` / `ViewInventory` console command execution** | MEDIUM | `ShopInventory.java`, `ViewInventory.java` | Any item with YAML `commands:` executes as console on click (safe if configs are trusted, risky if misconfigured on `DUMMY`/nav items). |
| **No protection bypass check for non-member `nextgens.pickupgui.others`** | LOW | `ViewInventory.java:85` | Staff with `nextgens.pickupgui.others` receive the other player's generator into their own inventory (intentional for admin recovery; risky if misassigned). |
