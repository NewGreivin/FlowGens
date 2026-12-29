---
id: REQ-NFR-001
title: Non-Functional Requirements
status: partially_verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - pom.xml
  - src/main/resources/plugin.yml
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
  - AGENTS.md
related_documents:
  - 01-functional-requirements.md
  - ../09-SECURITY-PERFORMANCE/06-performance-architecture.md
---

# Non-Functional Requirements

| ID | Category | Requirement | Evidence / Implementation | Status |
|---|---|---|---|---|
| `NFR-001` | Compatibility | Run on Minecraft `1.21+` servers (`Spigot`, `Paper`, `Folia`) using Java `21` bytecode compiled with JDK `25`. | `plugin.yml:4,10`, `pom.xml:16`, `AGENTS.md` | `VERIFIED` |
| `NFR-002` | Compatibility | Reuse server-provided JDBC drivers (`org.sqlite.JDBC`, MySQL) rather than bundling them. | `DatabaseManager.java:58,72`, `AGENTS.md` | `VERIFIED` |
| `NFR-003` | Performance | Load generators lazily by chunk rather than hydrating all world blocks at boot. | `GeneratorManager#loadChunkCoords()`, `requestChunkLoad()` | `VERIFIED` |
| `NFR-004` | Performance | Coalesce and batch generator SQL writes asynchronously (max 100 per batch) using HikariCP pooling (SQLite max 10, MySQL minIdle 5 / max 50). | `DatabaseManager.java:63-64,74,142-200` | `VERIFIED` |
| `NFR-005` | Reliability | Abort plugin activation and disable NextGens if persistent user data or chunk index fails to load. | `NextGens.java:155-158,183-186` | `VERIFIED` |
| `NFR-006` | Reliability | Flush pending generator database writes, `data.yml` refunds, and event state on plugin disable. | `NextGens#onDisable()`, `DatabaseManager#close()` | `VERIFIED` |
| `NFR-007` | Fault Tolerance | Isolate optional hologram provider classes so missing/broken providers skip gracefully without disabling the plugin. | `HologramManager.java:32-44,64-92` | `VERIFIED` |
| `NFR-008` | Thread Safety | Dispatch inventory/block/entity mutations on owning Bukkit main thread or Folia entity/region scheduler. | `RefundManager`, `GeneratorManager`, `GeneratorTask`, `AutosellManager`, `PickupCommand`, `SSB2Listener`, and `BentoListener` comply; `CorruptionTask`, `NotifyTask`, `UpgradeGensInventory`, `ViewInventory`, particle helpers violate | `PARTIALLY VERIFIED` |
| `NFR-009` | Security | Enforce command/action permissions, ownership checks, container access hooks (`Bolt`, `LWC`, `SSB2`, `BentoBox`), and prevent dupes/exploits. | `RoutedCommand`, `GeneratorActionHelper`, `SellManager#activeSales`, `SellwandListener` | `PARTIALLY VERIFIED` (see `09-SECURITY-PERFORMANCE/`) |
| `NFR-010` | Configurability | Externalize messages, layouts, items, commands, economy values, and auto-merge config updates via `ConfigUpdater`. | `NextGens#configs()`, `NextGens#update()` | `VERIFIED` |
| `NFR-011` | Observability | Log persistence, provider, and webhook warnings/errors. *(bStats metrics `19417` and Spigot update checker `111857` removed in `1.3.7`.)* | `Logger`, `DatabaseManager`, `HologramManager` | `VERIFIED` |
| `NFR-012` | Maintainability | Relocate shaded dependencies (`HikariCP`, `MDLib`) to prevent classpath collisions with other plugins. | `pom.xml:36-45` | `VERIFIED` |
| `NFR-013` | External Delivery | Discord webhook calls must run asynchronously with 10s connect/read timeouts and up to 3 retry attempts. | `DiscordExecute`, `DiscordWebHook.java:24-25` | `VERIFIED` |
| `NFR-014` | Verification | Automated builds via GitHub Actions verify single shaded artifact containing `plugin.yml` and compute SHA-256. | `.github/workflows/build-test-jar.yml` | `VERIFIED` |
