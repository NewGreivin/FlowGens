---
id: CFG-010
title: Configuration Examples (From Bundled Defaults)
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/config.yml
  - src/main/resources/generators_example.yml
  - src/main/resources/events.yml
  - src/main/resources/webhook.yml
related_documents:
  - 03-config-yml.md
  - 04-generators-configuration.md
---

# Configuration Examples (Verbatim From Repository)

## 1. Enabling `/repairgens` (`config.yml` Workaround)
Bundled `config.yml` omits `enabled: true` under `commands.repair_gens`. To enable `/repairgens`:
```yaml
commands:
  repair_gens:
    enabled: true
    command: repairgens
    aliases: [repairgen, genrepair, gensrepair]
```

## 2. Selecting DecentHolograms (`docs/holograms.md`)
```yaml
holograms:
  type: DecentHolograms
```

## 3. Generator With Requirements (`generators_example.yml:22-32`)
```yaml
  place-requirements: # Either 'place-requirements' or 'upgrade-requirements'
    '0': # Unique identifier, it could be whatever
      type: PERMISSION
      message: "&4&l[!] &cYou need to reach reborn level 2 first in order to place this generator!"
      permission: "tycoon.reborn.2"
    '1':
      type: PLACEHOLDER
      message: "&4&l[!] &cYou need at least level 90 to place this generator!"
      placeholder: "%alonsolevels_levels%"
      value: "90"
```

## 4. World Multiplier Entry (`config.yml:362-368`)
```yaml
world-multipliers:
  example_world:
    sell-multiplier: 2.0
    speed-multiplier: 30 # in percentage
    drop-multiplier: 1
    whitelist-generator:
      - example_generator
```

## 5. Discord Webhook (`webhook.yml:1-17`)
```yaml
settings:
  send-interval-ticks: 60
  max-message-per-batch: 8

webhook-event:
  url: ''
  username: 'NextGens'
  embed:
    enabled: true
    title: 'NextGens Event'
    start-message: 'Event {event-name} has started with the duration of {duration}'
    end-message: 'Event {event-name} has ended. The next event starts in {next-duration}'
    color: 'ORANGE'
  start-message: 'Event {event-name} has started with the duration of {duration}'
  end-message: 'Event {event-name} has ended. The next event starts in {next-duration}'
```
