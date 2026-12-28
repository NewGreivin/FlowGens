---
id: API-PERM-001
title: Complete Permissions Reference
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/plugin.yml
  - src/main/java/com/muhammaddaffa/nextgens/users/UserManager.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/multipliers/providers/PermissionSellMultiplierProvider.java
  - src/main/java/com/muhammaddaffa/nextgens/autosell/Autosell.java
  - src/main/java/com/muhammaddaffa/nextgens/utils/Utils.java
related_documents:
  - 01-command-reference.md
  - ../09-SECURITY-PERFORMANCE/02-permission-security.md
---

# Complete Permissions Reference

> [!IMPORTANT]
> **`plugin.yml` declares NO `permissions:` block.** All nodes below are checked imperatively in Java code. Default Bukkit behavior applies (OP-only for standard `hasPermission()` checks; dynamic nodes scanned from `getEffectivePermissions()` require **explicit** permission entries — wildcards/OP may NOT trigger them unless expanded by a permissions plugin!).

## Static Permission Nodes

| Permission Node | Default | Feature / Command | Source Reference |
|---|---|---|---|
| `nextgens.admin` | OP *(undeclared)* | All 13 admin `/nextgens` subcommands + admin `help` output | `MainCommand.java:82`, `subcommands/*.java` |
| `nextgens.pickup` | OP *(undeclared)* | `/pickupgens` | `PickupCommand.java:32` |
| `nextgens.pickup.others` | OP *(undeclared)* | `/pickupgens <other>` | `PickupCommand.java:56` |
| `nextgens.settings` | OP *(undeclared)* | `/genssettings` | `PlayerSettingsCommand.java:22` |
| `nextgens.repairgens` | OP *(undeclared)* | `/repairgens` & `GeneratorFixHelper#fixGenerators()` | `RepairGensCommand.java:22`, `GeneratorFixHelper.java:51` |
| `nextgens.sell` | OP *(undeclared)* | `/sell` | `SellCommand.java:33` |
| `nextgens.sell.others` | OP *(undeclared)* | `/sell <other>` | `SellCommand.java:53` |
| `nextgens.shop` | OP *(undeclared)* | `/genshop` | `ShopCommand.java:25` |
| `nextgens.shop.others` | OP *(undeclared)* | `/genshop <other>` | `ShopCommand.java:45` |
| `nextgens.upgradegens` | OP *(undeclared)* | `/upgradegens` | `UpgradeGensCommand.java:20` |
| `nextgens.worth` | OP *(undeclared)* | `/worth` | `WorthCommand.java:27` |
| `nextgens.view` | OP *(undeclared)* | `/gens view` | `ViewCommand.java:18` |
| `nextgens.view.others` | OP *(undeclared)* | `/gens view <other>` | `ViewCommand.java:34` |
| `nextgens.pickupgui` | OP *(configurable)* | Pick up own generator in `ViewInventory` (`gui/view_gui.yml`: `pickup-own`) | `ViewInventory.java:64,85` |
| `nextgens.pickupgui.others` | OP *(configurable)* | Pick up other's generator in `ViewInventory` (`gui/view_gui.yml`: `pickup-others`) | `ViewInventory.java:64,85` |
| `nextgens.break.others` | OP *(undeclared)* | Break/pick up another player's generator | `GeneratorBreakListener.java:101` |
| `nextgens.generator.*` | OP *(undeclared)* | Bypass per-generator placement permission (`place-permission: true`) | `GeneratorPlaceListener.java:108` |
| `nextgens.autosell.inv` | OP *(explicit entry!)* | Enable inventory autosell toggle *(scans `getEffectivePermissions()` literally!)* | `Autosell.java:31-36` |
| `nextgens.autosell.gens` | OP *(undeclared)* | Enable generator drop autosell toggle & execution | `Autosell.java:38-40` |
| `nextgens.notifyupdate` | OP *(undeclared)* | Receive Spigot update checker notice on join | `NextGens.java:381` |

## Dynamic / Parameterized Permission Nodes

| Pattern | Parsing Rule | Selection Logic | Source Reference |
|---|---|---|---|
| `nextgens.generator.<id>` | Exact match (only if `place-permission: true`) | Boolean | `GeneratorPlaceListener.java:108` |
| `nextgens.max.<int>` | `Integer.parseInt(suffix)` | **Highest** integer (compared against default base) | `UserManager.java:84-96` |
| `nextgens.multiplier.sell.<val>` | Replace `_` → `.`, `Double.parseDouble` | **Highest** finite double (e.g., `2_5` → `2.5`) | `PermissionSellMultiplierProvider.java:18-35` |
| `nextgens.cashback.<int>` | `Integer.parseInt(suffix)` | **Highest** integer *(no `<= 100` cap!)* | `Utils.java:110-125` |
| `nextgens.autosell.inv.<int>` | `Integer.parseInt(suffix)` | **Smallest** positive int *(only checked `> 0`; interval unused!)* | `Autosell.java:14-29` |
