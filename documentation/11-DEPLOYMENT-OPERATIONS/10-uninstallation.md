---
id: OPS-010
title: Uninstallation Guide
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/GeneratorTask.java
related_documents:
  - 06-backup-procedures.md
---

# Uninstallation Guide

1. Stop the server cleanly so holograms flush (`GeneratorTask.flush()`) and pending writes complete.
2. *(Optional)* Before removal, run `/pickupgens <player>` or `/gens removegenerators <player>` if you want placed blocks cleared or refunded.
3. Back up `plugins/NextGens/` and MySQL tables (`nextgens_generator`, `nextgens_user`) if you may reinstall later.
4. Remove `plugins/NextGens-*.jar`.
5. Delete `plugins/NextGens/` (removes configs, `data.yml`, and `generators.db`) and drop `nextgens_generator` / `nextgens_user` tables if using MySQL.
6. Note: Existing generator/drop/sellwand items already in player inventories retain inert `nextgens:*` PDC tags; if `HolographicDisplays` was installed, verify no leftover broken holograms remain (due to `GeneratorTask.flush()` skip check).
