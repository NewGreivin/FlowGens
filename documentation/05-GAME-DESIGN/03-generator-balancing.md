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

## Key Balancing Anomalies in Bundled YAML (`VERIFIED`)

| Tier | Issue | Impact |
|---|---|---|
| `slime_generator` (T21) | Drop `'1'` `sell-value` is **`40`** instead of `$3,600`! | Expected drop value plummets to `$2,410` (worse than T19 `fire_coral_generator` at `$2,500`!). |
| `netherite_generator` (T23) | `upgrade-cost: 10000` (lore `$50M`), `corrupted.cost: 5000` (lore `$50M`). | Upgrading T23 → T24 costs `$10,000` instead of `$50,000,000` (5,000× cheaper!). |
| `anchor_generator` (T24) | `corrupted.cost: 5000` (lore `$50M`). | Endgame repair is virtually free (10,000× cheaper than lore). |
| `omega_generator`, `snow_generator` | `corrupted.cost: 5000` (lore `$50M`). | Same copy-paste bug as T23/T24. |
| `melon_generator` (T2) | Drop `'1'` actual `32` vs lore `$20`. | Pays 60% more than advertised. |
| `coal_generator` (T4) | Drop `'1'` actual `60` vs drop lore `$160`. | Drop item advertises 2.67× higher value than actual payout. |
| `tube_coral_generator` (T16) | `corrupted.cost: 500000` vs lore `$250,000`. | Repairs cost 2× more than advertised. |
| `space_generator` | Drop `'0'` (`5600`) & Drop `'1'` (`4800`) swapped vs lore (`$4800`/`$5600`). | Common drop pays more than rare condensed drop! |
| `lapis` → `diamond` (T8→T9) | Jump from `$250` upgrade cost (T7→T8) to `$4,000` (16× jump). | Sharp early-mid progression spike. |

## Payback Time (ROI) Examples (No Multipliers)
- **T1 Wheat** (`$50` shop): $E[V] = 0.75(8) + 0.25(16) = \$10$ per `20s` → **`100s` (1.67m)** payback.
- **T5 Iron** (`$400` shop): $E[V] = 0.75(60) + 0.25(80) = \$65$ per `20s` → **`123s` (2.05m)** payback.
- **T10 Emerald** (`$10,000` shop): $E[V] = 0.75(320) + 0.25(400) = \$340$ per `20s` → **`588s` (9.8m)** payback.
- **T15 Glowstone** (`$500,000` shop): $E[V] = 0.75(720) + 0.25(800) = \$740$ per `20s` → **`13,514s` (3.75h)** payback.
- **T24 Anchor** (`$200,000,000` shop): $E[V] = 0.75(4400) + 0.25(4800) = \$4,500$ per `20s` → **`888,889s` (~10.3 days!)** payback — far slower than upgrading T23→T24 for `$10,000`!
