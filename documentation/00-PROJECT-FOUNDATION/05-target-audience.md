---
id: FND-005
title: Target Audience
status: inferred
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/config.yml
  - src/main/java/com/muhammaddaffa/nextgens/commands/MainCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/api/GeneratorAPI.java
related_documents:
  - 01-project-overview.md
  - ../01-REQUIREMENTS/04-user-stories.md
---

# Target Audience

| Persona | Role & Goals | Primary NextGens Touchpoints |
|---|---|---|
| **Player (Tycoon Participant)** | Acquires, places, protects, upgrades, repairs, and sells drops from generators; shares access with friends; toggles notifications/auto-sell. | `/genshop`, `/upgradegens`, `/pickupgens`, `/repairgens`, `/sell`, `/worth`, `/genssettings`, `/gens view`, `/gens trust`, hand-sell, sellwands, block interactions. |
| **VIP / Donor Player** | Exercises purchased perks such as higher generator limits, sell multipliers, cashback percentages, and auto-sell automation. | `nextgens.max.<n>`, `nextgens.multiplier.sell.<v>`, `nextgens.cashback.<n>`, `nextgens.autosell.inv.<n>`, `nextgens.autosell.gens`. |
| **Server Administrator / Staff** | Manages player limits, multipliers, events, corruption waves, generator distribution, configuration reloads, and grief recovery. | `nextgens.admin`, `/gens give`, `/gens addmax`, `/gens sellwand`, `/gens startevent`, `/gens startcorruption`, `/gens repair`, `/gens removegenerators`, `/gens reload`, `nextgens.*.others`. |
| **Server Owner / Configurator** | Designs server economy curves, tiers, custom items, GUI layouts, database backend, holograms, and Discord webhooks. | `config.yml`, `generators.yml`, `generators/*.yml`, `shop.yml`, `events.yml`, `worth.yml`, `gui/*.yml`, `webhook.yml`. |
| **Plugin Developer / Integrator** | Extends selling multipliers, hologram providers, or custom behaviors via events and API calls. | `NextGens.getApi()`, `GeneratorAPI`, `api.events.*`, `SellMultiplierRegistry`, `HologramManager#register()`. |

Status: `INFERRED` from command structure, permissions, configuration comments, and public API surfaces (`VERIFIED` touchpoints).
