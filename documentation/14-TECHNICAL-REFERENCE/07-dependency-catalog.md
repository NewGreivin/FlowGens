---
id: REF-007
title: Complete Dependency Catalog
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - pom.xml
related_documents:
  - ../03-ARCHITECTURE/08-dependency-architecture.md
---

# Complete Dependency Catalog (`pom.xml`)

| Group ID | Artifact ID | Version | Scope | Used in Source? | Notes |
|---|---|---|---|---|---|
| `com.muhammaddaffa` | `MDLib` | `2.4.9` | compile (shaded) | Yes | Relocated → `.nextgens.mdlib` |
| `com.zaxxer` | `HikariCP` | `7.1.0` | compile (shaded) | Yes | Relocated → `.nextgens.database.hikaricp` |
| `org.bstats` | `bstats-bukkit` | *(removed)* | — | **No** | Deleted from `pom.xml` and shaded JAR in `1.3.7` |
| `org.spigotmc` | `spigot-api` | `1.21.11-R0.1-SNAPSHOT` | provided | Yes | Core server API |
| `com.github.MilkBowl` | `VaultAPI` | `1.7.1` | provided | Yes | Required (`depend`) |
| `me.clip` | `placeholderapi` | `2.12.3` | provided | Yes | Required (`depend`) |
| `com.github.brcdev-minecraft` | `shopgui-api` | `3.2.0` | provided | Yes | `GeneratorAPI` |
| `com.bgsoftware` | `SuperiorSkyblockAPI` | `2026.3` | provided | Yes | `SSB2Listener`, `SellwandListener` |
| `world.bentobox` | `bentobox` | `3.23.4` | provided | Yes | `BentoListener`, `SellwandListener` |
| `com.github.decentsoftware-eu` | `decentholograms` | `2.10.2` | provided | Yes | `DecentHologramsProvider` |
| `me.filoghost.holographicdisplays` | `holographicdisplays-api` | `3.0.5` | provided | Yes | `HolographicDisplaysProvider` |
| `de.oliver` | `FancyHolograms` | `2.10.0` | provided | Yes | `FancyHologramProvider` *(repo doc cites `2.9.1`)* |
| `com.bgsoftware` | `WildToolsAPI` | `2026.3` | provided | Yes | `NextGens#hooks()` |
| `com.github.N0RSKA` | `DeluxeSellwandsAPI` | `32c` | provided | Yes | `NextGens#hooks()` |
| `com.griefcraft` | `lwc` | `2.4.2` | provided | Yes | `SellwandListener` |
| `com.github.DeadSilenceIV` | `AdvancedChestsAPI` | `3.3` | provided | Yes | `SellwandListener` |
| `org.popcraft` | `bolt-bukkit` | `1.2.22` | provided | Yes | `NextGens#hooks()`, `SellwandListener` |
| `com.github.Slimefun` | `Slimefun4` | `RC-37` | provided | Enabled *(Fixed in `1.3.7`)* | `GeneratorSlimefunPreventionListener` |
| `com.intellectualsites.plotsquared` | `plotsquared-core` / `plotsquared-bukkit` | `7.6.0` | provided | **No** | Unused; not in `plugin.yml` |
| `org.enginehub` | `squirrelid` | `0.3.2` | provided | **No** | Unused; not in `plugin.yml` |
