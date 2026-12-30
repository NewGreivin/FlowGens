---
id: FD-GEN-007
title: Generator Upgrades
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorUpgradeListener.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/helpers/GeneratorUpdateHelper.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/UpgradeInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/UpgradeGensInventory.java
related_documents:
  - 04-generator-system.md
  - 08-generator-progression.md
  - ../05-GAME-DESIGN/07-upgrade-formulas.md
---

# Generator Upgrades

NextGens supports **three** upgrade flows, all converging on `GeneratorUpdateHelper#upgradeGenerator(...)`:

1. **Direct In-World Upgrade** (`upgrade-gui: false`): Pressing `interaction.gens-upgrade` (`SHIFT_RIGHT`) upgrades immediately without confirmation GUI.
2. **Single-Generator Upgrade GUI** (`upgrade-gui: true`): Opens `UpgradeInventory` (`gui/upgrade_gui.yml`) showing current vs next tier stats (`{speed}`, `{corruption}`, `{repair}`, `{cost}`, `{balance}`), confirm/cancel panes, or `no-upgrade-button` when `nextTier == null`. *(As of `1.3.7`, PlaceholderAPI is checked via `isPluginEnabled` and invoked with the viewing player instead of `null`; confirm button still invokes `upgradeGenerator` on maxed generators, sending `messages.no-upgrade`.)*
3. **Bulk Upgrade Menu** (`/upgradegens` → `UpgradeGensInventory`, `gui/upgrade_gens_gui.yml`): Groups all uncorrupted player-owned generators by ID via `MergedGenerator.generate(player)`.
   - **Left-click**: Upgrades 1 generator silently (no visual action/sound!).
   - **Right-click**: Starts `UpgradeTask` (`GensRunnable#runTaskTimer(plugin, 0, upgradeSpeed)`) upgrading through the snapshot list one item per `upgrade-speed` ticks (default `5`), showing progress item `{upgraded}/{total}` until finished or failure. Closing the GUI cancels the task and sends `messages.upgrade-total-spent`.
   - *(Fixed in `1.3.7`: task is registered in `UPGRADE_RUNNERS` before 1-tick start with synchronized `start()`/`stop()`, removes by expected task, and cancels on page change, left-click, or shutdown. Remaining: task runs on global sync timer on Folia; `totalSpent == 0` suppresses summary.)*

## Transactional Execution (`GeneratorUpdateHelper`)

1. Acquire `synchronized(generatorManager)` (global bottleneck).
2. Reserve `active` in `GeneratorActionHelper.pending` (prevents concurrent double-upgrade).
3. Verify `current(manager, active, generator, false)` (not stopping, still registered, same instance/tier, not corrupted), `hasAccess(player, active)` (owner or member), and `manager.getGenerator(generator.nextTier()) == nextGenerator`.
4. Check `generator.upgradeRequirements()`.
5. Fire `GeneratorUpgradeEvent(generator, player, nextGenerator)`. Abort if cancelled; recheck state & requirements (recheck failure is silent).
6. Withdraw `generator.cost()` via `GeneratorActionHelper#withdraw()` (validates finite `>= 0` cost and balance; auto-refunds if state changed mid-withdrawal).
7. Call `manager.registerGenerator(active.getOwner(), nextGenerator, block)` — preserves original **owner** even when a trusted member pays! Sets block material asynchronously on region scheduler if chunk loaded.
8. Release reservation and lock.
9. Unless `silent`: send `generator-upgrade-options` visual action and spawn particles async (bug). Always calls `Utils.performCashback(player, userManager, generator.cost())`.
