---
id: QA-006
title: Regression Testing Focus Areas
status: unverified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - CHANGELOG.md
  - docs/holograms.md
  - docs/refunds.md
  - update_logs/1.0.9.yml
  - update_logs/1.1.0.yml
  - update_logs/1.1.1.yml
related_documents:
  - 01-testing-strategy.md
---

# Regression Testing Focus Areas

Derived from `CHANGELOG.md`, `update_logs/`, and `docs/`:
1. **1.21 Loading & Shutdown** (`1.3.7`): Enable/disable cleanly without errors; update checker stops after shutdown.
2. **Generator Auto-Sell Multipliers** (`1.3.7`, commits `6bacd0e`, `bf537ab`): Verify `GeneratorTask` → `SellManager#sell()` applies player sell multiplier and cap, and skips deposit/removal on payment failure.
3. **Hologram Issue #16** (`docs/holograms.md`): Ensure `DecentHolograms` works solo without `FancyHolograms` installed (no `NoClassDefFoundError`).
4. **Pending Refund Queue** (`docs/refunds.md`): Full inventory, partial stack merge, custom stack limits, offline island removal, shutdown mid-delivery, missing generator ID retention.
5. **Restart Duplication** (`1.0.9`, `1.1.1`): Rapid break/place during server shutdown (`NextGens.STOPPING`) and `GeneratorDupeFixListener` cooldown.
6. **Grindstone & Sponge Protection** (`1.1.0`): Confirm generator items cannot enter grindstone and sponge generators do not absorb water.
7. **Sellwand Protection** (`1.1.1`): Verify players cannot sell containers in another player's protected claim/island.
