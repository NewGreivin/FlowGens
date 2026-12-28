---
id: GD-005
title: Pricing Model
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/shop.yml
  - src/main/resources/generators.yml
  - src/main/resources/worth.yml
related_documents:
  - 03-generator-balancing.md
---

# Pricing Model (`shop.yml` vs `generators.yml`)

All prices are **static hardcoded constants** in YAML (no dynamic supply/demand pricing exists).

| Tier | ID | Shop Price | Next Upgrade Cost | Corrupt Fix Cost |
|---|---|---|---|---|
| 1 | `wheat_generator` | `$50` | `$50` | `$12.5` (25%) |
| 2 | `melon_generator` | `$100` | `$100` | `$25` (25%) |
| 3 | `pumpkin_generator` | `$200` | `$100` | `$50` (25%) |
| 4 | `coal_generator` | `$300` | `$100` | `$75` (25%) |
| 5 | `iron_generator` | `$400` | `$100` | `$100` (25%) |
| 6 | `gold_generator` | `$500` | `$250` | `$125` (25%) |
| 7 | `redstone_generator` | `$750` | `$250` | `$187.5` (25%) |
| 8 | `lapis_generator` | `$1,000` | `$4,000` | `$500` (50%) |
| 9 | `diamond_generator` | `$5,000` | `$5,000` | `$1,250` (25%) |
| 10 | `emerald_generator` | `$10,000` | `$15,000` | `$2,500` (25%) |
| 11 | `quartz_generator` | `$25,000` | `$25,000` | `$6,250` (25%) |
| 12 | `gold_nugget_generator` | `$50,000` | `$50,000` | `$12,500` (25%) |
| 13 | `sea_lantern_generator` | `$100,000` | `$150,000` | `$25,000` (25%) |
| 14 | `magma_generator` | `$250,000` | `$250,000` | `$62,500` (25%) |
| 15 | `glowstone_generator` | `$500,000` | `$500,000` | `$125,000` (25%) |
| 16 | `tube_coral_generator` | `$1,000,000` | `$1,500,000` | `$500,000` *(lore `$250k`)* |
| 17 | `brain_coral_generator` | `$2,500,000` | `$2,500,000` | `$625,000` (25%) |
| 18 | `bubble_coral_generator` | `$5,000,000` | `$5,000,000` | `$1,250,000` (25%) |
| 19 | `fire_coral_generator` | `$10,000,000` | `$15,000,000` | `$2,500,000` (25%) |
| 20 | `horn_coral_generator` | `$25,000,000` | `$25,000,000` | `$6,250,000` (25%) |
| 21 | `slime_generator` | `$50,000,000` | `$50,000,000` | `$12,500,000` (25%) |
| 22 | `honey_generator` | `$100,000,000` | `$50,000,000` | `$25,000,000` (25%) |
| 23 | `netherite_generator` | `$150,000,000` | **`$10,000`** *(lore `$50M`)* | **`$5,000`** *(lore `$50M`)* |
| 24 | `anchor_generator` | `$200,000,000` | — (`null`) | **`$5,000`** *(lore `$50M`)* |

*(Note: Total cost to upgrade a single T1 Wheat generator all the way to T24 Anchor with the T23 bug is `$164,465,850` — vs intended `$214,455,850` if T23→T24 were `$50M`.)*
