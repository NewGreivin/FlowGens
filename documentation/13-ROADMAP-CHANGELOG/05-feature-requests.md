---
id: RM-005
title: Feature Requests & Improvement Opportunities
status: inferred
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/config.yml
related_documents:
  - 04-known-issues.md
  - ../02-FUNCTIONAL-DESIGN/21-feature-limitations.md
---

# Referenced Gaps & Potential Improvements (Not Implemented)

> These items are **NOT** formal vendor commitments — they reflect dead config keys, incomplete hints found in the codebase, and obvious remediation opportunities.

- Complete `<player|all>` support referenced in `config.yml` `messages.help` (`global-reset`, `global-repair`, `give-all`).
- Wire `User#invitationMap` (60s invite expiry) into `/gens trust` for mutual consent.
- Wire `Autosell#getAutosellInventoryInterval(player)` into `AutosellManager`.
- Support offline players in admin commands (`OfflinePlayer` lookup by cache/UUID instead of `OnlinePlayerArg`).
- Add `HologramManager#load()` reload support and dynamic command registration.
- Add Folia region/entity scheduling across `GeneratorTask`, `CorruptionTask`, `NotifyTask`, `AutosellManager`, `UpgradeGensInventory`, `PickupCommand`, `ViewInventory`, `SSB2Listener`, `BentoListener`, and particle helpers.
- Add schema versioning & SQLite ↔ MySQL migration command.
- Pre-compute drop weight tables in `Generator` instead of shuffling an `ArrayList` every drop.
