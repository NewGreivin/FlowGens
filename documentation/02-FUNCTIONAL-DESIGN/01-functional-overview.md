---
id: FD-001
title: Functional Overview
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 02-feature-catalog.md
  - 03-module-catalog.md
  - 21-feature-limitations.md
---

# Functional Overview

NextGens implements a closed-loop **Minecraft Gens/Tycoon gameplay economy** structured around **20 verified technical modules** (`MOD-*`) and **32+ distinct functional features** (`FEAT-*`).

## End-to-End Functional Flow

```mermaid
flowchart LR
    Acquire["Acquire Generator\n(/genshop, /gens give,\nFirst Join, Refund Queue)"]
    Place["Place Block\n(Max Slot, Perms, World,\nDistance, Requirements)"]
    Produce["Passive Production\n(GeneratorTask 5-tick loop,\nWorld Boosts, Active Event)"]
    Corrupt["Corruption Wave\n(CorruptionTask, NotifyTask,\nHologram Alert)"]
    Repair["Repair Outage\n(FixInventory /repairgens\n/gens repair)"]
    Collect["Drop / Auto-Sell\n(Ground Item, Console Cmds,\nGens Autosell)"]
    Sell["Monetize Items\n(/sell, Hand-Sell, Sellwand,\nInventory Autosell)"]
    Upgrade["Upgrade Tier\n(Single GUI / Direct /\nBulk /upgradegens)"]
    Trust["Share Access\n(/gens trust add/remove/list)"]

    Acquire --> Place --> Produce
    Produce --> Collect --> Sell --> Upgrade --> Produce
    Produce --> Corrupt --> Repair --> Produce
    Place -.-> Trust
    Upgrade -.->|Cashback| Sell
    Repair -.->|Cashback| Sell
```

## Implemented vs. Absent Template Domains

| Functional Domain | Document | Implementation Status |
|---|---|---|
| Generator System & Types | `04-generator-system.md`, `05-generator-types.md` | `VERIFIED` (28 bundled tiers) |
| Generator Management & Trust | `06-generator-management.md` | `VERIFIED` |
| Generator Upgrades & Progression | `07-generator-upgrades.md`, `08-generator-progression.md` | `VERIFIED` |
| Resource Production & Collection | `09-resource-production.md`, `10-resource-collection.md` | `VERIFIED` (drops + autosell) |
| Storage System | `11-storage-system.md` | `NOT IMPLEMENTED` (except overflow refund queue) |
| Economy System | `12-economy-system.md` | `VERIFIED` (Vault + Worth + Multipliers + Sellwands) |
| Shop System | `13-shop-system.md` | `VERIFIED` (`/genshop` GUI) |
| Player Progression | `14-player-progression.md` | `PARTIALLY VERIFIED` (tier upgrades, slots, multipliers; no XP/prestige/reborn built-in) |
| Rewards System | `15-rewards-system.md` | `PARTIALLY VERIFIED` (first-join starter + cashback + drop commands; no daily/milestone rewards) |
| Boosters System | `16-boosters-system.md` | `PARTIALLY VERIFIED` (global events + world boosts + user/perm multipliers; no consumable boosters) |
| Quests & Missions | `17-quests-and-missions.md` | `NOT IMPLEMENTED` |
| Leaderboards | `18-leaderboards.md` | `NOT IMPLEMENTED` |
| Player Profiles | `19-player-profiles.md` | `PARTIALLY VERIFIED` (`User` data model + `/genssettings` + `/gens view`; no profile GUI) |
| Admin Management | `20-admin-management.md` | `VERIFIED` |
