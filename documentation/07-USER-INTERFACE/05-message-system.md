---
id: UI-005
title: Message System
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/utils/ConfigMessage.java
  - src/main/java/com/muhammaddaffa/nextgens/utils/VisualAction.java
  - src/main/java/com/muhammaddaffa/nextgens/utils/FormatBalance.java
related_documents:
  - ../08-CONFIGURATION/07-messages-configuration.md
---

# Message System

NextGens delivers player-facing messages through three mechanisms:
1. **MDLib `Config#sendMessage()`**: Standard path for `messages.*` entries in `config.yml` (supports `&` legacy colors, `#RRGGBB` hex, and `Placeholder` objects).
2. **`ConfigMessage`** (`utils/ConfigMessage.java`): Wraps either a single `String` or `List<String>` from YAML (used for `corruption.broadcast` and `corruption.notify.messages`). *(Note: adds `null` if key missing.)*
3. **`VisualAction`** (`utils/VisualAction.java`): Sends a bundle of up to 4 feedback channels from a `ConfigurationSection`:
   - `titles.enabled` (`title`, `sub-title`)
   - `messages.enabled` (`message` list)
   - `action-bar.enabled` (`message`)
   - `sound.enabled` (`PlayableSound`)

## Number Formatting (`FormatBalance.java`)
Maps thresholds up to `10^18` (`K`, `M`, `B`, `T`, `Q`, `Qi`) using a shared `static final` `NavigableMap`, with up to 1 decimal place when truncated value `< 100`. Input type is `long`, covering the full `Long.MIN_VALUE..Long.MAX_VALUE` range (`-9.2Qi..9.2Qi`).
