---
id: ARCH-016
title: Architecture Decision Records (Reconstructed)
status: inferred
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - pom.xml
  - docs/holograms.md
  - docs/refunds.md
  - update_logs/1.1.1.yml
  - update_logs/1.2.2.yml
related_documents:
  - 01-architecture-overview.md
---

# Architecture Decision Records (Reconstructed)

> ADRs below are inferred from git history, `docs/`, `update_logs/`, `pom.xml`, and `AGENTS.md`.

| ID | Decision | Rationale / Evidence | Trade-offs |
|---|---|---|---|
| `ADR-001` | **Build with JDK 25, emit Java 21 bytecode (`<release>21</release>`)** | Supports modern JDK while letting older 1.21 server bytecode remappers/ASM read the JAR (`AGENTS.md`, `pom.xml:16`). | Cannot use Java 22–25 language/stdlib features. |
| `ADR-002` | **Shade & relocate `MDLib` and `HikariCP`** | Prevents classpath collisions; self-contained single JAR (`pom.xml:36-45`). *(`bStats` removed in `1.3.7`.)* | Larger artifact; `MDLib` source opaque in repo. |
| `ADR-003` | **Reuse server-provided JDBC drivers** | Avoids bloat and conflicts with server SQLite/MySQL drivers (`AGENTS.md`). | Relies on server supplying driver class (`com.mysql.jdbc.Driver` is legacy!). |
| `ADR-004` | **Lazy chunk-indexed generator loading (`ChunkCoord`)** | Reduces startup memory and avoids touching unloaded worlds (`GeneratorManager.java`, `ChunkCoord.java`). | Extra `SELECT owner, location` scan on boot + async chunk-load hop. |
| `ADR-005` | **Coalesced async generator DB writes; drop periodic auto-save** | Introduced to stop restart dupes and DB leaks (`update_logs/1.1.1.yml`, `DatabaseManager.java`). | Risk of losing unpersisted `User` settings toggles (`PlayerSettingsInventory`) or `RepairCommand` edits. |
| `ADR-006` | **Persistent `data.yml` refund queue (`items.<uuid>`) with no claim command** | Guarantees zero loss for overflow/offline generators while preserving backward-compatible `data.yml` format (`docs/refunds.md`). | YAML rewrites on every player refund update; 1s polling loop. |
| `ADR-007` | **Lazy lambda factories for optional `HologramProvider`s** | Fixes issue #16 (`NoClassDefFoundError` when FancyHolograms absent) by deferring class resolution (`docs/holograms.md`, `HologramManager.java`). | `FancyHologramProvider` still uses direct imports once selected. |
| `ADR-008` | **Reflective Folia entity scheduling in `RefundManager`** | Avoids switching compile dependency away from Spigot API (`docs/refunds.md`, `RefundManager.java:88-93,152-158`). | Reflection errors degrade gracefully (no compile-time check). |
| `ADR-009` | **Externalize automated regression suite outside public repo** | Keeps private tests/fixtures out of public product repo (`AGENTS.md`). | Repo itself contains zero `src/test/` tests. |
