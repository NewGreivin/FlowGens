---
id: DB-006
title: Economy Data Storage
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/users/UserRepository.java
  - src/main/java/com/muhammaddaffa/nextgens/sellwand/managers/SellwandManager.java
  - src/main/java/com/muhammaddaffa/nextgens/worth/WorthManager.java
related_documents:
  - 02-data-model.md
  - ../02-FUNCTIONAL-DESIGN/12-economy-system.md
---

# Economy Data Storage

NextGens does **not** maintain a transaction log, ledger, or player balance table (`EXTERNAL`: Vault economy stores balances). Economy-related data persisted by NextGens is split across three locations:

| Data | Storage Location | Fields | Notes |
|---|---|---|---|
| **Player Sell Stats & Multiplier** | `nextgens_user` (SQL) | `multiplier` (`DOUBLE`), `earnings` (`DOUBLE`), `items_sold` (`INTEGER`), `normal_sell` (`INTEGER`), `sellwand_sell` (`INTEGER`) | No audit log or timestamps; aggregate totals only. `items_sold` is 32-bit `int` (overflow risk > `2.14B`). |
| **Sellwand State** | ItemStack PDC | `nextgens_sellwand_global`, `nextgens_sellwand_multiplier`, `nextgens_sellwand_uses`, `nextgens_sellwand_total_sold`, `nextgens_sellwand_total_items` | Lives directly on the item (travels in chests/player inventories). |
| **Drop Unit Value** | ItemStack PDC | `nextgens_drop_value` (`DOUBLE`) | Embedded per drop item; multiplied by stack amount on sale. |
| **Item Base Worth Tables** | `worth.yml` (YAML) | `material-worth.*`, `custom-item-worth.*` | Loaded into memory by `WorthManager#load()`. |
| **World Economy Multipliers** | `config.yml` (YAML) | `world-multipliers.<world>.*` | Loaded into `WorldBoostCache`. |

*(Note: No separate `economy_transactions` or `shop_history` table exists.)*
