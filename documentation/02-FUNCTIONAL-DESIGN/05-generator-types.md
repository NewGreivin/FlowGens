---
id: FD-GEN-005
title: Generator Types (Bundled Definitions)
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/generators.yml
  - src/main/resources/generators/elemental_generators.yml
  - src/main/resources/generators/orion_generators.yml
  - src/main/resources/generators_example.yml
related_documents:
  - 04-generator-system.md
  - ../05-GAME-DESIGN/03-generator-balancing.md
---

# Generator Types (28 Bundled Definitions)

NextGens has **no hardcoded generator type subclasses/enums**. Every generator is a data-driven YAML entry parsed into a `Generator` record (`GeneratorManager#loadGenerators()`). The plugin ships **28** bundled generators across **3 YAML files**:
- `generators.yml`: **24** linear progression tiers (`wheat_generator` → `anchor_generator`). (Also contains trailing unused `data: []` on line 2301.)
- `generators/elemental_generators.yml`: **2** standalone endgame generators (`snow_generator`, `earth_generator`).
- `generators/orion_generators.yml`: **2** standalone endgame generators (`omega_generator`, `space_generator`).

All 28 share: `interval: 20` seconds, `corrupted.enabled: true`, 2 drops (`'0'` chance `60`, `'1'` chance `20` skull head texture, both `commands: []`). Because `Generator#getRandomDrop()` uses integer-rounded weights, `60`/`20` produce **75% / 25%** drop odds (never empty).

## Core Chain (`generators.yml` — 24 Tiers)

| # | ID | Block Material | Corrupt Cost | Corrupt Chance | Next Tier | Upgrade Cost | Drop 0 (Mat / Value) | Drop 1 (Condensed / Value) |
|---|---|---|---|---|---|---|---|---|
| 1 | `wheat_generator` | `HAY_BLOCK` | `12.5` | `0.25%` | `melon_generator` | `50` | `WHEAT` / `8` | `16` |
| 2 | `melon_generator` | `MELON` | `25` | `0.5%` | `pumpkin_generator` | `100` | `MELON_SLICE` / `16` | **`32`** *(lore: `$20`)* |
| 3 | `pumpkin_generator` | `PUMPKIN` | `50` | `0.75%` | `coal_generator` | `100` | `PUMPKIN_PIE` / `20` | `40` |
| 4 | `coal_generator` | `COAL_BLOCK` | `75` | `1%` | `iron_generator` | `100` | `COAL` / `40` | **`60`** *(drop lore: `$160`)* |
| 5 | `iron_generator` | `IRON_BLOCK` | `100` | `1.25%` | `gold_generator` | `100` | `IRON_INGOT` / `60` | `80` |
| 6 | `gold_generator` | `GOLD_BLOCK` | `125` | `1.5%` | `redstone_generator` | `250` | `GOLD_INGOT` / `80` | `120` |
| 7 | `redstone_generator` | `REDSTONE_BLOCK` | `187.5` | `1.75%` | `lapis_generator` | `250` | `REDSTONE` / `120` | `160` |
| 8 | `lapis_generator` | `LAPIS_BLOCK` | `500` | `2%` | `diamond_generator` | `4,000` | `LAPIS_LAZULI` / `160` | `240` |
| 9 | `diamond_generator` | `DIAMOND_BLOCK` | `1,250` | `2.25%` | `emerald_generator` | `5,000` | `DIAMOND` / `240` | `320` |
| 10 | `emerald_generator` | `EMERALD_BLOCK` | `2,500` | `2.5%` | `quartz_generator` | `15,000` | `EMERALD` / `320` | `400` |
| 11 | `quartz_generator` | `QUARTZ_BLOCK` | `6,250` | `2.75%` | `gold_nugget_generator` | `25,000` | `QUARTZ` / `400` | `480` |
| 12 | `gold_nugget_generator` | `NETHER_GOLD_ORE` | `12,500` | `3%` | `sea_lantern_generator` | `50,000` | `GOLD_NUGGET` / `480` | `560` |
| 13 | `sea_lantern_generator` | `SEA_LANTERN` | `25,000` | `3.25%` | `magma_generator` | `150,000` | `PRISMARINE_CRYSTALS` / `560` | `640` |
| 14 | `magma_generator` | `MAGMA_BLOCK` | `62,500` | `3.5%` | `glowstone_generator` | `250,000` | `MAGMA_CREAM` / `640` | `720` |
| 15 | `glowstone_generator` | `GLOWSTONE` | `125,000` | `3.75%` | `tube_coral_generator` | `500,000` | `GLOWSTONE_DUST` / `720` | `800` |
| 16 | `tube_coral_generator` | `TUBE_CORAL_BLOCK` | **`500,000`** *(lore: `$250k`)* | `4%` | `brain_coral_generator` | `1,500,000` | `TUBE_CORAL_FAN` / `800` | `1,600` |
| 17 | `brain_coral_generator` | `BRAIN_CORAL_BLOCK` | `625,000` | `4.25%` | `bubble_coral_generator` | `2,500,000` | `BRAIN_CORAL_FAN` / `1,600` | `2,000` |
| 18 | `bubble_coral_generator` | `BUBBLE_CORAL_BLOCK` | `1,250,000` | `4.5%` | `fire_coral_generator` | `5,000,000` | `BUBBLE_CORAL_FAN` / `2,000` | `2,400` |
| 19 | `fire_coral_generator` | `FIRE_CORAL_BLOCK` | `2,500,000` | `4.75%` | `horn_coral_generator` | `15,000,000` | `FIRE_CORAL_FAN` / `2,400` | `2,800` |
| 20 | `horn_coral_generator` | `HORN_CORAL_BLOCK` | `6,250,000` | `5%` | `slime_generator` | `25,000,000` | `HORN_CORAL_FAN` / `2,800` | `3,200` |
| 21 | `slime_generator` | `SLIME_BLOCK` | `12,500,000` | `5.25%` | `honey_generator` | `50,000,000` | `SLIME_BALL` / `3,200` | **`40`** *(lore: `$3,600`!)* |
| 22 | `honey_generator` | `HONEY_BLOCK` | `25,000,000` | `5.5%` | `netherite_generator` | `50,000,000` | `HONEY_BOTTLE` / `3,600` | `4,000` |
| 23 | `netherite_generator` *(typo: "Nethrite")* | `NETHERITE_BLOCK` | **`5,000`** *(lore: `$50M`!)* | `5.75%` | `anchor_generator` | **`10,000`** *(lore: `$50M`!)* | `NETHERITE_INGOT` / `4,000` | `4,400` |
| 24 | `anchor_generator` | `RESPAWN_ANCHOR` | **`5,000`** *(lore: `$50M`!)* | `6%` | `null` | `10,000` *(unused)* | `WITHER_ROSE` / `4,400` | `4,800` |

## Add-on Packs (4 Standalone Tiers)

| File | ID | Material | Corrupt Cost | Corrupt Chance | Drop 0 (Mat / Val) | Drop 1 Val | Lore Mismatches |
|---|---|---|---|---|---|---|---|
| `elemental_generators.yml` | `snow_generator` | `SNOW_BLOCK` | **`5,000`** *(lore: `$50M`)* | `6.25%` | `NETHER_STAR` / **`5,600`** | **`5,600`** | Gen lore Tier `24` (drop lore `27`), Snow `$4,800` vs `5,600`, drop 1 lore `$6,000` vs `5,600`. |
| `elemental_generators.yml` | `earth_generator` | `DRIPSTONE_BLOCK` | `50,000,000` | `6.5%` | `POINTED_DRIPSTONE` / `6,000` | `6,500` | Gen lore Tier `24` (drop lore `28`), gen lore still lists Nether Star drops. |
| `orion_generators.yml` | `omega_generator` | `REINFORCED_DEEPSLATE` | **`5,000`** *(lore: `$50M`)* | `6.25%` | `NETHER_STAR` / `4,800` | `5,600` | Gen lore Tier `24` (drop lore `25`), repair lore `$50M` vs `5,000`. |
| `orion_generators.yml` | `space_generator` | `SCULK_CATALYST` | `50,000,000` | `6.5%` | `NETHER_STAR` / **`5,600`** | **`4,800`** | Gen lore Tier `24` (drop lore `26`), **swapped sell values** vs lore (`4,800`/`5,600`), gen lore still lists Nether Star drops. |

*(Only `wheat_generator` explicitly sets `upgrade-requirements: []`. None of the 28 generators use `place-requirements` or `online-only` overrides in defaults; see `generators_example.yml` for examples.)*
