---
id: GD-006
title: Reward Balancing
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/config.yml
  - src/main/java/com/muhammaddaffa/nextgens/utils/Utils.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/PlayerJoinListener.java
related_documents:
  - ../02-FUNCTIONAL-DESIGN/15-rewards-system.md
---

# Reward Balancing

- **First-Join Grant**: `3 × wheat_generator` (shop value `$150`) + `eco give {player} 500` (`$500` cash) = **`$650` starting value** (enough to buy 13 more T1 generators or upgrade all 3 toward T4).
- **Cashback Economics**: Highest positive `nextgens.cashback.<n>` returns $n\%$ of upgrade and repair fees immediately via `VaultEconomy.deposit()`. At `n = 10` (10%), upgrading T1→T24 refunds `$16.4M` (with T23 bug). At `n >= 100`, net cost becomes `<= $0`.
- **Event Rewards**: `events.yml` rotates `9` automatic events (`2x_sell`, `1x_upgrade`, `2x_speed`, `2x_drop`, `3m_mixed_up`, `1_5x_sell`, `2x_upgrade`, `1_5x_speed`, `3x_drop`) plus `1` command-only event (`5m_mixed_up`) every `900s` (15m) for `60s–300s`.
- **Drop Command Rewards**: Supported per drop (`commands: []`), unused in bundled defaults.
