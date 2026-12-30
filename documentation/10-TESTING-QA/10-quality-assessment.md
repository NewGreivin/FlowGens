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
| **Core Data Safety** | Strong | `RefundManager`, coalesced DB transactions, fail-fast load abort, persisted `PlayerSettingsInventory` toggles, `RepairCommand` loaded + unloaded SQL updates, and `SellManager` dirty-user flush (`1.3.7`). |
| **Correctness** | Strong | All baseline findings (`RSK-001`–`RSK-030`) resolved in `1.3.7`. |
| **Thread & Folia Safety** | Good | Safe across `RefundManager`, `GeneratorManager`, `GeneratorTask`, `AutosellManager`, `NotifyTask`, `GeneratorParticle`, `ViewInventory`, `PickupCommand`, `SSB2Listener`, and `BentoListener`; minor global `syncTimer` remains in `UpgradeGensInventory`. |
| **Security & Input Hygiene** | Good | Parameterized SQL, `[0, 100]` cashback clamp, strict HTTPS Discord webhook validation + full JSON escaping + `allowed_mentions`, non-blocking `/gens trust`, and sellwand/sell rollback guards (`1.3.7`). |
| **Observability** | Fair | Good startup/persistence logs; silent `ALTER TABLE` catches and lost Discord error bodies. *(bStats & update checker removed in `1.3.7`.)* |
| **Testability (In-Repo)** | Low | Zero `src/test/` files; static `NextGens.getInstance()` / `NextGens.*_CONFIG` singletons hinder isolated unit testing. |
| **Documentation Alignment** | Strong | `docs/holograms.md` synced to `FancyHolograms:2.10.0` and `config.yml` `messages.help` synced with all commands including `<player\|all>` and `/gens startcorruption` (`1.3.7`). |
