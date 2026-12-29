---
id: FD-ECON-012
title: Economy System
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellManager.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellDataCalculator.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/multipliers/SellMultiplierRegistry.java
  - src/main/java/com/muhammaddaffa/nextgens/worth/WorthManager.java
  - src/main/java/com/muhammaddaffa/nextgens/sellwand/managers/SellwandManager.java
  - src/main/java/com/muhammaddaffa/nextgens/api/GeneratorAPI.java
related_documents:
  - 10-resource-collection.md
  - 13-shop-system.md
  - ../05-GAME-DESIGN/04-economy-balancing.md
---

# Economy System (`MOD-ECON-001`, `MOD-SWAND-001`, `MOD-AUTO-001`)

NextGens does **not** ship a currency ledger (`EXTERNAL`: delegates all balances, withdrawals, and deposits to **Vault** via MDLib's `VaultEconomy`). It implements a layered **valuation, selling, multiplier, sellwand, and cashback** pipeline.

## Worth Resolution Priority (`GeneratorAPI#getWorth(ItemStack)`)

1. `null` stack → `null`
2. Generator item (`isGeneratorItem(stack)`) → `null` *(evaluated after querying all 4 sources — minor overhead)*
3. **ShopGUIPlus** (if enabled, `sell-options.hook_shopguiplus: true`, `ShopGuiPlusApi.getItemStackPriceSell(stack) > 0`, AND item has **no** `nextgens_drop_value` PDC) → returns ShopGUIPlus price directly (not multiplied by `stack.getAmount()`!)
4. **`nextgens_drop_value` PDC** → `price * stack.getAmount()`
5. **Custom item worth** (`worth.yml` `custom-item-worth.*`, matched via `Utils#isSimilar()`) → `price * stack.getAmount()`
6. **Material worth** (`worth.yml` `material-worth.*`) → `price * stack.getAmount()`

## Additive Multiplier Pipeline (`SellDataCalculator`)

`SellMultiplierRegistry` registers **5 providers** (all values `> 0` are summed additively; `<= 0` and `NaN` skipped):
1. `EventSellMultiplierProvider` — active `SELL_MULTIPLIER` event's `sellMultiplier`.
2. `PermissionSellMultiplierProvider` — highest finite `nextgens.multiplier.sell.<val>` (`_` → `.`).
3. `SellwandSellMultiplierProvider` — `sellwand.getMultiplier()` if selling with sellwand.
4. `UserSellMultiplierProvider` — `user.getMultiplier()` (stored in `nextgens_user.multiplier`).
5. `WorldSellMultiplierProvider` — `WorldBoostCache.getWorldBoostSettings(world).getSellMultiplier()`.

If `player-multiplier-limit.enabled: true`, clamps `totalMultiplier = min(totalMultiplier, limit)`.

**Exact Payout Formula (`SellDataCalculator.java`)**:
- Sums all finite positive multipliers from the 5 providers using `BigDecimal` arithmetic.
- If no provider contributes a positive multiplier, defaults to `1.0x` for backward compatibility.
- If `player-multiplier-limit.enabled: true` and `limit` is finite and `>= 0`, clamps `totalMultiplier` to `limit`.
- Computes `finalAmount = baseAmount * totalMultiplier` directly (no `+1` offset and no artificial `Math.max(1.0, ...)` floor), so multipliers `< 1.0` (e.g. `0.50x → $50` on `$100`) apply literally.
- Reused directly by `GensExpansion` (`%nextgens_multiplier*%`).

## Selling Execution Paths

| Path | Calls `SellEvent`? | Uses `activeSales` Lock? | Increments `normalSell`/`sellwandSell`? | Async `saveUser()`? |
|---|---|---|---|---|
| `SellManager#performSell()` (`/sell`, hand-sell, sellwand, inv autosell) | Yes (`SellCommandUseEvent` / `SellwandUseEvent`) | Yes (by `Inventory` identity) | Yes (`+1`) | Yes |
| `SellManager#sell(Player, ItemStack)` (generator auto-sell) | **Yes** (`SellCommandUseEvent`, `1.3.7`) | **No** | **Partial** (`earnings` & `itemsSold` only) | **Yes** (coalesced 5s batch + shutdown flush, `1.3.7`) |

*(Note: `SellManager#sellInventories()` restores cleared slots in `finally` if Vault fails/throws, and checks `!item.stack().equals(inventory.getItem(slot))` before clearing.)*
