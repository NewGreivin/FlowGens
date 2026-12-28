---
id: DEV-003
title: Naming Conventions
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 04-package-conventions.md
---

# Naming Conventions

| Construct | Observed Pattern | Examples |
|---|---|---|
| Manager | `<Domain>Manager` | `GeneratorManager`, `EventManager`, `SellManager`, `RefundManager`, `HologramManager` |
| Repository | `<Domain>Repository` | `UserRepository` |
| Listener | `<Subject>Listener` | `GeneratorBreakListener`, `HandSellListener`, `SellwandListener`, `BentoListener`, `SSB2Listener` |
| Top-level Command | `<Name>Command` | `MainCommand`, `PickupCommand`, `SellCommand`, `ShopCommand`, `WorthCommand` |
| Subcommand | `<Action>Command` | `AddMaxCommand`, `GiveCommand`, `ReloadCommand`, `TrustCommand`, `ViewCommand` |
| GUI Inventory | `<Name>Inventory` | `ShopInventory`, `UpgradeInventory`, `UpgradeGensInventory`, `FixInventory`, `ViewInventory` |
| Task / Runnable | `<Name>Task` | `GeneratorTask`, `CorruptionTask`, `NotifyTask` |
| Helper | `<Domain><Role>Helper` | `GeneratorActionHelper`, `GeneratorFixHelper`, `GeneratorUpdateHelper` |
| Provider | `<Impl>Provider` | `DecentHologramsProvider`, `FancyHologramProvider`, `EventSellMultiplierProvider` |
| Custom Event | `<Domain><Action>Event` | `GeneratorPlaceEvent`, `SellwandUseEvent`, `PlayerCashbackEvent` |
| PDC Keys | Static snake_case fields in `NextGens` | `generator_id`, `drop_value`, `sellwand_global`, `sellwand_multiplier` |
| Config Constants | Static UPPER_SNAKE fields in `NextGens` & `Settings` | `DEFAULT_CONFIG`, `CORRUPTION_ENABLED` |
