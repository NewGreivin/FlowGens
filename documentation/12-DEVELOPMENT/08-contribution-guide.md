---
id: DEV-008
title: Contribution Guide
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - AGENTS.md
  - CODEX_WORKFLOW.md
related_documents:
  - 05-build-process.md
  - 06-git-workflow.md
  - 07-code-review-guidelines.md
---

# Contribution Guide

1. Read `AGENTS.md` and `CODEX_WORKFLOW.md` before editing.
2. Check `git status`, current branch, and preserve all pre-existing edits.
3. Make the narrowest change needed; do not refactor unrelated code or bump unrelated dependencies.
4. Keep YAML defaults, config loading/reload, messages, placeholders, and documentation aligned.
5. Keep tests/fixtures outside this public product repository (use the designated private external verification workspace).
6. Update `CHANGELOG.md` for user-facing product changes.
7. Run `./mvnw.cmd -B -ntp verify` (or `./mvnw`), confirm one primary shaded JAR with `plugin.yml`, run `git diff --check`, and inspect the full diff.
