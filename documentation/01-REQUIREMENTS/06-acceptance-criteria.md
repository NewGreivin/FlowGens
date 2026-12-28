---
id: REQ-AC-001
title: Acceptance Criteria
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - docs/refunds.md
  - docs/holograms.md
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellManager.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/helpers/GeneratorActionHelper.java
related_documents:
  - 01-functional-requirements.md
  - ../10-TESTING-QA/09-test-cases.md
---

# Acceptance Criteria (Derived from Current Contract)

| Area | Criterion (Given / When / Then) | Verified Against |
|---|---|---|
| **Refund Delivery** | Given a full inventory, when a player receives 2 stackable wheat gens + 1 pumpkin gen (no existing partial stacks), then all 3 persist in `data.yml`, and reminder reports `{slots}` = `2`. | `RefundManager#deliver()`, `docs/refunds.md` |
| **Refund Partial Stacks** | Given a wheat stack with room for 2 more, when 2 wheat + 1 pumpkin are refunded, then the 2 wheat deliver immediately and only 1 pumpkin (`{slots}` = `1`) stays pending. | `RefundManager#deliver()`, `docs/refunds.md` |
| **Drop on Break** | Given `drop-on-break: true`, when a generator breaks, then it drops at the block location even when inventory has room, bypassing `RefundManager`. | `GeneratorBreakListener`, `docs/refunds.md` |
| **Hologram Selection** | Given `holograms.type: DecentHolograms` and DecentHolograms enabled, when NextGens starts, then DecentHolograms is chosen and FancyHolograms/HolographicDisplays classes are never loaded. | `HologramManager#load()`, `docs/holograms.md` |
| **Hologram Fallback** | Given no supported hologram plugin enabled, when NextGens starts, then it logs a warning and continues running with holograms disabled. | `HologramManager#load()` |
| **Sell Rollback** | Given Vault deposit returns failure or throws `RuntimeException`, when `/sell` or sellwand runs, then cleared inventory slots are restored and `messages.transaction-failed` is sent. | `SellManager#sellInventories()` |
| **Recursive Sell Lock** | Given two overlapping calls targeting the same `Inventory` instance, when `performSell` runs, then the second call returns `null` without double-paying. | `SellManager#activeSales` |
| **Upgrade Atomicity** | Given two simultaneous upgrade clicks on the same generator, when `GeneratorUpdateHelper` runs, then `GeneratorActionHelper#reserve()` lets only one withdraw and upgrade. | `GeneratorActionHelper`, `GeneratorUpdateHelper` |
| **Shutdown Protection** | Given `NextGens.STOPPING == true`, when players try to break or `/pickupgens`, then actions abort to prevent duplication. | `GeneratorBreakListener`, `PickupCommand`, `GeneratorActionHelper#current()` |
| **DB Load Abort** | Given SQL error loading users or chunk index during startup, when `onEnable()` async phase runs, then NextGens disables itself instead of overwriting data. | `NextGens.java:155-158` |
