---
id: CFG-008
title: Configuration Validation
status: partially_verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/hologram/imp/FancyHologramProvider.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/managers/GeneratorManager.java
  - src/main/java/com/muhammaddaffa/nextgens/worth/WorthManager.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellDataCalculator.java
related_documents:
  - 03-config-yml.md
---

# Configuration Validation

NextGens has **no centralized YAML schema validator**. Individual consumers validate selectively:

| Area | Validated? | Observed Gap / Risk |
|---|---|---|
| `FancyHologramProvider` (`billboard`, `alignment`, `scale`, `background`) | **Yes** | Warns and defaults; `parseBackground` misses `.trim()`. |
| `RefundManager` (`items.<uuid>`) | **Yes** | Missing generator IDs retained & warned once. |
| `CorruptionTask` (`corruption.percentage`) | **Yes** | Clamped `[0, 100]`; `corruption.interval` / `notify.interval` NOT validated `> 0`. |
| `DiscordExecute` (`send-interval-ticks`, `max-message-per-batch`) | **Yes** | Clamped `>= 1`; blank URL still starts worker and logs warnings. |
| `AutosellManager` (`inventory-interval`) | **Yes** | Clamped `>= 1`. |
| `GeneratorManager#loadGenerators()` | **Partial** | Truncates `interval` via `getInt`; invalid drop throws `RuntimeException` aborting remaining generators; non-YAML files in `generators/` not filtered. |
| `WorthManager` prices | **No** | Accepts negative, zero, `NaN`, `Infinity`; `toUpperCase()` without `Locale.ROOT`. |
| `ShopInventory` item `cost` | **Yes (`1.3.7`)** | Rejects negative, `NaN`, and `Infinity` (logs warning & skips item); `cost == 0` skips Vault `withdraw(0)`. |
| `SellDataCalculator` `player-multiplier-limit.limit` | **No** | Negative limit can produce negative payouts! |
| `EventManager` (`events.yml`) | **No** | Empty list crashes; `chance: 100` overflows stack; missing `display-name` NPEs. |
| `PermissionRequirement` / `PlaceholderRequirement` | **No** | Missing `permission`/`placeholder`/`value` causes NPE/`IllegalArgumentException`. |
