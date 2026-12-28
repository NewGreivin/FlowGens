---
id: OPS-006
title: Backup Procedures
status: unverified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
related_documents:
  - ../04-DATABASE/11-data-integrity.md
---

# Backup Procedures (External — No In-Plugin Backup Exists)

Because NextGens has **no built-in backup utility**, back up these paths externally (ideally with server stopped, or using DB-consistent snapshot commands):

| Asset | Path / Target | Notes |
|---|---|---|
| SQLite DB | `plugins/NextGens/generators.db` | Copy while server stopped or use `sqlite3 .backup`. |
| MySQL DB | `mysql.database` | Use `mysqldump --single-transaction`. |
| Pending Refunds & Events | `plugins/NextGens/data.yml` | Critical — contains undelivered generator queues! |
| Configurations | `plugins/NextGens/*.yml`, `generators/`, `gui/` | Preserves economy, generator tiers, menus, webhook URL. |
