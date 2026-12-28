---
id: OPS-002
title: Server Requirements
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - pom.xml
  - src/main/resources/plugin.yml
  - AGENTS.md
related_documents:
  - ../06-API-INTEGRATIONS/10-compatibility-reference.md
---

# Server Requirements

| Requirement | Specification | Evidence |
|---|---|---|
| **Java Runtime** | Java `21+` (bytecode target `21`) | `pom.xml:16` |
| **Server Platform** | Spigot or Paper `1.21+` (`1.21.4+` if using `item-model`) | `plugin.yml:4`, `Drop.java` |
| **Folia** | Declared supported (`folia-supported: true`), though async/global-region caveats exist | `plugin.yml:10`, [`../09-SECURITY-PERFORMANCE/08-async-processing.md`](../09-SECURITY-PERFORMANCE/08-async-processing.md) |
| **Required Plugins** | `Vault` (+ economy provider), `PlaceholderAPI` | `plugin.yml:9` |
| **JDBC Drivers** | Server-provided `org.sqlite.JDBC` (default) or MySQL driver | `DatabaseManager.java:58,72`, `AGENTS.md` |
| **Network (Optional)** | Outbound HTTPS to `discord.com` (webhooks only if configured in `webhook.yml`). *(No bStats or Spigot update checker calls as of `1.3.7`.)* | `DiscordWebHook.java` |
| **Filesystem** | Writable `plugins/NextGens/` directory *(SQLite path is hardcoded to `plugins/NextGens/generators.db`!)* | `DatabaseManager.java:36` |
