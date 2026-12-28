---
id: GD-002
title: Progression System Design
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/generators.yml
  - src/main/resources/config.yml
  - src/main/java/com/muhammaddaffa/nextgens/users/UserManager.java
related_documents:
  - 08-progression-curves.md
---

# Progression System Design

Players progress along **four parallel economic vectors**:

1. **Horizontal Expansion (Slot Count)**: Default `10` slots (`default-max-generator.amount`), expanded via `nextgens.max.<n>` permissions (rank perks) and `/gens addmax` bonus slots (e.g., crate/rebirth rewards), optionally capped by `player-generator-limit`.
2. **Vertical Scaling (Generator Tier)**: `24` linked tiers in `generators.yml` (`wheat_generator` → `anchor_generator`). Starting from T1 with `3x wheat_generator` + `$500`, players can buy up to T24 directly in `/genshop` or upgrade placed generators.
3. **Multiplier Scaling**: Additive stacking of user multiplier (`nextgens_user.multiplier`), rank permission (`nextgens.multiplier.sell.<v>`), sellwand multiplier, global event (`SELL_MULTIPLIER`), and world boost (`world-multipliers.<world>.sell-multiplier`), optionally capped by `player-multiplier-limit` (default disabled, limit `5.0`).
4. **Convenience / Automation**: `nextgens.autosell.inv`, `nextgens.autosell.gens`, `nextgens.cashback.<n>`, and sellwands reduce manual clicking as bases grow.
