---
id: FD-PROF-019
title: Player Profiles & Settings
status: partially_verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/users/models/User.java
  - src/main/java/com/muhammaddaffa/nextgens/users/UserManager.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/PlayerSettingsCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/PlayerSettingsInventory.java
related_documents:
  - 06-generator-management.md
  - ../04-DATABASE/04-player-data.md
---

# Player Profiles & Settings (`MOD-USER-001`)

NextGens has **no** standalone profile inspection GUI or `/profile` command (`NOT IMPLEMENTED`). Instead, player profile state is held in `User` (`nextgens_user` table) and surfaced through `/genssettings`, `/gens view`, and PlaceholderAPI.

## `User` Model Fields (`users/models/User.java`)

| Field | Type | Default | Persisted? | Description |
|---|---|---|---|---|
| `uuid` | `UUID` | required | Yes (`uuid`) | Player identifier. |
| `bonus` | `int` | `0` | Yes (`bonus`) | Extra generator placement slots. |
| `multiplier` | `double` | `0.0` | Yes (`multiplier`) | Personal additive sell multiplier. |
| `earnings` | `double` | `0.0` | Yes (`earnings`) | Lifetime sell revenue. |
| `itemsSold` | `int` | `0` | Yes (`items_sold`) | Lifetime items sold count. |
| `normalSell` | `int` | `0` | Yes (`normal_sell`) | Count of `/sell` / hand-sell / inv-autosell transactions. |
| `sellwandSell` | `int` | `0` | Yes (`sellwand_sell`) | Count of sellwand transactions. |
| `toggleCashback` | `boolean` | `true` | Yes (`toggle_cashback`) | Cashback chat notification toggle. |
| `toggleInventoryAutoSell` | `boolean` | `false` | Yes (`toggle_inventory_sell`) | Inventory autosell toggle. |
| `toggleGensAutoSell` | `boolean` | `false` | Yes (`toggle_gens_sell`) | Generator autosell toggle. |
| `interval` | `int` | `0` | No (runtime) | Elapsed seconds counter for `AutosellManager`. |
| `memberSet` | `Set<UUID>` | empty | Yes (`member_set`, `;`-joined) | Trusted player UUIDs. |
| `invitationMap` | `Map<User, Long>` | empty | No (runtime) | 60s invite expiration map (**unused** by `TrustCommand`). |

## Player Settings GUI (`/genssettings`)
- Permission: `nextgens.settings`. Config: `gui/settings_gui.yml`.
- Item types: `toggle_cashback` (no perm), `toggle_inventory_autosell` (checks `Autosell#hasAutosellInventoryPermission`), `toggle_gens_autosell` (checks `Autosell#hasAutosellGensPermission`), `DUMMY`.
- **Persistence Bug (`RSK-012`)**: `PlayerSettingsInventory` **never calls `userRepository.saveUser(user)`** after toggling, so changes are lost on restart unless another action (like a sale or trust edit) triggers `saveUser(user)`!
