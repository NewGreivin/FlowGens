---
id: API-VAULT-001
title: Vault Integration
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/plugin.yml
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellManager.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/helpers/GeneratorActionHelper.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/ShopInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/utils/Utils.java
related_documents:
  - 05-dependency-integrations.md
---

# Vault Integration (`EXTERNAL`)

`Vault` (`com.github.MilkBowl:VaultAPI:1.7.1`) is a **mandatory dependency** (`depend: [Vault, PlaceholderAPI]`). NextGens accesses Vault exclusively through MDLib's `com.muhammaddaffa.mdlib.hooks.VaultEconomy` wrapper:

| Call Site | Operation | Checks `transactionSuccess()`? | Handles `RuntimeException`? |
|---|---|---|---|
| `SellManager#sell(Player, ItemStack)` | `deposit` | Yes | Yes |
| `SellManager#sellInventories()` | `deposit` | Yes (restores items) | Yes (restores items) |
| `GeneratorActionHelper#withdraw()` | `getBalance`, `withdraw`, `deposit` (refund) | Yes | Yes |
| `ShopInventory` | `getBalance`, `withdraw` | Yes | Yes |
| `FixInventory`, `UpgradeInventory` | `getBalance` (display only) | N/A | No |
| `Utils#performCashback()` | `deposit` | **No** | **No** |

*(Vault permissions and chat services are NOT used — Bukkit `player.hasPermission()` and `getEffectivePermissions()` are used directly.)*
