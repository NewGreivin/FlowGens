---
id: FD-002
title: Complete Feature Catalog
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 03-module-catalog.md
  - ../01-REQUIREMENTS/08-requirements-traceability.md
---

# Complete Feature Catalog

| Feature ID | Name | Actor | Entry Point / Trigger | Module | Status |
|---|---|---|---|---|---|
| `FEAT-GEN-001` | Multi-file Generator Definitions | Owner/System | Boot / `/gens reload` | `MOD-GEN-001` | `VERIFIED` |
| `FEAT-GEN-002` | Generator Placement & Validations | Player | `BlockPlaceEvent` | `MOD-GEN-001` | `VERIFIED` |
| `FEAT-GEN-003` | Generator Drop Placement Ban | System | `BlockPlaceEvent` (`disable-drop-place`) | `MOD-GEN-001` | `VERIFIED` |
| `FEAT-GEN-004` | Generator Pickup & Break Cooldown | Player/Staff | `PlayerInteractEvent` or `BlockBreakEvent` | `MOD-GEN-001` | `VERIFIED` (`animation-break` corrupted bug) |
| `FEAT-GEN-005` | Environmental & Crafting Protection | System | 13 Bukkit events + Slimefun (broken typo) | `MOD-GEN-001` | `PARTIALLY VERIFIED` |
| `FEAT-GEN-006` | Timed Drop Generation | System | `GeneratorTask` (5-tick async + region) | `MOD-GEN-001` | `VERIFIED` (async/lag bugs) |
| `FEAT-GEN-007` | Item, Skull, `item-model` & Command Drops | System | `Drop#fromConfig()`, `Drop#spawn()` | `MOD-GEN-001` | `VERIFIED` |
| `FEAT-GEN-008` | Single Generator Upgrade (Direct / GUI) | Owner/Member | `SHIFT_RIGHT` / `UpgradeInventory` | `MOD-GEN-001` | `VERIFIED` |
| `FEAT-GEN-009` | Bulk Generator Upgrade Menu | Player | `/upgradegens` (`UpgradeGensInventory`) | `MOD-GUI-001` | `VERIFIED` (delay-0 race bug) |
| `FEAT-GEN-010` | Bulk Pickup Command | Player/Staff | `/pickupgens [player]` | `MOD-CMD-001` | `VERIFIED` |
| `FEAT-GEN-011` | First-Join Starter Pack & Commands | New Player | `PlayerJoinEvent` (`!hasPlayedBefore()`) | `MOD-GEN-001` | `VERIFIED` |
| `FEAT-GEN-012` | Placement & Upgrade Requirements | Player | `PermissionRequirement`, `PlaceholderRequirement` | `MOD-REQ-001` | `VERIFIED` |
| `FEAT-CORR-001` | Scheduled Corruption Waves | System/Admin | `CorruptionTask`, `/gens startcorruption` | `MOD-CORR-001` | `PARTIALLY VERIFIED` (broadcast/flag bugs) |
| `FEAT-CORR-002` | Corrupted Generator Reminders | System | `NotifyTask` | `MOD-CORR-001` | `VERIFIED` (async `playSound`) |
| `FEAT-CORR-003` | Single Generator Repair (GUI / Direct) | Player | `SHIFT_RIGHT` on broken gen / `FixInventory` | `MOD-CORR-001` | `VERIFIED` |
| `FEAT-CORR-004` | Bulk & Admin Repair | Player/Admin | `/repairgens`, `/gens repair <player>` | `MOD-CORR-001` | `PARTIALLY VERIFIED` (config/save bugs) |
| `FEAT-EVT-001` | Rotating Global Events (5 active types) | System | `EventManager` (2-tick async timer) | `MOD-EVT-001` | `PARTIALLY VERIFIED` (recursion/chance bugs) |
| `FEAT-EVT-002` | Admin Event Control | Admin | `/gens startevent`, `/gens stopevent` | `MOD-EVT-001` | `VERIFIED` |
| `FEAT-CACHE-001` | Per-World Boost Multipliers & Whitelist | System | `WorldBoostCache`, `WorldSellMultiplierProvider`, `GeneratorWorldDropMultiplier` | `MOD-CACHE-001` | `VERIFIED` |
| `FEAT-ECON-001` | Inventory Selling (`/sell`) | Player/Staff | `/sell [player]` | `MOD-ECON-001` | `VERIFIED` |
| `FEAT-ECON-002` | Item Worth Resolution | System | `GeneratorAPI#getWorth()`, `WorthManager` | `MOD-ECON-001` | `VERIFIED` |
| `FEAT-ECON-003` | Held Item Worth Check | Player | `/worth` | `MOD-ECON-001` | `VERIFIED` |
| `FEAT-ECON-004` | Additive Sell Multiplier Registry & Cap | System | `SellMultiplierRegistry`, `SellDataCalculator` | `MOD-ECON-001` | `PARTIALLY VERIFIED` (cliff bug at `1.0`) |
| `FEAT-ECON-005` | Hand-Sell Full Inventory | Player | `HandSellListener` (`RIGHT` on drop) | `MOD-ECON-001` | `VERIFIED` |
| `FEAT-ECON-006` | Permission Cashback on Upgrade/Repair | Player | `Utils#performCashback()` | `MOD-ECON-001` | `PARTIALLY VERIFIED` (uncapped exploit) |
| `FEAT-SWAND-001` | Persistent PDC Sellwands | Player/Admin | `/gens sellwand`, `SellwandListener` | `MOD-SWAND-001` | `VERIFIED` *(`uses == 0` & stack guards fixed in `1.3.7`)* |
| `FEAT-AUTO-001` | Inventory & Generator Autosell + Settings GUI | Player | `AutosellManager`, `GeneratorTask`, `/genssettings` | `MOD-AUTO-001` | `VERIFIED` *(interval & save fixed in `1.3.7`)* |
| `FEAT-SHOP-001` | Paginated Generator Shop | Player/Staff | `/genshop [player]` (`ShopInventory`) | `MOD-SHOP-001` | `VERIFIED` |
| `FEAT-GUI-002` | Generator List & Pickup View GUI | Player/Staff | `/gens view [player]` (`ViewInventory`) | `MOD-GUI-001` | `PARTIALLY VERIFIED` (self-view & config bugs) |
| `FEAT-USER-001` | Player Data, Limits & Stats Persistence | System | `UserManager`, `UserRepository` | `MOD-USER-001` | `VERIFIED` |
| `FEAT-USER-002` | Generator Trust / Co-op Members | Player | `/gens trust add/remove/list` | `MOD-USER-001` | `VERIFIED` |
| `FEAT-REF-001` | Pending Overflow Generator Delivery Queue | System | `RefundManager`, `RefundListener` | `MOD-REF-001` | `VERIFIED` |
| `FEAT-HOLO-001` | Multi-Provider Hologram Abstraction | System | `HologramManager` + 3 providers | `MOD-HOLO-001` | `VERIFIED` |
| `FEAT-DISC-001` | Async Batched Discord Event Webhooks | System | `DiscordExecute`, `DiscordWebHook` | `MOD-DISC-001` | `VERIFIED` |
| `FEAT-HOOK-001` | Skyblock Cleanup Hooks (SSB2, BentoBox) | System | `SSB2Listener`, `BentoListener` | `MOD-HOOK-001` | `VERIFIED` *(island-scoped in `1.3.7`)* |
| `FEAT-HOOK-002` | PlaceholderAPI Expansion (23 placeholders) | System | `GensExpansion` | `MOD-HOOK-001` | `PARTIALLY VERIFIED` (null NPE, earnings bug) |
| `FEAT-HOOK-003` | External Price/Protection Hooks | System | `WildTools`, `DeluxeSellwands`, `LWC`, `Bolt`, `AdvancedChests`, `ShopGUIPlus` | `MOD-HOOK-001` | `VERIFIED` |
| `FEAT-API-001` | Public `GeneratorAPI` & 11 Events | Developers | `NextGens.getApi()`, `api.events.*` | `MOD-API-001` | `VERIFIED` |
| `FEAT-CMD-001` | Admin Utilities & Config Reload | Admin | `/gens <subcmd>` | `MOD-CMD-001` | `VERIFIED` |
