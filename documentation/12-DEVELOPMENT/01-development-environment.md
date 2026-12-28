---
id: DEV-001
title: Development Environment Setup
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - pom.xml
  - .mvn/wrapper/maven-wrapper.properties
  - AGENTS.md
related_documents:
  - 05-build-process.md
---

# Development Environment Setup

- **JDK**: JDK `25` (required for Maven build per `AGENTS.md` and `.github/workflows/build-test-jar.yml`).
- **Target Bytecode**: Java `21` (`<java.version>21</java.version>` in `pom.xml:16` — do NOT raise).
- **Maven**: Bundled Maven Wrapper `3.9.9` (`./mvnw.cmd` on Windows, `./mvnw` on Linux/macOS).
- **Network / Private Repos**: `pom.xml` resolves `MDLib:2.4.9` from `https://repo.blocksmith.studio/releases` plus Spigot, PaperMC, JitPack, CodeMC, ExtendedClip, BG-Software, EngineHub, Artillex, FancyInnovations, BentoBox, and Iridium repositories.
- **IDE Setup**: Open `pom.xml` as a Maven project in IntelliJ IDEA or VS Code with JDK 25 SDK and Java 21 language level.
- **Verification Workspace**: Per `AGENTS.md`, automated regression tests live in an owner-designated private external workspace outside this repository.
