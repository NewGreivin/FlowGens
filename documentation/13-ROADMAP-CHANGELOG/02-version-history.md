---
id: RM-002
title: Version History
status: verified
analysis_status: complete
version: 1.4.0
created: 2026-12-28
updated: 2026-12-30
source_references:
  - CHANGELOG.md
  - update_logs/1.0.9.yml
  - update_logs/1.1.0.yml
  - update_logs/1.1.1.yml
  - update_logs/1.2.2.yml
related_documents:
  - 03-changelog.md
---

# Version History (Available In-Repo Records)

| Version | Source File | Summary |
|---|---|---|
| `1.4.0` *(released, 2026-12-30)* | `CHANGELOG.md` | High-scale global `/pickupgens` & lazy unloaded-chunk cleanup (`nextgens_pending_removals`, `idx_nextgens_generator_owner`), global `/gens repair\|resetmax\|give all`, rebrand to `NewGreivin`, `MDLib 2.4.9`, removal of `bStats`/`UpdateChecker`/`Settings.AUTO_SAVE_ENABLED`, direct `BigDecimal` multipliers, Folia-safe tasks/particles/autosell, `O(1)` user cache, transactional batched user saves, `Qi` suffix, free shop items, and resolution of `RSK-001`–`RSK-030`. |
| `1.3.6` *(released)* | `CHANGELOG.md` | Previous approved release (notes kept externally). |
| `1.3.3` *(referenced)* | `docs/holograms.md` | Referenced in FancyHolograms `NoClassDefFoundError` issue #16 report. |
| `1.2.2` | `update_logs/1.2.2.yml` | Added 1.21.4 support, fixed DB leak, improved DB system, complete modular recode. |
| `1.1.1` | `update_logs/1.1.1.yml` | View GUI pickup info, restart dupe fix, sellwand area check, removed auto-save & save-on-stop, added `/gens removeall <player>` (now `removegenerators`). |
| `1.1.0` | `update_logs/1.1.0.yml` | 1.20.3/1.20.4, AdvancedChests, sellwand vanilla tool fix, `/gens startcorruption`, grindstone fix, `/gens view`, per-gen `online-only`, custom sounds, player gen/multiplier limits, head texture fix, sponge absorb fix. |
| `1.0.9` | `update_logs/1.0.9.yml` | 1.20.2, permission multiplier, inventory & gens autosell, player settings GUI, event chance/`only-by-command`, FabledSkyblock support (since absent from code!), Developer API events, removed toggle cashback cmd. |

*(Versions between `1.2.2` and `1.3.6` have no `update_logs/*.yml` files in this repository.)*
