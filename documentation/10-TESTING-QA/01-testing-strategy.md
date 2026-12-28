---
id: QA-001
title: Testing Strategy
status: verified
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
  - 02-existing-tests.md
  - 09-test-cases.md
---

# Testing Strategy

NextGens uses a **three-tier split verification model** documented in `AGENTS.md`:

1. **Tier 1 — Public CI Build & Artifact Check** (`.github/workflows/build-test-jar.yml`): Runs `bash ./mvnw -B -ntp clean verify` on JDK 25, verifies exactly one primary shaded `target/NextGens-*.jar` (excluding `original-*`, `*-shaded.jar`), asserts `plugin.yml` exists inside the JAR, computes SHA-256, uploads `NextGens.jar`.
2. **Tier 2 — Private External Regression Suite** (`EXTERNAL` / not in repo): Described in `AGENTS.md`, `docs/holograms.md`, and `docs/refunds.md` as running dependency-free harnesses against small API substitutes covering:
   - Hologram provider selection, fallback, missing deps, nonfatal registration.
   - Refund manager, join listener, SSB2/BentoBox listeners, all 6 delivery paths, overflow-only persistence, partial stacks, custom stack limits, reminder timing, shutdown/disconnect/concurrency.
3. **Tier 3 — Live Server Testing** (`UNVERIFIED` in repo): Separate Spigot/Paper/Folia 1.21+ servers with real third-party plugins.

*(No test was executed during this read-only documentation task.)*
