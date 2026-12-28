---
id: DEV-005
title: Build Process
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - pom.xml
  - .github/workflows/build-test-jar.yml
  - AGENTS.md
related_documents:
  - 01-development-environment.md
---

# Build Process

## Commands (`AGENTS.md`)
- **Windows PowerShell**: `./mvnw.cmd -B -ntp verify`
- **Linux / macOS**: `./mvnw -B -ntp verify`
- **CI**: `bash ./mvnw -B -ntp clean verify` (`.github/workflows/build-test-jar.yml`)

## Maven Lifecycle Highlights
1. **Resource Filtering** (`pom.xml:65-70`): Replaces `${project.version}` in `plugin.yml` (note: `<filtering>true</filtering>` applies to ALL files under `src/main/resources/`!).
2. **Compile**: `maven-compiler-plugin:3.15.0` with `<release>21</release>` on JDK 25.
3. **Shade** (`package` phase): `maven-shade-plugin:3.6.2` bundles and relocates `HikariCP` and `MDLib` (`bStats` removed in `1.3.7`), writing `dependency-reduced-pom.xml` (`createDependencyReducedPom: true`).
4. **Distributable Selection**: Exactly one primary `target/NextGens-*.jar` excluding `original-*` and `*-shaded.jar`, verified to contain `plugin.yml`, with SHA-256 checksum recorded.
*(Warning: Maven `<filtering>true</filtering>` across all resources can inadvertently substitute `${...}` strings if added to YAML messages or URLs!)*
