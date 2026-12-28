---
id: DB-011
title: Backup and Recovery (Persistence Analysis)
status: not_implemented
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
related_documents:
  - ../11-DEPLOYMENT-OPERATIONS/06-backup-procedures.md
  - ../11-DEPLOYMENT-OPERATIONS/07-recovery-procedures.md
---

# Backup and Recovery Mechanisms

> [!IMPORTANT]
> **Automated in-plugin backups**: **`NOT IMPLEMENTED`**. No backup command, file rotation, snapshot task, or restore utility exists in the source code.

## Built-in Recovery Safeguards
1. **Startup Protection**: Failed `loadUsers()` or `loadChunkCoords()` aborts plugin activation (`disablePlugin(this)`) to avoid overwriting saved data with empty state (`NextGens.java:155-158`).
2. **Shutdown Flush & Diagnostics**: `DatabaseManager#close()` runs `flushGeneratorWrites()` synchronously and logs a severe warning if any `pendingGenerators` remain unsaved.
3. **Failed SQL Batch Retention**: On `SQLException`, `writeGeneratorBatch()` rolls back and merges failed writes back via `putIfAbsent`, retrying in 5 seconds (`100` ticks).
4. **Missing Generator Definition Recovery**: `RefundManager` retains unknown generator IDs in `data.yml` (does not discard them), resuming delivery once the definition returns. `GeneratorManager#fixGenerator()` replaces deleted placed generator IDs with the first generator matching the block's `Material`.
5. **External Backup Scope**: Operators must externally back up `plugins/NextGens/generators.db` (or MySQL database), `plugins/NextGens/data.yml`, and YAML configs while the server is stopped or via consistent DB snapshots.
