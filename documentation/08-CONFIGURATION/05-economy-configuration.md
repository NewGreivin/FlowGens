---
id: CFG-005
title: Economy, Events & Webhook Configuration
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/events.yml
  - src/main/resources/worth.yml
  - src/main/resources/webhook.yml
related_documents:
  - 03-config-yml.md
---

# Economy, Events & Webhook Configuration

## `events.yml`
| Key | Type | Default | Consumer | Notes |
|---|---|---|---|---|
| `events.enabled` | Boolean | `true` | `EventManager#isEnabled()` | Pauses timer when `false`. |
| `events.random` | Boolean | `false` | `EventManager#isRandom()` | Uses buggy `getRandomEvent()` when `true`. |
| `events.wait-time` | Double | `900` | `EventManager` | Cooldown seconds between events. |
| `events.placeholders.no-event` | String | `'&7ɴᴇxᴛ ᴇᴠᴇɴᴛ'` | `GensExpansion` | Shown when inactive. |
| `events.placeholders.no-event-timer` | String | `'&7ᴇᴠᴇɴᴛ ɪɴ: &f{timer}'` | `GensExpansion` | `{timer}` placeholder. |
| `events.placeholders.active-event` | String | `'{display_name}'` | `GensExpansion` | `{display_name}` placeholder. |
| `events.placeholders.active-event-timer` | String | `'&7ᴛɪᴍᴇ ʟᴇғᴛ: &f{timer}'` | `GensExpansion` | `{timer}` placeholder. |
| `events.events.<id>.type` | String | required | `Event#createEvent()` | `sell_multiplier`, `generator_upgrade`, `generator_speed`, `drop_multiplier`, `mixed_up`, `custom`. |
| `events.events.<id>.display-name` | String | required | `Event` | Null causes NPE in `Map.of()`. |
| `events.events.<id>.duration` | Double | required | `Event` | Active duration (seconds). |
| `events.events.<id>.chance` | Double | `65` (code) | `EventManager` | **Inverted check bug!** |
| `events.events.<id>.only-by-command` | Boolean | `false` | `EventManager` | Skip in auto-rotation. |
| `events.events.<id>.start-message` / `end-message` | List<String> | *(7 lines)* | `Event` | `{name}`, `{duration}` / `{next_duration}`. |
| `events.events.<id>.blacklisted_generators` | List<String> | `[]` | `GeneratorTask` | Underscore key name (unlike other kebab-case keys). |
| `events.events.<id>.multiplier` / `tier-amount` / `percentage` / `drop-amount` | Numeric | *(by type)* | `Event` | Type-specific payload. |

## `worth.yml`
- `material-worth.<material>`: double per unit (default: `stone: 50`, `oak_wood: 50`, `carrot: 10`). Matched via `Material.matchMaterial(key.toUpperCase())` (no `Locale.ROOT`).
- `custom-item-worth.<id>.price` (+ `ItemBuilder` keys): double per unit (default: `random-unique-id` Wheat `$5`).

## `webhook.yml`
- `settings.send-interval-ticks` (`60`, clamped `>= 1`), `settings.max-message-per-batch` (`8`, clamped `>= 1`).
- `webhook-event.url` (`''`), `webhook-event.username` (`'NextGens'`), `webhook-event.embed.enabled` (`true`), `.title` (`'NextGens Event'`), `.color` (`'ORANGE'`), `.start-message`, `.end-message`, plus plain-text fallback `webhook-event.start-message` / `end-message`.
