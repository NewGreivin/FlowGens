---
id: OPS-003
title: Deployment Guide
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - .github/workflows/build-test-jar.yml
  - CODEX_WORKFLOW.md
  - src/main/resources/config.yml
related_documents:
  - 01-installation-guide.md
  - 06-backup-procedures.md
---

# Deployment Guide

1. Obtain the primary shaded artifact `target/NextGens-1.3.7.jar` (or CI artifact `NextGens.jar` from **Build plugin JAR** workflow). Verify it is **not** `original-NextGens-*.jar` and contains `plugin.yml`.
2. Record the source commit SHA and SHA-256 checksum (`sha256sum` / `Get-FileHash`).
3. Deploy to a **staging server** first to verify Vault, PlaceholderAPI, hologram provider, database connection, and economy values.
4. For production, stop the server cleanly (never use PlugMan/hot-reload — `DatabaseManager`, `ExecutorManager`, and `NextGens.STOPPING` expect full lifecycle!).
5. Back up `plugins/NextGens/` and database before swapping the JAR.
6. Confirm console logs: `"Successfully established connection..."`, `"Successfully loaded X users data!"`, `"Successfully loaded..."` generators, and no `"Failed to load persistent data; disabling NextGens"` error.
