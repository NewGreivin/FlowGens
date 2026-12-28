---
id: OPS-004
title: Update Guide
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - CHANGELOG.md
related_documents:
  - 03-deployment-guide.md
  - 06-backup-procedures.md
---

# Update Guide

1. Read `CHANGELOG.md` and `update_logs/` for config/behavior changes.
2. Stop the server cleanly so `DatabaseManager#close()`, `refundManager.saveAll()`, and `eventManager.save()` finish flushing.
3. Back up `plugins/NextGens/generators.db` (or MySQL DB), `data.yml`, and all YAML files.
4. Replace the old `NextGens-*.jar` with the new shaded `NextGens-*.jar`.
5. Start the server:
   - If `auto-config-update: true`, `ConfigUpdater` automatically merges new keys into **`config.yml`** (except `sell-options.sound`, `world-multipliers`) and **`events.yml`** (except `events.events`).
   - Manually merge any new keys in `shop.yml`, `worth.yml`, `generators.yml`, `webhook.yml`, and `gui/*.yml` (`ConfigUpdater` does not touch them).
   - `DatabaseManager#createUserTable()` executes 9 `ALTER TABLE` statements to append legacy user columns safely.
6. Check console logs for missing generator IDs warned by `RefundManager` or `GeneratorManager`.
