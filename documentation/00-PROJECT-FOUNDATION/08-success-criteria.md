---
id: FND-008
title: Success Criteria
status: inferred
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - AGENTS.md
  - .github/workflows/build-test-jar.yml
  - docs/holograms.md
  - docs/refunds.md
related_documents:
  - ../10-TESTING-QA/01-testing-strategy.md
  - ../10-TESTING-QA/10-quality-assessment.md
---

# Success Criteria

Derived from `AGENTS.md`, `.github/workflows/build-test-jar.yml`, `docs/holograms.md`, and `docs/refunds.md`:

| Criterion | Measurable Indicator | Current Observed Status |
|---|---|---|
| **Clean Reproducible Build** | `./mvnw.cmd -B -ntp verify` (JDK 25, bytecode 21) produces exactly one primary shaded `target/NextGens-*.jar` containing `plugin.yml` (excluding `original-*` and `*-shaded.jar`). | `UNVERIFIED` (build not run in read-only doc task; CI workflow defined in `.github/workflows/build-test-jar.yml`) |
| **Zero Data Loss on Overflow/Restart** | Overflow generators saved to `data.yml`; generator DB writes coalesced and flushed inside `DatabaseManager#close()`; startup disabled if DB load fails. | `PARTIALLY VERIFIED` (pending user settings & `RepairCommand` lack `saveUser`/`saveActiveGenerator`) |
| **Accurate Economy Calculations** | Sell multipliers, caps, worth priority, and cashback behave consistently without duplication or cliff bugs. | `PARTIALLY VERIFIED` (multiple defects documented in `09-existing-software-assessment.md`) |
| **Non-Fatal Optional Hooks** | Missing/broken hologram providers or optional plugins never crash plugin startup. | `PARTIALLY VERIFIED` (`HologramManager` isolates providers; `DeluxeSellwands` hook has unboxing NPE risk; `"Slimfun"` typo fixed in `1.3.7`) |
| **Folia & Paper 1.21+ Compatibility** | No unsafe async Bukkit API mutations; entity/region-owned inventory and block access. | `PARTIALLY VERIFIED` (`RefundManager`, `GeneratorManager`, `GeneratorTask`, `AutosellManager`, `PickupCommand`, `SSB2Listener`, and `BentoListener` use safe dispatch; `CorruptionTask`, `NotifyTask`, `UpgradeGensInventory`, `ViewInventory`, particle helpers still violate thread ownership) |
| **Documentation Completeness** | All 114 Java classes, 16 resource files, commands, permissions, APIs, DB tables, and known defects indexed with exact source references. | `VERIFIED` (this repository) |
