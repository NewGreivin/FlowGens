---
id: QA-010
title: Quality Assessment
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - pom.xml
related_documents:
  - ../00-PROJECT-FOUNDATION/09-existing-software-assessment.md
  - ../13-ROADMAP-CHANGELOG/07-technical-debt-register.md
---

# Code & Product Quality Assessment

| Quality Dimension | Rating | Evidence |
|---|---|---|
| **Modularity & Structure** | Good | Clean post-1.2.2 package separation; small focused records and provider interfaces. |
| **Core Data Safety** | Good (with gaps) | Strong `RefundManager`, coalesced DB transactions, fail-fast load abort; gaps in `PlayerSettingsInventory`, `RepairCommand`, `SellManager#sell`. |
| **Correctness** | Improved | Critical/high logic bugs (`RSK-001`–`RSK-016`) resolved in `1.3.7`; bundled YAML mismatches (`RSK-017`) and medium issues (`RSK-018`–`RSK-029`) remain. |
| **Thread & Folia Safety** | Moderate | Safe in `RefundManager`, `GeneratorManager`, `GeneratorTask`, `AutosellManager`, `PickupCommand`, `SSB2Listener`, and `BentoListener`; still violated in `CorruptionTask`, `NotifyTask`, `UpgradeGensInventory`, `ViewInventory`, particle helpers, and `RepairCommand`. |
| **Security & Input Hygiene** | Fair | Parameterized SQL is clean; gaps in cashback cap, webhook SSRF/escaping, numeric bounds validation, synchronous `getOfflinePlayer`. |
| **Observability** | Fair | Good startup/persistence logs; silent `ALTER TABLE` catches and lost Discord error bodies. *(bStats & update checker removed in `1.3.7`.)* |
| **Testability (In-Repo)** | Low | Zero `src/test/` files; static `NextGens.getInstance()` / `NextGens.*_CONFIG` singletons hinder isolated unit testing. |
| **Documentation Alignment** | Fair | `docs/holograms.md` & `docs/refunds.md` are high quality, though `docs/holograms.md` lags `pom.xml` on FancyHolograms version and `config.yml` help text is out of sync with commands. |
