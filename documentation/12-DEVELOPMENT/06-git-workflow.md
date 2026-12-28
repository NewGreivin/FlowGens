---
id: DEV-006
title: Git Workflow
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - AGENTS.md
  - CODEX_WORKFLOW.md
  - .github/pull_request_template.md
related_documents:
  - 07-code-review-guidelines.md
  - 08-contribution-guide.md
---

# Git Workflow (`AGENTS.md` & `CODEX_WORKFLOW.md`)

- **Branch Policy**: Work in the existing checkout and current branch (`master` during this inspection). Do not switch, rebase, or create branches/worktrees unless explicitly requested. Never use `codex/` as a branch prefix.
- **Commit Convention**: [Conventional Commits 1.0.0](https://www.conventionalcommits.org/en/v1.0.0/) (`<type>[optional scope]: <description>`, e.g., `fix(selling): integrate generator multipliers with payment checks`). Never use `codex/` as commit prefix.
- **Authorization**: Do not commit, push, PR, merge, tag, publish, or rewrite history without explicit owner approval. Never force-push.
- **Change Flow**: Inspect `git status` → implement narrowly → run Maven verify + external regression suite → verify primary shaded JAR & SHA-256 → update `CHANGELOG.md` → run `git diff --check` and report final `git status`.
