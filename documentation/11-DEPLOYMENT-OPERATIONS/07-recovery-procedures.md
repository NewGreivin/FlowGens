---
id: OPS-007
title: Recovery Procedures
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
related_documents:
  - 06-backup-procedures.md
  - 08-troubleshooting.md
---

# Recovery Procedures

| Failure Scenario | Recovery Action |
|---|---|
| **Startup disabled: `"Failed to load persistent data"`** | NextGens halted to protect saved data. Check SQL connectivity/corruption in `generators.db` or MySQL credentials, restore DB backup if corrupt, then restart. |
| **Shutdown logged `"Database closed with X unsaved generator changes"`** | Inspect DB connectivity/disk space errors immediately before restarting; recent changes in that window may be missing from SQL. |
| **Missing generator ID in `data.yml` refund queue** | Restore the removed generator section in `generators.yml` (or `generators/*.yml`) and run `/gens reload` — `RefundManager` resumes automatic delivery without losing items. |
| **Corrupted `data.yml` or lost `items.<uuid>`** | Stop server, restore `plugins/NextGens/data.yml` from latest backup, restart. |
| **Broken hologram provider on startup** | Set `holograms.type: DecentHolograms` (or remove invalid provider) and restart — NextGens never disables itself due to hologram provider failures. |
| **Ghost generator after corrupted break (`animation-break: true`)** | Admin runs `/gens view <owner>` and clicks to remove the ghost record (refunding item), or repairs/removes via `/gens removegenerators <owner>`. |
