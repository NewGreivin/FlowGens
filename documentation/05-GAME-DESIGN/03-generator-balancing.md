---
id: GD-003
title: Generator Balancing Analysis
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/generators.yml
  - src/main/resources/shop.yml
  - src/main/java/com/muhammaddaffa/nextgens/generators/Generator.java
related_documents:
  - ../02-FUNCTIONAL-DESIGN/05-generator-types.md
  - 05-pricing-model.md
---

# Generator Balancing Analysis (Bundled Defaults)

All 28 bundled generators use a flat **`20s` interval** and integer drop weights `60` (75% basic) / `20` (25% condensed). Expected gross value per cycle: $E[V] = 0.75 \times V_0 + 0.25 \times V_1$.

## Key Balancing Anomalies Resolved in `1.3.7` (`VERIFIED`)

| Tier | Previous Anomaly | `1.3.7` Resolution |
|---|---|---|
| `slime_generator` (T21) | Drop `'1'` `sell-value` was `40` instead of `$3,600`. | Fixed to `3600` ($E[V] = \$3,300$). |
| `netherite_generator` (T23) | Typo `"Nethrite"`, `upgrade-cost: 10000`, `corrupted.cost: 5000`. | Fixed to `"Netherite Generator"`, `upgrade-cost: 50000000`, `corrupted.cost: 37500000` (25% of `$150M`, matching `shop.yml`). |
| `anchor_generator` (T24) | `corrupted.cost: 5000` (lore `$50M`). | Fixed to `50000000` (25% of `$200M`). |
| `omega_generator`, `snow_generator` | `corrupted.cost: 5000` (lore `$50M`); `snow` drop `'1'` `5600` vs `$6000`. | Fixed `corrupted.cost` to `50000000`; `snow` drop `'1'` to `6000` and lore/tiers aligned. |
| `melon_generator` (T2) | Drop `'1'` `32` vs lore `$20`. | Fixed to `20` (matching lore, `shop.yml`, and T3 drop `'0'`). |
| `coal_generator` (T4) | Drop `'1'` item lore `$160` vs actual `60`. | Fixed drop `'1'` lore to `$60`. |
| `tube_coral_generator` (T16) | `corrupted.cost: 500000` vs lore `$250,000`. | Fixed to `250000` (25% of `$1M`, matching lore & `shop.yml`). |
| `space_generator` & `earth_generator` | `space` drops `'0'`/`'1'` swapped (`5600`/`4800`); copy-pasted Nether Star lore & Tier `24`. | Fixed `space` drops to `4800`/`5600` and aligned Tiers `26`/`28` & drop names. |
| `lapis` → `diamond` (T8→T9) | Jump from `$250` upgrade cost (T7→T8) to `$4,000` (16× jump). | Intentional progression curve step (unchanged). |

## Payback Time (ROI) Examples (No Multipliers)
- **T1 Wheat** (`$50` shop): $E[V] = 0.75(8) + 0.25(16) = \$10$ per `20s` → **`100s` (1.67m)** payback.
- **T5 Iron** (`$400` shop): $E[V] = 0.75(60) + 0.25(80) = \$65$ per `20s` → **`123s` (2.05m)** payback.
- **T10 Emerald** (`$10,000` shop): $E[V] = 0.75(320) + 0.25(400) = \$340$ per `20s` → **`588s` (9.8m)** payback.
- **T15 Glowstone** (`$500,000` shop): $E[V] = 0.75(720) + 0.25(800) = \$740$ per `20s` → **`13,514s` (3.75h)** payback.
- **T24 Anchor** (`$200,000,000` shop): $E[V] = 0.75(4400) + 0.25(4800) = \$4,500$ per `20s` → **`888,889s` (~10.3 days!)** payback without multipliers.
