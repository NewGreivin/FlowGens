---
id: DEV-004
title: Package Conventions
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - ../14-TECHNICAL-REFERENCE/02-package-index.md
---

# Package Conventions

Root package: `com.muhammaddaffa.nextgens`. Feature domains sit directly beneath root, grouped with standard sub-packages:
- `listeners/` — Bukkit event handlers (`generators.listeners`, `database.listeners`, `refund.listeners`, `sell.listeners`, `sellwand.listeners`)
- `listeners/helpers/` — shared listener transaction/visual helpers
- `managers/` — domain registries/coordinators (`generators.managers`, `events.managers`, `sellwand.managers`)
- `models/` — data entities (`users.models`, `sellwand.models`)
- `runnables/` — repeating tasks (`generators.runnables`)
- `impl/` or `imp/` — interface implementations *(note inconsistency: `requirements.impl` vs `hologram.imp`!)*
- `providers/` — strategy implementations (`sell.multipliers.providers`)
- `subcommands/` — `/nextgens` subcommand handlers (`commands.subcommands`)
- `helpers/` — menu utilities (`gui.helpers`)
- `hooks/<plugin>/` — optional third-party plugin integrations (`hooks.bento`, `hooks.papi`, `hooks.ssb2`)
