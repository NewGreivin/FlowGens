---
id: RM-003
title: Changelog (Mirror of Repo CHANGELOG.md)
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - CHANGELOG.md
related_documents:
  - 02-version-history.md
---

# Changelog

Summary of [`../../CHANGELOG.md`](../../CHANGELOG.md) plus recent `git log` commits:

## 1.3.7 — Unreleased
- Fixed loading on 1.21.
- Fixed errors when disabling the plugin.
- Fixed update checks continuing after shutdown.
- Generator auto-sell now applies the player's sell multiplier and configured multiplier cap.

### Recent Git Commits (`master`)
- `bf537ab` — `fix(selling): integrate generator multipliers with payment checks`
- `6bacd0e` — `fix: apply sell multipliers to generator auto-sell`
- `5f3b4f1` — `fix: restore 1.21 compatibility and externalize verification`
- `f6139ba` — `chore(deps): update MDLib to 2.4.7` *(note: `pom.xml` currently specifies `2.4.9`!)*
- `01fc9d8` — `ci: run all build checks through the shared regression script`

## 1.3.6 — Released
Previous release; customer-facing release notes maintained in published update history.
