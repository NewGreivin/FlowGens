---
id: FD-REW-015
title: Rewards System
status: partially_verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/PlayerJoinListener.java
  - src/main/java/com/muhammaddaffa/nextgens/utils/Utils.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/Drop.java
related_documents:
  - ../05-GAME-DESIGN/06-reward-balancing.md
---

# Rewards System

NextGens has **no** daily rewards, login streaks, crates, or milestone reward GUI (`NOT IMPLEMENTED`). Three reward mechanisms exist:

1. **First-Join Starter Rewards (`PlayerJoinListener`)**: On `!player.hasPlayedBefore()`, gives `first-join-generator.amount` (`3`) of `first-join-generator.generator` (`wheat_generator`) via `RefundManager` and runs `first-join-generator.commands` (default: `eco give {player} 500`) as console. *(Runs at `EventPriority.MONITOR`.)*
2. **Permission Cashback (`Utils#performCashback()`)**: Refunds highest positive integer `nextgens.cashback.<n>` percent of cost on single/bulk generator upgrades and repairs (fires `PlayerCashbackEvent`). *(Not called on `/genshop` purchases! Uncapped >100% exploit!)*
3. **Custom Drop Console Commands (`Drop#spawn()`)**: Every generator drop can execute console commands (`commands: []`) replacing `{x}`, `{y}`, `{z}`, `{world}`, `{world_lower}`, `{player}` — usable for keys, tokens, XP, or external rewards. *(None configured in default generators.)*
