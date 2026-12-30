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

All `55` keys under `messages.*` in bundled `config.yml` (lines 370–488):

- **Core/Errors**: `no-permission`, `reload`, `not-owner`, `no-upgrade`, `transaction-failed`, `not-enough-money` (`{money}`, `{upgradecost}`, `{remaining}`), `max-gen`, `target-not-found`, `not-int`, `invalid-gen`, `invalid-user`, `invalid-target`, `no-sell`, `no-permission-gen`, `invalid-world`, `too-close`, `console-usage` (`{command}`).
- **Generators**: `give-gen`, `receive-gen`, `pending-refund` (`{generators}`, `{slots}`), `gen-purchase`, `pickup-broken`, `pickup-gens`, `force-pickup`, `pickup-in-progress` (`{player}`), `remove-all`, `upgrade-total-spent`.
- **Max Slots**: `add-max`, `max-added`, `remove-max`, `max-removed`, `reset-max`, `max-resetted`.
- **Multipliers**: `multiplier-increase`, `increased-multiplier`, `multiplier-decrease`, `decreased-multiplier`, `set-multiplier`, `multiplier-set`.
- **Corruption & Repair**: `global-repair`, `player-repair`, `gens-repaired`, `corrupt-gens`, `fix-all`, `fix-empty`.
- **Sellwands / Worth / Cashback**: `sellwand-broke`, `sellwand-give`, `sellwand-receive`, `sellwand-failed`, `sellwand-same-chunk`, `item-worthless`, `item-worth`, `cashback`.
- **Events**: `invalid-event`, `no-event`, `event-is-running`, `event-start`, `event-stop`.
- **Trust**: `add-member`, `player-added`, `not-member`, `remove-member`, `already-member`, `player-removed`, `self-add`, `member-list`.
- **Help**: `help-normal`, `help`.

## Discrepancies & Unused Keys
- ~~**`messages.multiplier-decrase` (YAML) vs `messages.multiplier-decrease` (Java)** — sender gets no message on `/gens removemultiplier`!~~ *(Fixed in `1.3.7`.)*
- ~~**`messages.invalid-target`** — referenced in `TrustCommand.java`, **absent** in default `config.yml`!~~ *(Added to `config.yml` in `1.3.7`.)*
- **Unused keys**: None among `messages.global-reset` (`/gens resetmax all`), `messages.global-repair` (`/gens repair all`), and `messages.give-all` (`/gens give all`) as of `1.3.7`.
- **Hardcoded fallback strings outside YAML**: `TrustCommand` empty-list placeholders (`"&cNo members"`, `"&cNo one added you"`) and `RefundManager` fallback `DEFAULT_REMINDER` *(console usage moved to `messages.console-usage` in `1.3.7`)*.
