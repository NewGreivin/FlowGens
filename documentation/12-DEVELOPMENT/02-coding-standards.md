---
id: DEV-002
title: Coding Standards
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - AGENTS.md
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 03-naming-conventions.md
  - 04-package-conventions.md
---

# Coding Standards (Observed & `AGENTS.md` Rules)

- **Formatting**: 4-space indentation, UTF-8 encoding (`pom.xml:17`), opening braces on same line.
- **Scheduling**: Always use MDLib's `ExecutorManager` (or `GensRunnable`) rather than raw `Bukkit.getScheduler()`. For entity/inventory/block work on Folia, use `EntityScheduler` / `region(...)` dispatch (as modeled in `RefundManager` and `GeneratorManager`).
- **Dependencies**: Preserve `provided` scope for optional plugins and never bundle JDBC drivers (`AGENTS.md`).
- **Modern Java 21 Features**: Records are used for immutable value objects and listener holders; switch expressions appear in `InteractAction` and `Event`.
- **Nullability Annotations**: Uses JetBrains `@NotNull` / `@Nullable` on public APIs (`GeneratorAPI`, `WorthManager`, `UserManager`, `Pagination`).
- **API Stability**: Keep public API (`GeneratorAPI`, `api.events.*`) and persistent formats (`data.yml`, SQL columns) backward compatible unless breaking changes are explicitly requested.
