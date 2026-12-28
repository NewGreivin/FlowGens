---
id: REQ-TM-001
title: Requirements Traceability Matrix
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 01-functional-requirements.md
  - ../02-FUNCTIONAL-DESIGN/02-feature-catalog.md
  - ../10-TESTING-QA/09-test-cases.md
---

# Requirements Traceability Matrix

| Req ID | Feature ID | Module ID | Primary Classes | Config Keys | Commands / Perms | DB / Storage | Proposed TC |
|---|---|---|---|---|---|---|---|
| `FR-001` | `FEAT-GEN-001` | `MOD-GEN-001` | `GeneratorManager`, `Generator`, `Drop` | `generators.yml`, `generators/*.yml` | — | YAML | `TC-GEN-001` |
| `FR-002` | `FEAT-GEN-002` | `MOD-GEN-001` | `GeneratorPlaceListener`, `GeneratorManager` | `place-permission`, `blacklisted-worlds`, `generator-place-distance.*`, `default-max-generator.*`, `player-generator-limit.*` | `nextgens.generator.<id>`, `nextgens.max.<n>` | `nextgens_generator` | `TC-GEN-002` |
| `FR-003` | `FEAT-GEN-003` | `MOD-GEN-001` | `GeneratorPreventionListener` | `disable-drop-place` | — | PDC `nextgens_drop_value` | `TC-GEN-003` |
| `FR-004` | `FEAT-GEN-004` | `MOD-GEN-001` | `GeneratorBreakListener`, `GeneratorDupeFixListener` | `animation-break`, `interaction.gens-pickup`, `drop-on-break` | `nextgens.break.others` | `nextgens_generator`, `data.yml` | `TC-GEN-004` |
| `FR-005` | `FEAT-GEN-005` | `MOD-GEN-001` | `GeneratorPreventionListener`, `GeneratorSlimefunPreventionListener` | `anti-explosion`, `disable-crafting.*` | — | — | `TC-GEN-005` |
| `FR-006` | `FEAT-GEN-006` | `MOD-GEN-001` | `GeneratorTask` | `online-only`, `blacklisted-worlds`, `force-update-blocks` | — | In-memory timer | `TC-GEN-006` |
| `FR-007` | `FEAT-GEN-007` | `MOD-GEN-001` | `Drop` | `drops.*.chance`, `.sell-value`, `.commands`, `.item.item-model` | — | PDC `nextgens_drop_value` | `TC-GEN-007` |
| `FR-008` | `FEAT-GEN-008` | `MOD-GEN-001` | `GeneratorUpgradeListener`, `GeneratorUpdateHelper`, `UpgradeInventory` | `interaction.gens-upgrade`, `upgrade-gui`, `gui/upgrade_gui.yml` | — | `nextgens_generator` | `TC-GEN-008` |
| `FR-009` | `FEAT-GEN-009` | `MOD-GUI-001` | `UpgradeGensCommand`, `UpgradeGensInventory` | `gui/upgrade_gens_gui.yml`, `commands.upgrade_gens.*` | `/upgradegens`, `nextgens.upgradegens` | `nextgens_generator` | `TC-GUI-001` |
| `FR-010` | `FEAT-GEN-010` | `MOD-CMD-001` | `PickupCommand` | `commands.pickup.*`, `broken-pickup` | `/pickupgens`, `nextgens.pickup`, `.others` | `nextgens_generator`, `data.yml` | `TC-CMD-001` |
| `FR-011` | `FEAT-GUI-002` | `MOD-GUI-001` | `ViewCommand`, `ViewInventory` | `gui/view_gui.yml` | `/gens view`, `nextgens.view`, `.others`, `nextgens.pickupgui(.others)` | `nextgens_generator`, `data.yml` | `TC-GUI-002` |
| `FR-012` | `FEAT-GEN-011` | `MOD-GEN-001` | `PlayerJoinListener` | `first-join-generator.*` | — | `data.yml` | `TC-GEN-009` |
| `FR-013` | `FEAT-CORR-001` | `MOD-CORR-001` | `CorruptionTask` | `corruption.*` | — | `nextgens_generator` | `TC-CORR-001` |
| `FR-014` | `FEAT-HOLO-001` | `MOD-HOLO-001` | `CorruptedHologram`, `HologramManager`, `*Provider` | `holograms.*`, `corruption.hologram.*` | — | External plugin | `TC-HOLO-001` |
| `FR-015` | `FEAT-CORR-002` | `MOD-CORR-001` | `NotifyTask` | `corruption.notify.*` | — | — | `TC-CORR-002` |
| `FR-016` | `FEAT-CORR-003` | `MOD-CORR-001` | `GeneratorFixHelper`, `FixInventory` | `corruption.gui-fix`, `repair-owner-only`, `gui/corrupt_gui.yml` | — | `nextgens_generator` | `TC-CORR-003` |
| `FR-017` | `FEAT-CORR-004` | `MOD-CORR-001` | `RepairGensCommand`, `RepairCommand`, `StartCorruptionCommand` | `commands.repair_gens.*` | `/repairgens`, `nextgens.repairgens`, `/gens repair`, `/gens startcorruption`, `nextgens.admin` | `nextgens_generator` | `TC-CORR-004` |
| `FR-018` | `FEAT-EVT-001` | `MOD-EVT-001` | `Event`, `EventManager` | `events.yml` | — | `data.yml` (`events.*`) | `TC-EVT-001` |
| `FR-019` | `FEAT-EVT-002` | `MOD-EVT-001` | `StartEventCommand`, `StopEventCommand` | `events.yml` | `/gens startevent`, `/gens stopevent`, `nextgens.admin` | `data.yml` | `TC-EVT-002` |
| `FR-020` | `FEAT-DISC-001` | `MOD-DISC-001` | `DiscordExecute`, `DiscordWebHook` | `webhook.yml` | — | In-memory queue | `TC-DISC-001` |
| `FR-021` | `FEAT-CACHE-001` | `MOD-CACHE-001` | `WorldBoostCache`, `WorldBoostSettings`, `GeneratorWorldDropMultiplier` | `world-multipliers.*` | — | In-memory map | `TC-CACHE-001` |
| `FR-022` | `FEAT-ECON-001` | `MOD-ECON-001` | `SellCommand`, `SellManager` | `sell-command`, `commands.sell.*`, `sell-options.*` | `/sell`, `nextgens.sell`, `.others` | `nextgens_user` | `TC-ECON-001` |
| `FR-023` | `FEAT-ECON-002` | `MOD-ECON-001` | `GeneratorAPI#getWorth()`, `WorthManager` | `worth.yml`, `sell-options.hook_shopguiplus` | — | PDC `nextgens_drop_value` | `TC-ECON-002` |
| `FR-024` | `FEAT-ECON-003` | `MOD-ECON-001` | `WorthCommand` | `commands.worth.*` | `/worth`, `nextgens.worth` | — | `TC-ECON-003` |
| `FR-025` | `FEAT-ECON-004` | `MOD-ECON-001` | `SellDataCalculator`, `SellMultiplierRegistry`, 5 providers | `player-multiplier-limit.*`, `world-multipliers.*` | `nextgens.multiplier.sell.<v>` | `nextgens_user` | `TC-ECON-004` |
| `FR-026` | `FEAT-ECON-005` | `MOD-ECON-001` | `HandSellListener` | `hand-sell.*` | — | `nextgens_user` | `TC-ECON-005` |
| `FR-027` | `FEAT-SWAND-001` | `MOD-SWAND-001` | `SellwandCommand`, `SellwandManager`, `SellwandListener` | `sellwand.*`, `advancedchests-member-sell` | `/gens sellwand`, `nextgens.admin` | PDC `nextgens_sellwand_*`, `nextgens_user` | `TC-SWAND-001` |
| `FR-028` | `FEAT-AUTO-001` | `MOD-AUTO-001` | `Autosell`, `AutosellManager`, `PlayerSettingsCommand`, `PlayerSettingsInventory` | `autosell.inventory-interval`, `gui/settings_gui.yml` | `/genssettings`, `nextgens.settings`, `nextgens.autosell.inv(.<n>)`, `nextgens.autosell.gens` | `nextgens_user` | `TC-AUTO-001` |
| `FR-029` | `FEAT-SHOP-001` | `MOD-SHOP-001` | `ShopCommand`, `ShopInventory` | `shop.yml`, `close-on-purchase`, `close-on-no-money` | `/genshop`, `nextgens.shop`, `.others` | `data.yml` | `TC-SHOP-001` |
| `FR-030` | `FEAT-ECON-006` | `MOD-ECON-001` | `Utils#performCashback()`, `PlayerCashbackEvent` | `messages.cashback` | `nextgens.cashback.<n>` | `nextgens_user` (`toggle_cashback`) | `TC-ECON-006` |
| `FR-031` | `FEAT-USER-001` | `MOD-USER-001` | `User`, `UserManager`, `UserRepository` | `mysql.*` | — | `nextgens_user` | `TC-USER-001` |
| `FR-032` | `FEAT-USER-002` | `MOD-USER-001` | `TrustCommand` | `messages.add-member`, etc. | `/gens trust` (no perm) | `nextgens_user.member_set` | `TC-USER-002` |
| `FR-033` | `FEAT-REF-001` | `MOD-REF-001` | `RefundManager`, `RefundListener` | `messages.pending-refund` | — | `data.yml` (`items.<uuid>`) | `TC-REF-001` |
| `FR-034` | `FEAT-CMD-001` | `MOD-CMD-001` | `GiveCommand`, `AddMaxCommand`, `RemoveMaxCommand`, `ResetMaxCommand`, `AddMultiplierCommand`, `RemoveMultiplierCommand`, `SetMultiplierCommand`, `RemoveGeneratorsCommand`, `ReloadCommand` | `messages.*` | `nextgens.admin` | `nextgens_user`, `nextgens_generator`, `data.yml` | `TC-CMD-002` |
| `FR-035` | `FEAT-HOOK-001` | `MOD-HOOK-001` | `SSB2Listener`, `BentoListener` | `island-pickup` | — | `nextgens_generator`, `data.yml` | `TC-HOOK-001` |
| `FR-036` | `FEAT-HOOK-002` | `MOD-HOOK-001` | `GensExpansion` | `events.placeholders.*` | — | Reads managers | `TC-HOOK-002` |
| `FR-037` | `FEAT-API-001` | `MOD-API-001` | `GeneratorAPI`, 11 event classes | — | — | — | `TC-API-001` |
| `FR-038` | `FEAT-HOOK-003` | `MOD-HOOK-001` | `NextGens#hooks()` | `sellwand.hooks.wildtools` | — | — | `TC-HOOK-003` |
| `FR-039` | — | — | *None* | — | — | — | N/A (`NOT IMPLEMENTED`) |
