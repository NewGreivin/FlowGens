---
id: QA-009
title: Test Case Catalog
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - ../01-REQUIREMENTS/08-requirements-traceability.md
---

# Proposed Test Case Catalog (Not Executed)

| TC ID | Area | Precondition / Input | Expected Result | Known Current Behavior |
|---|---|---|---|---|
| `TC-GEN-001` | Load | Default `generators.yml` + `generators/` | 28 generators loaded | Passes (check non-YAML file edge case) |
| `TC-GEN-002` | Place | Place gen at limit `10/10` | Cancelled + `messages.max-gen` | Verified in source |
| `TC-GEN-003` | Drop Place | Place drop item w/ `disable-drop-place: true` | Cancelled | Verified in source |
| `TC-GEN-004` | Break | Break corrupted gen (`animation-break: true`) | Block preserved + `pickup-broken` | Fixed in `1.3.7` — cancels event (`RSK-007`) |
| `TC-GEN-005` | Protection | Slimefun explosive pickaxe near gen | Event cancelled | Fixed in `1.3.7` — typo corrected (`RSK-005`) |
| `TC-GEN-006` | Production | World speed 60% + event speed 50% | Clamped min interval | **FAILS** — negative interval (`RSK-003`) |
| `TC-GEN-007` | Drops | Command-only drop + `autosell.gens` | Commands run, no NPE | **FAILS** — `drop.getItem()` NPE (`RSK-003`) |
| `TC-GEN-008` | Upgrade | Two concurrent shift-right-clicks | Exactly 1 upgrade & withdrawal | Guarded by `pending` set |
| `TC-GEN-009` | First Join | New player joins with full inventory | 3 gens queued in `data.yml` | Handled by `RefundManager` |
| `TC-CORR-001` | Corruption | Run `/gens startcorruption` | Broadcast shows corrupted count | **FAILS** — broadcast race (`RSK-004`) |
| `TC-CORR-002` | Notify | Wait `corruption.notify.interval` | Owner gets msg + sound | Async `playSound` hazard |
| `TC-CORR-003` | Repair GUI | Confirm repair on broken gen | Charged `fixCost`, uncorrupted, saved | Verified in source |
| `TC-CORR-004` | Bulk Repair | Player runs `/repairgens` | All owned gens repaired | Fixed in `1.3.7` — enabled by default (`RSK-006`) |
| `TC-EVT-001` | Random Event | Event with `chance: 100`, `random: true` | Event starts | **FAILS** — `StackOverflowError` (`RSK-001`) |
| `TC-EVT-002` | Admin Event | `/gens startevent 2x_sell` | Event starts & Discord queued | Verified in source |
| `TC-CACHE-001` | World Boost | Sell inside `example_world` | Adds `2.0` sell multiplier | Verified in source |
| `TC-ECON-001` | `/sell` | Vault deposit throws `RuntimeException` | Slots restored, `transaction-failed` | Verified in source |
| `TC-ECON-002` | Worth | Call `getWorth(generatorItem)` | Returns `null` | Verified in source |
| `TC-ECON-003` | `/worth` | Hold `STONE` (worth `50`) | Displays `$50` | Verified in source |
| `TC-ECON-004` | Multipliers | Compare `0.99` vs `1.0` total multiplier | `1.0` pays `>= 0.99` | **FAILS** — cliff drop (`RSK-002`) |
| `TC-ECON-005` | Hand-Sell | Right-click air holding drop item | Sells inventory | May skip due to `ignoreCancelled=true` |
| `TC-ECON-006` | Cashback | Player has `nextgens.cashback.150` | Clamped to `<= 100%` | Fixed in `1.3.7` — clamped to `[0, 100]` (`RSK-010`) |
| `TC-SWAND-001` | Sellwand | Create & use sellwand with `uses: 0` | Normalized / breaks cleanly | Fixed in `1.3.7` — cannot wrap to `-1` & rejects stacked wands (`RSK-019`) |
| `TC-AUTO-001` | Autosell | Player has `nextgens.autosell.inv.5` | Sells every `5s` | Fixed in `1.3.7` — uses lowest positive `nextgens.autosell.inv.<n>` (`RSK-016`) |
| `TC-SHOP-001` | Shop | Buy gen with full inventory | Charged & queued in `data.yml` | Verified in source |
| `TC-GUI-001` | Bulk Upgrade | Right-click maxed/unaffordable gen | Stops cleanly | Fixed in `1.3.7` — registered before 1-tick start (`RSK-009`) |
| `TC-GUI-002` | View Self | Player runs `/gens view` (no arg) | Opens own gen list | Fixed in `1.3.7` — opens sender's view (`RSK-014`) |
| `TC-USER-001` | Settings Save | Toggle setting & restart | Setting persists | Fixed in `1.3.7` — async `saveUser` (`RSK-012`) |
| `TC-USER-002` | Trust | `/gens trust add <friend>` | Friend can upgrade/repair | Verified in source |
| `TC-REF-001` | Refunds | Login with pending `items.<uuid>` | Fills free slots, keeps overflow | Verified in source |
| `TC-HOLO-001` | Holograms | Only DecentHolograms installed | Starts with DH, no FH error | Verified in source |
| `TC-DISC-001` | Discord | Blank URL event fires | Silently skipped | **FAILS** — retries 3× & warns |
| `TC-HOOK-001` | Skyblock | Leave island on SSB2 w/ gen on other world | Removes only island gens | Fixed in `1.3.7` — island-scoped + lazy cleanup (`RSK-008`) |
| `TC-HOOK-002` | PAPI | Parse `%nextgens_total_generator%` with `null` player | Returns count | Fixed in `1.3.7` — global placeholders run first (`RSK-011`) |
| `TC-HOOK-003` | DeluxeSellwands | Price handler on non-sellable item | Returns `null` | Fixed in `1.3.7` — null-safe boxed `Double` (`RSK-027`) |
| `TC-API-001` | API | Call `GeneratorAPI#giveGenerator(uuid, id)` | Queues in `RefundManager` | Verified in source |
| `TC-CMD-001` | Pickup | `/pickupgens` with `broken-pickup: false` | Skips corrupted gens | Verified in source |
| `TC-CMD-002` | RemMult | `/gens removemultiplier <p> 1` | Sender receives decrease message | Fixed in `1.3.7` — key renamed to `multiplier-decrease` (`RSK-013`) |
