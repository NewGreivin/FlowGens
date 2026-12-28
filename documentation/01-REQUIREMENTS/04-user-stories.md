---
id: REQ-US-001
title: User Stories
status: inferred
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/commands/MainCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/ShopInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/UpgradeGensInventory.java
related_documents:
  - 01-functional-requirements.md
  - 05-use-cases.md
---

# User Stories (Reconstructed)

> Status: `INFERRED` from implemented commands, GUIs, and event handlers.

| ID | As a... | I want to... | So that... | Related FR |
|---|---|---|---|---|
| `US-001` | New player | Automatically receive starter generator(s) and starting cash on first join | I can immediately enter the tycoon loop without grinding manually | `FR-012` |
| `US-002` | Player | Browse and buy generators in `/genshop` with Vault currency | I can expand my placed generator fleet | `FR-029` |
| `US-003` | Player | Place generators up to my max limit and be protected from griefing/explosions | My investment stays safe while generating drops | `FR-002`, `FR-005` |
| `US-004` | Player | Pick up single generators or run `/pickupgens` / use `/gens view` | I can relocate or reorganize my base without losing generators | `FR-004`, `FR-010`, `FR-011` |
| `US-005` | Player | Never lose generators when my inventory is full or I'm offline | Overflow items queue safely and deliver automatically once I free space | `FR-033` |
| `US-006` | Player | Upgrade generators individually (GUI/direct) or in bulk via `/upgradegens` | I can scale income smoothly across all 28 tiers | `FR-008`, `FR-009` |
| `US-007` | Player | Sell drops via `/sell`, hand-sell, sellwands, or auto-sell toggles | I can efficiently convert production into currency | `FR-022`, `FR-026`, `FR-027`, `FR-028` |
| `US-008` | Player | Check the value of any held item using `/worth` | I know item prices before selling | `FR-024` |
| `US-009` | Player | Repair corrupted generators via shift-right-click or `/repairgens` | I can restore halted production after power outages | `FR-016`, `FR-017` |
| `US-010` | Player | Trust friends via `/gens trust add/remove/list` | Teammates can help upgrade, repair, or manage my generators | `FR-032` |
| `US-011` | VIP player | Benefit from higher max slots, sell multipliers, cashback, and auto-sell | My rank perks accelerate my tycoon progression | `FR-025`, `FR-028`, `FR-030` |
| `US-012` | Player | Toggle cashback messages and auto-sell modes in `/genssettings` | I can customize chat noise and automation | `FR-028` |
| `US-013` | Player | Experience rotating global events and world boosts | Active play feels rewarding and dynamic | `FR-018`, `FR-021` |
| `US-014` | Admin | Give generators/sellwands, adjust max slots/multipliers, and force-remove generators | I can reward, moderate, and support players | `FR-034` |
| `US-015` | Admin | Start/stop global events, trigger corruption waves, repair players' gens, and reload configs | I can operate live server events and tune balancing | `FR-017`, `FR-019`, `FR-034` |
| `US-016` | Server owner | Receive Discord webhook alerts for event starts/ends and view PlaceholderAPI stats | Players stay informed in-game and in Discord | `FR-020`, `FR-036` |
| `US-017` | Developer | Hook into `GeneratorAPI`, custom events, multiplier providers, and hologram providers | I can build custom addons without editing NextGens | `FR-037` |
