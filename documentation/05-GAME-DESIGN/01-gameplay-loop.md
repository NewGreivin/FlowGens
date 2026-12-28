---
id: GD-001
title: Core Gameplay Loop
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/config.yml
  - src/main/resources/generators.yml
  - src/main/resources/events.yml
  - src/main/resources/shop.yml
related_documents:
  - 02-progression-system.md
  - 03-generator-balancing.md
  - 04-economy-balancing.md
---

# Core Gameplay Loop

```mermaid
flowchart LR
    Join["First Join\n(3x Wheat Gen + $500)"] --> Place["Place Generators\n(up to 10 default slots)"]
    Place --> Wait["Wait 20s Base Cycle\n(reduced by events/world boost)"]
    Wait --> Drop["Collect Drop\n(75% Basic / 25% Condensed)"]
    Drop --> Sell["Sell for Cash\n(/sell, Hand-Sell, Sellwand, Autosell)\n× Additive Multipliers"]
    Sell --> Reinvest{"Reinvest Profit"}
    Reinvest -->|Buy More| Shop["/genshop\n(Expand Slots)"]
    Reinvest -->|Upgrade Tier| Up["Shift+Right / /upgradegens\n(T1 → T24)"]
    Shop --> Place
    Up --> Place
    Wait -.->|Every 180m| Outage["Power Outage\n(10% Sampled)"]
    Outage --> Repair["Repair\n(Pay fixCost → Cashback)"]
    Repair --> Wait
```

- **Short Loop (seconds–minutes)**: Wait 20s → drops spawn (or auto-sell) → sell via `/sell` / hand-sell / sellwand → upgrade or buy more generators.
- **Medium Loop (15–30 minutes)**: Rotating global events every `900s` (15m) incentivize active play during `2x_sell`, `2x_speed`, `2x_drop`, `2x_upgrade`, or `mixed_up`.
- **Long Loop (hours–days)**: Every `180m` (3h), corruption outages act as a money sink on active generator bases (currently impaired by `CorruptionTask` broadcast bug). Players scale from `wheat_generator` (`$50`, `$8–$16`/drop) up to `anchor_generator` (`$200M`, `$4,400–$4,800`/drop).
