---
id: FND-007
title: Project Glossary
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/Generator.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/ActiveGenerator.java
  - src/main/java/com/muhammaddaffa/nextgens/events/Event.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
related_documents:
  - ../14-TECHNICAL-REFERENCE/10-documentation-glossary.md
---

# Project Glossary

| Term | Definition in NextGens | Primary Code Symbol |
|---|---|---|
| **Generator (Definition)** | Immutable template loaded from `generators.yml` or `generators/*.yml` defining display name, interval, item, drops, upgrade target/cost, corruption flags, online-only override, and requirements. | `Generator` (record) |
| **Active Generator** | Live instance of a placed generator bound to an owner `UUID`, world `Location`, mutable `Generator` definition, production `timer`, and `corrupted` state. | `ActiveGenerator` |
| **Drop** | Weighted output entry belonging to a `Generator`, holding optional `ItemStack`, optional `sell-value` (`dropValue`), `chance` weight, and console `commands`. | `Drop` (record) |
| **Corruption ("Power Outage")** | Broken state on an `ActiveGenerator` halting production and optionally showing a hologram until repaired for `fixCost` (or via admin repair). | `ActiveGenerator#isCorrupted()`, `CorruptionTask` |
| **Global Event** | Timed server-wide modifier (`SELL_MULTIPLIER`, `GENERATOR_UPGRADE`, `GENERATOR_SPEED`, `DROP_MULTIPLIER`, `MIXED_UP`, or `CUSTOM`). | `Event`, `EventManager` |
| **World Boost** | Per-world configuration supplying additive `sell-multiplier`, percentage `speed-multiplier`, additive `drop-multiplier`, and optional `whitelist-generator`. | `WorldBoostSettings`, `WorldBoostCache` |
| **Bonus Max** | Extra generator placement slots stored per player in `nextgens_user.bonus`, added to base/permission limit before `player-generator-limit`. | `User#getBonus()`, `UserManager#getMaxSlot()` |
| **Trust / Member** | Player `UUID` granted permission to break, upgrade, or repair another user's generators (stored in `nextgens_user.member_set`). | `User#getMemberSet()`, `TrustCommand` |
| **Sellwand** | Special item stamped with 5 `nextgens_sellwand_*` PDC keys that sells container contents with a multiplier and tracked uses/statistics. | `SellwandManager`, `SellwandData` |
| **Autosell** | Automated selling either periodically over player inventory (`AutosellManager`) or immediately on generator drop generation (`GeneratorTask`). | `Autosell`, `AutosellManager` |
| **Cashback** | Permission-based percentage refund (`nextgens.cashback.<int>`) deposited back to player after single/bulk upgrades and repairs. | `Utils#performCashback()` |
| **Pending Refund** | Persistent queue entry under `items.<uuid>` in `data.yml` representing generator IDs that could not fit in inventory or were issued while offline. | `RefundManager` |
| **ChunkCoord** | Immutable `(world, x, z)` chunk key used to lazily load generators when chunks enter memory. | `ChunkCoord` (record) |
| **PDC** | Bukkit `PersistentDataContainer` used to tag generator items, drop values, and sellwands via 7 `NamespacedKey` constants on `NextGens`. | `NextGens.java:71-78` |
| **MDLib** | Shaded internal library (`com.muhammaddaffa:MDLib:2.4.9`) providing scheduling, config, GUIs (`FastInv`), commands (`RoutedCommand`), Vault wrapper, and utilities. | `pom.xml:231-235` |
| **Folia** | Regionized multithreaded Paper fork requiring region/entity-owned scheduling (`folia-supported: true`). | `plugin.yml:10` |
