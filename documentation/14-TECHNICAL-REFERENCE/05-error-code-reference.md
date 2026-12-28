---
id: REF-005
title: Error Code & Diagnostic Message Reference
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
  - src/main/java/com/muhammaddaffa/nextgens/hologram/HologramManager.java
  - src/main/java/com/muhammaddaffa/nextgens/discord/DiscordExecute.java
related_documents:
  - ../03-ARCHITECTURE/12-error-handling.md
---

# Error Conditions & Diagnostic Log Reference

NextGens uses **no numeric error codes** (no `E-1001` system). Diagnostics are logged as plain-text messages via MDLib `Logger` or `java.util.logging.Logger`:

| ID | Log / Error Condition | Source | Trigger & Meaning |
|---|---|---|---|
| `ERR-001` | `"Failed to load persistent data; disabling NextGens to protect saved data"` | `NextGens.java:156` | `userRepository.loadUsers()` or `generatorManager.loadChunkCoords()` threw `RuntimeException`. |
| `ERR-002` | `"Failed to activate NextGens; disabling the plugin to protect saved data"` | `NextGens.java:184` | `finishStartup()` threw `RuntimeException` or `LinkageError`. |
| `ERR-003` | `"Failed to create the database file, stopping the server!"` | `DatabaseManager.java:86` | `IOException` creating `plugins/NextGens/generators.db` (disables plugin, throws `RuntimeException`). |
| `ERR-004` | `"Failed to save generator changes; retaining pending writes for retry."` | `DatabaseManager.java:168` | `SQLException` in batch flush; writes kept for retry in 5s. |
| `ERR-005` | `"Database closed with <N> unsaved generator changes..."` | `DatabaseManager.java:320` | Final shutdown flush still had pending rows. |
| `ERR-006` | `"Failed to update the config.yml!"` | `NextGens.java:295` | `IOException` during `ConfigUpdater.update()`. |
| `ERR-007` | `"Generator with ID '<id>' not found; keeping its refunds pending."` | `RefundManager.java:190` | Missing generator template for queued refund item. |
| `ERR-008` | `"Could not schedule generator refunds for <uuid>"` | `RefundManager.java:164` | Folia reflective dispatch or scheduler failure. |
| `ERR-009` | `"No supported hologram plugin found! Generator holograms will be disabled."` | `HologramManager.java:90` | No configured/registered/builtin hologram provider available. |
| `ERR-010` | `"Discord webhook returned HTTP <code>"` | `DiscordWebHook.java` | Non-2xx response from webhook endpoint (retried up to 3×). |
| `ERR-011` | `"User data is still loading"` (`IllegalStateException`) | `UserManager.java:43` | `getUser(UUID)` called before `finishLoading()`. |
| `ERR-012` | `"Invalid/Non-finite generator location"` (`IllegalArgumentException`) | `ChunkCoord.java:20-38` | Corrupted serialized location string in DB. |
| `ERR-013` | `"Task not started"` / `"Task already running"` (`IllegalStateException`) | `GensRunnable.java:23,39` | Improper task lifecycle call. |
