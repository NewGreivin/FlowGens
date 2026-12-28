---
id: GD-008
title: Progression Curves
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/generators.yml
  - src/main/resources/shop.yml
related_documents:
  - 03-generator-balancing.md
  - 05-pricing-model.md
---

# Progression Curves (T1–T24 Bundled Chain)

## Expected Drop Value per 20s Cycle vs. Shop Price

```mermaid
xychart-beta
    title "Bundled Generator Expected Value per 20s Cycle ($)"
    x-axis ["T1","T4","T8","T12","T16","T19","T20","T21*","T22","T23","T24"]
    y-axis "Expected $/cycle" 0 --> 5000
    line [10, 45, 180, 500, 1000, 2500, 2900, 2410, 3700, 4100, 4500]
```

*(`T21*` = `slime_generator` dip caused by the `sell-value: 40` typo on drop `'1'`; intended value is `$3,300`.)*

## Shop Cost vs. Corruption Chance
- **Shop cost** scales exponentially from `$50` (T1) to `$200,000,000` (T24) — a `4,000,000×` span.
- **Expected drop value** scales sub-linearly from `$10` (T1) to `$4,500` (T24) — only a `450×` span. Consequently, **later tiers have dramatically longer standalone payback times** (from `1.7 min` at T1 to `~10.3 days` at T24 without multipliers/events).
- **Corruption chance** scales strictly linearly by **`+0.25%` per tier**: `0.25%` (T1) → `6.0%` (T24) → `6.25%` (`omega`, `snow`) → `6.5%` (`space`, `earth`).
