---
id: QA-002
title: Existing Tests Inventory
status: not_implemented
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - AGENTS.md
  - pom.xml
  - docs/holograms.md
  - docs/refunds.md
related_documents:
  - 01-testing-strategy.md
---

# Existing Tests Inventory

- **In-Repository Automated Tests (`src/test/`)**: **`0` files (`NOT IMPLEMENTED` in repo by policy)**. `pom.xml` declares no JUnit, Mockito, MockBukkit, or TestNG dependency.
- **External Private Regression Suite**: Referenced in `AGENTS.md`, `docs/holograms.md`, `docs/refunds.md`, and `CODEX_WORKFLOW.md` (`UNVERIFIED` — source files, coverage %, and reports live outside this workspace).
- **CI Checks**: `.github/workflows/build-test-jar.yml` runs Maven build + artifact count + `plugin.yml` presence check + SHA-256 checksum only (no runtime or unit test execution).
