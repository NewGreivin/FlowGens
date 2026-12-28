---
id: QA-005
title: Functional Testing Scenarios
status: unverified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/config.yml
related_documents:
  - 09-test-cases.md
---

# Functional Testing Scenarios (Proposed — Not Executed)

Core end-to-end player/admin flows to execute on a staging server:
1. First join → confirm 3× `wheat_generator` + `$500` (and full-inventory refund path).
2. Place up to `max` generators → confirm `max + 1` blocked.
3. Wait 20s → verify drop spawns with `nextgens_drop_value` PDC and cannot be placed/crafted.
4. Pick up with both `animation-break: false` and `true` (including corrupted generator!).
5. Trigger corruption via `/gens startcorruption` → check hologram, notify message, repair via GUI, `/repairgens` (after enabling!), and `/gens repair <player>` + restart persistence check.
6. Run `/upgradegens` left-click, right-click batch, page switch during batch, close mid-batch, and zero-balance immediate cancel.
7. Run `/sell`, hand-sell (air & block click), sellwand (`uses: 1`, `uses: -1`, `uses: 0`), inventory autosell, and generator autosell (including command-only drop).
8. Toggle `/genssettings`, restart server, confirm whether settings persist.
9. Run `/gens trust add <friend>` (online & unknown name) and test friend break/upgrade/repair.
10. Run `/gens view` (no arg) and `/gens view <player>` with `broken-pickup: false`.
11. Run `/gens reload` while players have GUIs open and active event running.
