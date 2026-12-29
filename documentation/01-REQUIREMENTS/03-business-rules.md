---
id: REQ-BR-001
title: Business Rules
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/users/UserManager.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorPlaceListener.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellDataCalculator.java
  - src/main/java/com/muhammaddaffa/nextgens/api/GeneratorAPI.java
  - src/main/java/com/muhammaddaffa/nextgens/utils/Utils.java
related_documents:
  - 01-functional-requirements.md
  - ../05-GAME-DESIGN/09-gameplay-restrictions.md
---

# Business Rules

Every rule below is directly enforced in source code (`VERIFIED`). Discrepancies or unintended behaviors are noted explicitly.

## Generator Placement & Limits

- **BR-001 (Max Slot Calculation)**: `UserManager#getMaxSlot(Player)` starts at `0`, adds `default-max-generator.amount` if `default-max-generator.enabled`, takes `max(currentBase, highestIntegerFrom("nextgens.max.<n>"))`, adds `user.getBonus()`, and clamps down to `player-generator-limit.limit` if `player-generator-limit.enabled`. Note: `nextgens.max.<n>` **replaces** the default only if `<n>` is **greater** than the default.
- **BR-002 (Placement Gate)**: Placement is denied if `currentPlaced >= maxSlot`, world is in `blacklisted-worlds`, `place-permission: true` and player lacks both `nextgens.generator.<id>` and `nextgens.generator.*`, distance to any active generator is `< generator-place-distance.distance` (when enabled), or any `place-requirements` fail.
- **BR-003 (Drop Placement Ban)**: When `disable-drop-place: true`, items carrying `nextgens_drop_value` PDC cannot be placed as blocks.

## Ownership, Trust & Breaking

- **BR-004 (Access Control)**: Breaking allows owner, `owner.isMember(player)`, or `nextgens.break.others`. Upgrading requires owner or `owner.isMember(player)`. Repairing allows anyone if `repair-owner-only: false`, else owner or member.
- **BR-005 (Corrupted Pickup)**: Corrupted generators cannot be manually picked up via normal break interaction (`messages.pickup-broken`). `/pickupgens` skips corrupted generators when `broken-pickup: false`, whereas `ViewInventory` allows picking them up unconditionally.
- **BR-006 (Break Cooldown)**: A player cannot fire another non-cancelled `GeneratorBreakEvent` within `1,500 ms` (`GeneratorDupeFixListener`).
- **BR-007 (Pending Delivery)**: Overflow items never drop on the ground from commands, GUIs, shop, first join, island pickup, or `drop-on-break: false`; only `drop-on-break: true` intentionally drops at the block location.

## Production, Upgrades & Corruption

- **BR-008 (Online-Only Check)**: Per-generator `online-only` overrides global `online-only` when non-null; if enabled, generators only tick while owner is online.
- **BR-009 (Drop Weights)**: `Generator#getRandomDrop()` treats `chance` as integer-rounded selection weight (`(int) Math.round(drop.chance())`), NOT independent percentage roll.
- **BR-010 (Event Effects)**: Only **one** global `Event` can be active at a time (`EventManager#activeEvent`). `GENERATOR_UPGRADE` steps up `nextTier()` up to `tier-amount` times; `MIXED_UP` picks a random generator definition; `GENERATOR_SPEED` reduces interval by percentage (unclamped — can go `<= 0`).
- **BR-011 (Corruption Exclusion)**: `corruption.blacklisted-generators` excludes IDs from corruption waves. *(Bug: per-generator `corrupted.enabled` is currently ignored by `CorruptionTask`.)*

## Economy, Worth & Multipliers

- **BR-012 (Worth Precedence)**: `GeneratorAPI#getWorth(ItemStack)` returns `null` for generator items; otherwise checks: (1) ShopGUIPlus (if hooked & no `drop_value` PDC), (2) `drop_value` PDC × amount, (3) `worth.yml` custom item × amount, (4) `worth.yml` material × amount.
- **BR-013 (Additive Multipliers & Cap)**: All 5 `SellMultiplierProvider` values `> 0` are summed (not multiplied!). If `player-multiplier-limit.enabled`, sum is clamped to `limit`. Effective formula: `totalMultiplier < 1 ? totalValue * (totalMultiplier + 1) : totalValue * totalMultiplier`. *(Contains cliff bug at `1.0`!)*
- **BR-014 (Permission Multiplier Max)**: Only the **highest** finite `nextgens.multiplier.sell.<v>` (with `_` replaced by `.`) counts — permissions do not stack with each other.
- **BR-015 (Sellwand Durability)**: Uses of `-1` represent unlimited uses. Uses `> 0` decrement by 1 only when at least one item is sold; reaching `0` destroys the wand. Stacked wands (`amount != 1`) are rejected and `uses <= 0` (`!= -1`) cannot wrap into `-1` *(fixed in `1.3.7`)*.
- **BR-016 (Cashback Max)**: Only the **highest** positive integer `nextgens.cashback.<n>` counts; refund is `(amount * event.getPercentage()) / 100`. *(No `<= 100` cap!)*
- **BR-017 (Sellwand Container Access)**: Selling requires passing enabled checks for Bolt (`"interact"`), LWC (`canAccessProtection`), SuperiorSkyblock2 (own island match), and BentoBox (`memberSet` contains player). AdvancedChests additionally requires `owner || advancedchests-member-sell`.
