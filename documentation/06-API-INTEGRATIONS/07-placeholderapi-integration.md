---
id: API-PAPI-001
title: PlaceholderAPI Integration
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/hooks/papi/GensExpansion.java
  - src/main/resources/events.yml
related_documents:
  - 05-dependency-integrations.md
---

# PlaceholderAPI Integration (`GensExpansion`)

Cross-referenced with vendor documentation [Placeholders](https://docs.blocksmith.studio/nextgens/placeholders) (`EXTERNAL`).
- **Identifier**: `nextgens` | **Author**: `NewGreivin` | **Version**: `1.0` (hardcoded) | **`persist()`**: `true`.

> [!WARNING]
> **Null Player Bug (`GensExpansion.java:65`)**: `final User user = this.userManager.getUser(player);` runs unconditionally BEFORE checking which placeholder was requested — passing `player == null` throws `NullPointerException` even for global placeholders (`total_generator`, `corrupt_time`, `event_name`, `event_time`, `event_isactive`).

## Complete Placeholder Catalog (22 Exact + 1 Prefix)

| Placeholder | Case Rule | Return Value / Formatting | Notes / Bugs |
|---|---|---|---|
| `%nextgens_cashback%` | `equalsIgnoreCase` | `Common.digits(Utils.getCashback(player))` | — |
| `%nextgens_statistics_totalsell_formatted%` | `equalsIgnoreCase` | `Utils.formatBalance(user.getTotalSell())` | — |
| `%nextgens_statistics_totalsell%` | `equalsIgnoreCase` | `Common.digits(user.getTotalSell())` | — |
| `%nextgens_statistics_sellwandsell_formatted%` | `equalsIgnoreCase` | `Utils.formatBalance(user.getSellwandSell())` | — |
| `%nextgens_statistics_sellwandsell%` | `equalsIgnoreCase` | `Common.digits(user.getSellwandSell())` | — |
| `%nextgens_statistics_commandsell_formatted%` | `equalsIgnoreCase` | `Utils.formatBalance(user.getNormalSell())` | — |
| `%nextgens_statistics_commandsell%` | `equalsIgnoreCase` | `Common.digits(user.getNormalSell())` | — |
| `%nextgens_statistics_itemsold_formatted%` | `equalsIgnoreCase` | `Utils.formatBalance(user.getItemsSold())` | — |
| `%nextgens_statistics_itemsold%` | `equalsIgnoreCase` | `Common.digits(user.getItemsSold())` | — |
| `%nextgens_statistics_earnings_formatted%` | `equalsIgnoreCase` | `Utils.formatBalance((long) user.getEarnings())` | Truncates double → long |
| `%nextgens_statistics_earnings_string%` | `equalsIgnoreCase` | `String.valueOf((long) earnings)` (`"0"` if non-finite) | Fixed in `1.3.7` (no comma-decimal `Double.parseDouble` bug or `int` overflow). |
| `%nextgens_statistics_earnings%` | `equalsIgnoreCase` | `Common.digits(user.getEarnings())` | — |
| `%nextgens_multiplier%` | `equalsIgnoreCase` | `Common.digits(SellDataCalculator.resolveTotalMultiplier(...))` | Matches payout (uses `player-multiplier-limit` & default `1.0x`) |
| `%nextgens_multiplier_short%` | `equalsIgnoreCase` | `Common.format(SellDataCalculator.resolveTotalMultiplier(...))` | Matches payout |
| `%nextgens_multiplier_raw%` | `equalsIgnoreCase` | `((int) SellDataCalculator.resolveTotalMultiplier(...)) + ""` | Truncates to int |
| `%nextgens_currentplaced%` | `equalsIgnoreCase` | `Common.digits(generatorManager.getGeneratorCount(player))` | — |
| `%nextgens_max%` | `equalsIgnoreCase` | `Common.digits(userManager.getMaxSlot(player))` | — |
| `%nextgens_total_generator%` | `equalsIgnoreCase` | `Common.digits(activeGenerators.size())` | Loaded gens only! |
| `%nextgens_corrupt_time%` | `equalsIgnoreCase` | `TimeUtils.format(CorruptionTask.getTimeLeft())` | — |
| `%nextgens_event_name%` | `equalsIgnoreCase` | `events.placeholders.no-event` or `active-event` (`{display_name}`) | NPE if YAML key missing |
| `%nextgens_event_time%` | `equalsIgnoreCase` | `events.placeholders.no-event-timer` or `active-event-timer` (`{timer}`) | NPE if YAML key missing |
| `%nextgens_event_isactive%` | `equalsIgnoreCase` | `"true"` / `"false"` | Undocumented in vendor summary |
| `%nextgens_statistics_gens_<id>%` | **Case-sensitive** `startsWith` | Count of player's placed generators matching `<id>` (`equalsIgnoreCase`) | Inconsistent prefix case sensitivity |

*(Unrecognized parameters return `null`.)*
