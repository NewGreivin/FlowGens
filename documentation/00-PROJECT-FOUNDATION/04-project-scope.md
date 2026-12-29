---
id: FND-004
title: Project Scope
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/plugin.yml
  - pom.xml
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 01-project-overview.md
  - ../02-FUNCTIONAL-DESIGN/21-feature-limitations.md
---

# Project Scope

## In Scope (Implemented in Codebase)

| Domain | Included Capabilities | Status |
|---|---|---|
| Generator Core | Multi-file YAML definitions, placement, breaking (instant or animated), upgrades, drop tables, console drop commands, `item-model`, skull head textures, particle/sound visuals, place/upgrade requirements. | `VERIFIED` |
| Corruption | Scheduled outage task, percentage sampling, blacklist, per-generator cost/chance, holograms, periodic player reminders, GUI & direct repair, `/repairgens`, `/gens repair`, `/gens startcorruption`. | `VERIFIED` |
| Global Events | `SELL_MULTIPLIER`, `GENERATOR_UPGRADE`, `GENERATOR_SPEED`, `DROP_MULTIPLIER`, `MIXED_UP`, `CUSTOM` enum type (no built-in effect), sequential/random rotation, persistence in `data.yml`, admin start/stop commands. | `VERIFIED` |
| Economy & Selling | `/sell` override, `/worth`, hand-sell, `SellDataCalculator` with 5 additive multiplier providers + cap, `WorthManager` (material + custom items), ShopGUIPlus hook, cashback permissions. | `VERIFIED` |
| Sellwands | Persistent PDC sellwands, unlimited (`-1`) or limited uses, usage/earnings stats, container selling (standard + AdvancedChests), Bolt/LWC/SSB2/BentoBox access checks, same-chunk option. | `VERIFIED` |
| Autosell | Periodic inventory autosell (`AutosellManager`) and per-drop generator autosell (`GeneratorTask`), permission-gated toggles in `/genssettings`. | `VERIFIED` |
| Menus (GUIs) | Shop, Single Upgrade, Bulk Upgrade, Corruption Fix, Generator View, Player Settings (6 `FastInv` menus). | `VERIFIED` |
| Player & Trust Data | Per-UUID bonus max slots, personal multiplier, sell stats, toggles, trust member list & expiring 60s invite map (unused by `/gens trust`). | `VERIFIED` |
| Pending Delivery | `RefundManager` persistent `data.yml` queue, 1s retry timer, 60s reminder cooldown, Folia entity scheduler bridge. | `VERIFIED` |
| Persistence | HikariCP pool supporting SQLite (`generators.db`) and MySQL, batched async generator writes, YAML configs/data. | `VERIFIED` |
| Integrations | PlaceholderAPI (23 placeholders), Vault, DecentHolograms, FancyHolograms, HolographicDisplays, ShopGUIPlus, SuperiorSkyblock2, BentoBox, WildTools, DeluxeSellwands, LWC, Bolt, AdvancedChests, Slimefun (broken check!), Discord webhooks. *(bStats and Spigot UpdateChecker removed in `1.3.7`.)* | `VERIFIED` |
| Developer API | `GeneratorAPI`, 11 custom Bukkit events, `SellMultiplierProvider` registry, `HologramProvider` registry. | `VERIFIED` |

## Out of Scope / Explicitly Absent (`NOT IMPLEMENTED`)

- **Quests & Missions**: No quest definitions, progress tracking, or mission commands/GUIs exist.
- **Leaderboards / Top Rankings**: No SQL `ORDER BY` ranking queries, leaderboard GUIs, or `%nextgens_top_*%` placeholders exist.
- **Chest/Chunk Collectors or Virtual Storage Banks**: No virtual resource storage or collector hoppers exist (external plugin domain, e.g., vendor's separate *NextCollectors* product).
- **Standalone Booster Items**: No consumable booster items or timers exist; `AxBoosters` is listed only in `plugin.yml` `softdepend` with zero code references.
- **Automated Migrations Framework**: No Flyway/Liquibase or schema version table; only fire-and-forget `ALTER TABLE` calls on `nextgens_user`.
- **In-Repo Automated Test Suite**: No `src/test/` directory exists; tests are maintained in an external private workspace per `AGENTS.md`.
- **Custom Claim Command for Pending Refunds**: Explicitly absent (`docs/refunds.md`: *"There is no claim command."*).
- **Built-in Economy Provider**: Relies on Vault (`EXTERNAL`).
- **Built-in Hologram Renderer**: Relies on third-party hologram plugins (`EXTERNAL`).

## Declared But Unintegrated Soft Dependencies

| Plugin / Dependency | Declared In | Code Reference in `src/main/java` | Status |
|---|---|---|---|
| `MyWorlds` | `plugin.yml:12` | None | `NOT IMPLEMENTED` (load-order only) |
| `Multiverse-Core` | `plugin.yml:13` | None | `NOT IMPLEMENTED` (load-order only) |
| `FabledSkyblock` | `plugin.yml:23` | None (referenced in `update_logs/1.0.9.yml` historically) | `NOT IMPLEMENTED` |
| `ItemsAdder` | `plugin.yml:24` | None (may be used via shaded `MDLib`) | `UNVERIFIED` |
| `AxBoosters` | `plugin.yml:25` | None | `NOT IMPLEMENTED` |
| `PlotSquared` (`7.6.0`) | `pom.xml:213-229` | None (not even in `plugin.yml`) | `NOT IMPLEMENTED` |
| `Slimefun` | `plugin.yml:27`, `pom.xml:254-258` | Registers `GeneratorSlimefunPreventionListener` when enabled (`NextGens.java:267`; typo fixed in `1.3.7`) | `VERIFIED` |
