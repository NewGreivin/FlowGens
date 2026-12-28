---
id: FND-006
title: Product Principles
status: inferred
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
  - src/main/java/com/muhammaddaffa/nextgens/hologram/HologramManager.java
  - AGENTS.md
related_documents:
  - 02-vision-and-objectives.md
  - ../03-ARCHITECTURE/16-architecture-decisions.md
---

# Product Principles

These principles are inferred from concrete implementation choices and repository engineering rules (`AGENTS.md`):

1. **Fail-Safe Data Preservation First**: Startup aborts and disables NextGens if user data or the generator chunk index fails to load (`NextGens.java:155-158`). Overflow generator items persist in `data.yml` rather than dropping on the ground (`RefundManager.java`).
2. **Non-Fatal Optional Integrations**: Missing or broken hologram providers log warnings and are skipped without disabling NextGens (`HologramManager.java:74-80`). Optional plugins use `provided` Maven scope and `softdepend`.
3. **Config-Driven Flexibility**: Almost every text message, sound, particle, GUI layout, command alias, generator tier, event, and multiplier limit is externalized to YAML with `ConfigUpdater` merging new keys.
4. **Coalesced Asynchronous Persistence**: Generator database writes deduplicate by serialized location and flush in transactional batches of up to 100 rows (`DatabaseManager#queueGenerator()`, `#writeGeneratorBatch()`), keeping shutdown flush ordered behind `generatorWriteLock`.
5. **Backward Compatibility Over Aggressive Churn**: Targets `api-version: '1.21'` and emits Java 21 bytecode despite JDK 25 build tooling; reuses server-provided JDBC drivers; preserves `data.yml` `items.<uuid>` format.
6. **Folia-Aware Scheduling (Partially Realized)**: Uses MDLib `ExecutorManager` and reflective `EntityScheduler` dispatch in `RefundManager` (though several older listeners/tasks still have async Bukkit violations — see [`../09-SECURITY-PERFORMANCE/08-async-processing.md`](../09-SECURITY-PERFORMANCE/08-async-processing.md)).
