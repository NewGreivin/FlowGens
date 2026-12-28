---
id: ARCH-002
title: Technology Stack
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - pom.xml
  - .mvn/wrapper/maven-wrapper.properties
  - .github/workflows/build-test-jar.yml
  - src/main/resources/plugin.yml
related_documents:
  - 08-dependency-architecture.md
  - ../14-TECHNICAL-REFERENCE/07-dependency-catalog.md
---

# Technology Stack

| Layer | Technology / Library | Version | Scope / Relocation | Verification |
|---|---|---|---|---|
| **Language (Compile JDK)** | Eclipse Temurin JDK | `25` | CI & local build (`AGENTS.md`, workflow) | `VERIFIED` |
| **Emitted Bytecode** | Java (`<release>21</release>`) | `21` | `pom.xml:16,27` | `VERIFIED` |
| **Build Tool** | Apache Maven (Wrapper) | `3.9.9` | `maven-wrapper.properties` | `VERIFIED` |
| **Compiler Plugin** | `maven-compiler-plugin` | `3.15.0` | `pom.xml:23-29` | `VERIFIED` |
| **Shading Plugin** | `maven-shade-plugin` | `3.6.2` | `pom.xml:31-63` | `VERIFIED` |
| **Minecraft API** | `org.spigotmc:spigot-api` | `1.21.11-R0.1-SNAPSHOT` | `provided` (`api-version: '1.21'`) | `VERIFIED` |
| **Platform Support** | Spigot, Paper, Folia | `1.21+` | `folia-supported: true` (`plugin.yml:10`) | `VERIFIED` |
| **Core Utility Framework** | `com.muhammaddaffa:MDLib` | `2.4.9` | Shaded → `com.muhammaddaffa.nextgens.mdlib` | `VERIFIED` |
| **Connection Pooling** | `com.zaxxer:HikariCP` | `7.1.0` | Shaded → `com.muhammaddaffa.nextgens.database.hikaricp` | `VERIFIED` |
| **Telemetry** | `org.bstats:bstats-bukkit` | `3.1.0` | Shaded → `com.muhammaddaffa.nextgens.utils.bstats` | `VERIFIED` |
| **Database Engines** | SQLite / MySQL | Server JDBC | Reused from server classpath (`AGENTS.md`) | `VERIFIED` |
| **HTTP Client (Discord)** | JDK `HttpsURLConnection` | Standard JDK | `DiscordWebHook.java` | `VERIFIED` |
| **Config Format** | Bukkit YAML | Standard | 16 resource files | `VERIFIED` |
| **CI/CD** | GitHub Actions (`ubuntu-latest`) | `checkout@v7`, `setup-java@v6`, `upload-artifact@v7` | `.github/workflows/build-test-jar.yml` | `VERIFIED` |
| **Testing** | External private suite | — | Not in repo (`AGENTS.md`) | `UNVERIFIED` |

*(No Lombok, Kotlin, Gson, Jackson, Guice, or test framework is declared in `pom.xml`.)*
