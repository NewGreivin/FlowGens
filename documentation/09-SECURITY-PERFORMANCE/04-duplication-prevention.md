---
id: SEC-004
title: Duplication Prevention Audit
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorDupeFixListener.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorBreakListener.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/GeneratorTask.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellManager.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
related_documents:
  - 05-economic-exploits.md
---

# Duplication Prevention Audit

## Implemented Protections (`VERIFIED`)
- **Break cooldown** (`1,500 ms` per UUID) in `GeneratorDupeFixListener`.
- **Shutdown lock** (`NextGens.STOPPING`) checked in breaks, `/pickupgens`, `GeneratorActionHelper`, `RefundManager`, `GeneratorManager#requestChunkLoad()`.
- **Synchronized `unregisterGenerator()`** returning boolean (`true` only for the first caller to remove).
- **Action reservation set** (`GeneratorActionHelper.pending`) for single/bulk repairs and upgrades.
- **Inventory sell lock** (`SellManager.activeSales`) + slot equality re-verification before clearing.
- **Overflow-only refund accounting** (`RefundManager` removes only quantities actually accepted by `Inventory#addItem()`).

## Residual Duplication & Ghost-Generator Risks
| Risk | Severity | Location | Mechanism |
|---|---|---|---|
| **Lag-induced duplicate drop dispatch** | **CRITICAL** | `GeneratorTask.java:172-235` | `timer` resets to `0` *inside* the deferred region task. Under >5-tick region lag, the async timer keeps dispatching duplicate drop tasks for the same cycle! |
| **Corrupted break ghost generator (`animation-break: true`)** | **HIGH** | `GeneratorBreakListener.java:111-114` | Missing `event.setCancelled(true)` lets the block break while staying registered in `activeGenerators` as corrupted. |
| **Explosion unregister on cancelled event (`anti-explosion: false`)** | **MEDIUM** | `GeneratorPreventionListener` | Missing `ignoreCancelled = true` at `MONITOR` unregisters generators even when another plugin cancels the explosion! |
| ~~**`SellManager#sell(Player, ItemStack)` post-deposit clear**~~ | **MEDIUM** *(Fixed in `1.3.7`)* | `SellManager.java` | Zeroes `stack` pre-deposit with post-credit exception detection, fires `SellCommandUseEvent`, and batches dirty-user saves; `sellInventories` rollback preserves occupied slots. |
| **`SellManager#sellInventories()` rollback on post-credit exception** | **MEDIUM** | `SellManager.java:148-161` | If Vault credits the player then throws `RuntimeException`, `finally` restores all sold items (dupe!). Unconditional `setItem(slot, stack)` can also overwrite newly placed items. |
| **`activeSales` object-identity keying** | **LOW** | `SellManager.java:39,82-94` | Different `Inventory` wrapper instances backed by the same chest are not mutually excluded. |
| **`ViewInventory` lacks `NextGens.STOPPING` check** | **LOW** | `ViewInventory.java:83-109` | Could unregister/refund during plugin disable transition. |
| ~~**Slimefun explosive pickaxe bypass**~~ | **HIGH** *(Fixed in `1.3.7`)* | `NextGens.java:267` | ~~`"Slimfun"` typo leaves `GeneratorSlimefunPreventionListener` unregistered.~~ — typo corrected to `"Slimefun"`. |
| ~~**Lava flow / sponge absorption**~~ | **LOW** *(Fixed in `1.3.7`)* | `GeneratorPreventionListener` | `onWaterFlow` now blocks liquids/lava/cauldrons/dragon egg; `SpongeAbsorbEvent` protects sponge generators and filters `event.getBlocks()`. |
