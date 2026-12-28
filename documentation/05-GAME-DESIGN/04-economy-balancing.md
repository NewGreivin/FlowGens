---
id: GD-004
title: Economy Balancing
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellDataCalculator.java
  - src/main/java/com/muhammaddaffa/nextgens/utils/Utils.java
  - src/main/resources/config.yml
  - src/main/resources/events.yml
related_documents:
  - 03-generator-balancing.md
  - ../09-SECURITY-PERFORMANCE/05-economic-exploits.md
---

# Economy Balancing

## Money Faucets (Sources)
1. First-join starter command (`eco give {player} 500`).
2. Generator drops sold via `/sell`, hand-sell, sellwand, inventory autosell, or generator autosell.
3. Additive sell multipliers (events `1.5x`–`2.0x`, permissions, sellwands, user bonus, world boost).
4. `DROP_MULTIPLIER` (`2x`–`3x`), `GENERATOR_SPEED` (`25%`–`50%`), `GENERATOR_UPGRADE` (`+1`–`+2` tiers), and `MIXED_UP` events.
5. `worth.yml` items (default: `stone: 50`, `oak_wood: 50`, `carrot: 10`, custom Wheat: `5`) and optional `ShopGUIPlus` items.
6. Permission cashback (`nextgens.cashback.<n>`) on upgrades and repairs.

## Money Sinks
1. `/genshop` generator purchases (`$50` to `$200,000,000`).
2. Generator upgrades (`$50` to `$50,000,000` — except T23 bug `$10,000`).
3. Corruption repair fees (~25% of shop price for T1–T22; bugged at `$5,000` for T23, T24, `omega`, `snow`).

## Critical Economy Balance Risks
- **`SellDataCalculator` cliff at `1.0`**: Players intentionally stacking `0.9x` (`1.9×` payout) out-earn players at `1.0x` (`1.0×` payout) by **90%**.
- **Uncapped cashback**: `nextgens.cashback.100` makes all upgrades/repairs free; `> 100` prints infinite currency.
- **No sell tax or shop sink beyond generators**: Inflation is controlled primarily by `player-generator-limit`, `player-multiplier-limit` (both disabled by default!), and corruption frequency (`180m`).
- **Default `worth.yml` arbitrage**: Vanilla `stone` (`$50`) and `oak_wood` (`$50`) are 6.25× more valuable than Tier 1 `wheat` (`$8`) if `sell-command: true` without editing `worth.yml`!
