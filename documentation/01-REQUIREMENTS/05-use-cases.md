---
id: REQ-UC-001
title: Use Cases
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorPlaceListener.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/helpers/GeneratorUpdateHelper.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellManager.java
  - src/main/java/com/muhammaddaffa/nextgens/sellwand/listeners/SellwandListener.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
related_documents:
  - 01-functional-requirements.md
  - 04-user-stories.md
---

# Key Use Cases

## UC-001: Place a Generator
- **Actor**: Player
- **Preconditions**: Holding an item with `nextgens_generator_id` PDC; chunk loaded; plugin not stopping.
- **Main Flow**:
  1. Player places block (`BlockPlaceEvent`, `HIGHEST`, `ignoreCancelled=true`).
  2. `GeneratorPlaceListener` resolves `Generator` from item PDC.
  3. Checks `currentPlaced < userManager.getMaxSlot(player)`, `place-permission`, `blacklisted-worlds`, `generator-place-distance`, and `place-requirements`.
  4. Fires `GeneratorPlaceEvent(generator, player)`.
  5. Calls `generatorManager.registerGenerator(player, generator, block)` (adds to `activeGenerators`, `generatorCount`, `generatorsByChunk`, queues DB save).
  6. Sends `generator-place-options` visual action and spawns particles (async bug noted).
- **Alternate Flows**: Any validation fails or event cancelled → placement cancelled, error message + bass sound sent.

## UC-002: Generate and Collect Resource Drop
- **Actor**: System (`GeneratorTask`)
- **Preconditions**: Chunk loaded, generator uncorrupted, world not blacklisted, owner online (if `online-only`).
- **Main Flow**:
  1. Every 5 ticks (0.25s), `GeneratorTask` increments `active.timer` by `0.25`.
  2. Applies world speed boost and active `Event` (`GENERATOR_SPEED`, `GENERATOR_UPGRADE`, `MIXED_UP`, `DROP_MULTIPLIER`).
  3. When `timer >= interval`, dispatches region task at `(world, x>>4, z>>4)`.
  4. Optionally restores block material (`force-update-blocks`), selects weighted random `Drop`, fires `GeneratorGenerateItemEvent`.
  5. For each `dropAmount`: if owner has `nextgens.autosell.gens` + `toggleGensAutoSell` and `sellManager.sell()` succeeds, suppresses ground drop while still running console commands; otherwise spawns item drop and runs console commands.
  6. Resets `active.timer` to `0`.

## UC-003: Upgrade a Generator (Single)
- **Actor**: Owner or trusted member
- **Preconditions**: Uncorrupted generator with non-null `nextTier`.
- **Main Flow**:
  1. Player triggers `interaction.gens-upgrade` (`SHIFT_RIGHT`).
  2. Opens `UpgradeInventory` (if `upgrade-gui: true`) or upgrades directly via `GeneratorUpdateHelper`.
  3. Under `synchronized(generatorManager)`: reserves `active`, checks access & `upgrade-requirements`, fires `GeneratorUpgradeEvent`, rechecks state, withdraws `generator.cost()`, registers `nextGenerator` keeping original `owner`.
  4. Sends `generator-upgrade-options` visual action, spawns particles, invokes `Utils.performCashback()`.

## UC-004: Sell Container via Sellwand
- **Actor**: Player holding a sellwand
- **Preconditions**: Right-clicking a `Container` or `AdvancedChest` block; optional same-chunk requirement satisfied.
- **Main Flow**:
  1. `SellwandListener` checks `Bolt`, `LWC`, `SuperiorSkyblock2`, `BentoBox` (and `advancedchests-member-sell` for AdvancedChests).
  2. `SellwandManager#action()` delegates to `SellManager#performSell(player, sellwandData, block, inventories)`.
  3. `SellManager` locks inventories in `activeSales`, sums worth via `GeneratorAPI#getWorth()`, computes multiplier via `SellDataCalculator`, fires `SellwandUseEvent`, validates slots unchanged, clears slots, deposits via Vault (restores items on failure).
  4. Updates `User` stats & async `saveUser()`, decrements sellwand uses (destroys at `0`), updates PDC total sold/items and lore.

## UC-005: Automatic Pending Refund Delivery
- **Actor**: System (`RefundManager`) / Player
- **Preconditions**: Generator IDs queued under `items.<uuid>` in `data.yml`.
- **Main Flow**:
  1. Triggered on `PlayerJoinEvent`, immediately on `refundGenerators()`, and every 20 ticks (`syncTimer`) for online players.
  2. Dispatches delivery on Bukkit main thread or Folia `EntityScheduler`.
  3. Inserts stacked items via `Inventory#addItem()`; removes only inserted quantities and updates `data.yml`.
  4. If leftovers remain and 60s reminder cooldown elapsed, sends `messages.pending-refund` with `{generators}` and required `{slots}`.

## UC-006: Repair Corrupted Generator
- **Actor**: Player (owner/member if `repair-owner-only: true`, else anyone)
- **Main Flow**: Trigger `interaction.gens-fix` on corrupted generator → open `FixInventory` (if `corruption.gui-fix: true`) or call `GeneratorFixHelper#fixGenerator()` directly → withdraw `fixCost` → set `corrupted = false` → save active generator → send visual action + cashback.
