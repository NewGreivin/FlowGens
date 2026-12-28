---
id: ARCH-008
title: Dependency Architecture
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - pom.xml
  - src/main/resources/plugin.yml
related_documents:
  - 02-technology-stack.md
  - ../14-TECHNICAL-REFERENCE/07-dependency-catalog.md
---

# Dependency Architecture

## Shaded vs. Provided Boundary

```mermaid
flowchart LR
    subgraph Shaded["Bundled Inside NextGens-1.3.7.jar (Relocated)"]
        MDLib["MDLib 2.4.9\n→ .nextgens.mdlib"]
        Hikari["HikariCP 7.1.0\n→ .nextgens.database.hikaricp"]
        bStats["bstats-bukkit 3.1.0\n→ .nextgens.utils.bstats"]
    end

    subgraph Required["Server Plugins (depend)"]
        Vault["VaultAPI 1.7.1"]
        PAPI["PlaceholderAPI 2.12.3"]
    end

    subgraph OptionalUsed["Optional Plugins With Active Code Hooks"]
        DH["DecentHolograms 2.10.2"]
        FH["FancyHolograms 2.10.0"]
        HD["HolographicDisplays 3.0.5"]
        SGP["ShopGUIPlus 3.2.0"]
        SSB2["SuperiorSkyblock2 2026.3"]
        Bento["BentoBox 3.23.4"]
        WT["WildTools 2026.3"]
        DSW["DeluxeSellwands 32c"]
        LWC["LWC 2.4.2"]
        Bolt["Bolt 1.2.22"]
        AC["AdvancedChests 3.3"]
        SF["Slimefun RC-37 (typo!)"]
    end

    subgraph Unused["Declared But Unused in Java Source"]
        PS["PlotSquared 7.6.0 (pom only)"]
        SQ["SquirrelID 0.3.2 (pom only)"]
        FS["FabledSkyblock (plugin.yml)"]
        AX["AxBoosters (plugin.yml)"]
        IA["ItemsAdder (plugin.yml)"]
        MW["MyWorlds (plugin.yml)"]
        MV["Multiverse-Core (plugin.yml)"]
    end

    NG["NextGens Core"] --> Shaded
    NG --> Required
    NG -.-> OptionalUsed
```

## Relocation Rules (`pom.xml:36-49`)
Relocating `com.zaxxer.hikari`, `org.bstats`, and `com.muhammaddaffa.mdlib` prevents classpath clashes with other plugins shipping different versions of those libraries. `plugin.yml` sets `load: POSTWORLD` so worlds exist before chunk indices and hooks initialize.
