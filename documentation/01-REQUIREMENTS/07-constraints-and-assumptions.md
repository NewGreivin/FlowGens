---
id: REQ-CA-001
title: Constraints and Assumptions
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - pom.xml
  - src/main/resources/plugin.yml
  - AGENTS.md
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
related_documents:
  - ../03-ARCHITECTURE/02-technology-stack.md
  - ../11-DEPLOYMENT-OPERATIONS/02-server-requirements.md
---

# Constraints and Assumptions

## Technical Constraints (`VERIFIED`)

1. **Required Server Plugins**: `Vault` and `PlaceholderAPI` are hard `depend` entries in `plugin.yml`. Missing either prevents Bukkit from loading NextGens.
2. **Java Version Split**: Maven build runs on JDK `25`, while `maven-compiler-plugin` emits Java `21` bytecode (`<release>21</release>`).
3. **API Floor**: `api-version: '1.21'` — note `Drop#fromConfig` and `GeneratorManager#loadGenerators` invoke `ItemMeta#setItemModel(NamespacedKey)` when `item-model` is configured (requires Paper/Spigot `1.21.4+` at runtime if used!).
4. **No Bundled JDBC Drivers**: `pom.xml` excludes SQLite/MySQL drivers; the server JVM/classpath must supply `org.sqlite.JDBC` or MySQL JDBC driver.
5. **Closed-Source Shaded Library**: `MDLib:2.4.9` is fetched from `https://repo.blocksmith.studio/releases` and shaded under `com.muhammaddaffa.nextgens.mdlib`; its source is not in this repository.
6. **Hardcoded SQLite Path**: `DatabaseManager#connect()` hardcodes `"plugins/NextGens/generators.db"` rather than using `plugin.getDataFolder()`. Running with a custom `--plugins` folder path could write to the wrong directory.
7. **Command Reload Limitation**: Command names/aliases and `sell-command` are registered once during `finishStartup()` and require a server restart to change.
8. **Hologram Provider Reload Limitation**: `HologramManager#load()` is called only once in `onEnable()` and is not re-executed by `/nextgens reload`.

## Operational Assumptions (`INFERRED` / `UNVERIFIED`)

- Single Minecraft server instance per SQLite file (`generators.db`). Shared MySQL across multiple servers is **NOT** designed with cross-server pub/sub, distributed locks, or Redis cache invalidation (`RSK`: conflicting writes across servers would overwrite each other).
- A Vault-compatible economy plugin (e.g., EssentialsX Economy) is installed and registered in Bukkit `ServicesManager`.
- `PlaceholderAPI` is present whenever `PlaceholderRequirement`, `SellwandManager#update()`, or `UpgradeInventory` runs (unconditional static calls without `isPluginEnabled` guard).
- External private regression suite is assumed to live outside the repository per `AGENTS.md`.
