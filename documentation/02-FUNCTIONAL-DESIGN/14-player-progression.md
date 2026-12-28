---
id: FD-PROG-014
title: Player Progression
status: partially_verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/users/UserManager.java
  - src/main/java/com/muhammaddaffa/nextgens/users/models/User.java
  - src/main/java/com/muhammaddaffa/nextgens/requirements/impl/PlaceholderRequirement.java
related_documents:
  - 08-generator-progression.md
  - ../05-GAME-DESIGN/02-progression-system.md
---

# Player Progression

NextGens implements **implicit economic progression** rather than a built-in XP/level/prestige/rebirth system:

| Progression Axis | Implemented Mechanism | Status |
|---|---|---|
| **Generator Tiers** | Linear `wheat_generator` (T1) → `anchor_generator` (T24) upgrade chain. | `VERIFIED` |
| **Generator Slots** | `default-max-generator.amount` (`10`) + `nextgens.max.<n>` permission + persistent `user.bonus` (`/gens addmax`, capped by optional `player-generator-limit`). | `VERIFIED` |
| **Sell Multipliers** | Persistent `user.multiplier` (`/gens addmultiplier`/`setmultiplier`) + `nextgens.multiplier.sell.<v>` + sellwands + events + world boosts. | `VERIFIED` |
| **Automation & Cashback** | Permission-gated `nextgens.autosell.inv`, `nextgens.autosell.gens`, `nextgens.cashback.<n>`. | `VERIFIED` |
| **External Prestige / Reborn Gates** | `place-requirements` / `upgrade-requirements` with `PERMISSION` or `PLACEHOLDER` (`PlaceholderAPI`) integrate external level/reborn plugins (e.g., `generators_example.yml` shows `%alonsolevels_levels%`). | `VERIFIED` |
| **Built-in Levels / Prestige / Reborn / Skill Trees** | No level, XP, rebirth, or skill tree classes exist. | `NOT IMPLEMENTED` |
