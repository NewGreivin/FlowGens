---
id: CFG-007
title: Messages Configuration
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/config.yml
  - src/main/java/com/muhammaddaffa/nextgens/commands/subcommands/RemoveMultiplierCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/subcommands/TrustCommand.java
related_documents:
  - 03-config-yml.md
---

# Messages Configuration (`config.yml` `messages.*`)

All `54` keys under `messages.*` in bundled `config.yml` (lines 370–487):

- **Core/Errors**: `no-permission`, `reload`, `not-owner`, `no-upgrade`, `transaction-failed`, `not-enough-money` (`{money}`, `{upgradecost}`, `{remaining}`), `max-gen`, `target-not-found`, `not-int`, `invalid-gen`, `invalid-user`, `no-sell`, `no-permission-gen`, `invalid-world`, `too-close`, `console-usage` (`{command}`).
- **Generators**: `give-gen`, `receive-gen`, `pending-refund` (`{generators}`, `{slots}`), `gen-purchase`, `pickup-broken`, `pickup-gens`, `force-pickup`, `pickup-in-progress` (`{player}`), `remove-all`, `upgrade-total-spent`.
- **Max Slots**: `add-max`, `max-added`, `remove-max`, `max-removed`, `reset-max`, `max-resetted`.
- **Multipliers**: `multiplier-increase`, `increased-multiplier`, **`multiplier-decrase`** *(typo! code expects `multiplier-decrease`!)*, `decreased-multiplier`, `set-multiplier`, `multiplier-set`.
- **Corruption & Repair**: `player-repair`, `gens-repaired`, `corrupt-gens`, `fix-all`, `fix-empty`.
- **Sellwands / Worth / Cashback**: `sellwand-broke`, `sellwand-give`, `sellwand-receive`, `sellwand-failed`, `sellwand-same-chunk`, `item-worthless`, `item-worth`, `cashback`.
- **Events**: `invalid-event`, `no-event`, `event-is-running`, `event-start`, `event-stop`.
- **Trust**: `add-member`, `player-added`, `not-member`, `remove-member`, `already-member`, `player-removed`, `self-add`, `member-list`.
- **Help**: `help-normal`, `help`.

## Discrepancies & Unused Keys
- **`messages.multiplier-decrase` (YAML) vs `messages.multiplier-decrease` (Java)** — sender gets no message on `/gens removemultiplier`!
- **`messages.invalid-target`** — referenced in `TrustCommand.java:72` (`!targetPlayer.hasPlayedBefore()`), **absent** in default `config.yml`!
- **Unused keys**: `messages.global-reset`, `messages.global-repair`, `messages.give-all` (no backing commands).
- **Hardcoded strings outside YAML**: `TrustCommand` (`"&cNo members"`, `"&cNo one added you"`), `RefundManager` fallback `DEFAULT_REMINDER`, console usage `"&cUsage: /{command} <player>"` in `PickupCommand`, `SellCommand`, `ShopCommand`.
