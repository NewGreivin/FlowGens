---
id: DEV-007
title: Code Review Guidelines
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - AGENTS.md
  - .github/pull_request_template.md
related_documents:
  - 06-git-workflow.md
---

# Code Review Guidelines (`AGENTS.md`)

Review priorities in order:
1. Item or generator **duplication** and **data loss** (shutdown, overflow, rollback, DB flush).
2. **Unsafe async Bukkit access** and Folia region/entity thread ownership.
3. **Reload inconsistencies** (`/nextgens reload`, `Settings.init()`, `Config.reload()`, GUI closures).
4. **Permission bypasses** and ownership/trust enforcement.
5. **Incompatible hook behavior** (missing optional plugins must not throw `NoClassDefFoundError`!).
6. **Configuration migrations** that break existing servers (keep `ConfigUpdater` exclusions and `data.yml` format stable).
7. **Command contracts** & backward compatibility of `GeneratorAPI` / persistent data.
8. **PR checklist** (`.github/pull_request_template.md`): verify build, external regression suite, CI workflow, live server test, commit SHA + JAR SHA-256, and remaining risk.
