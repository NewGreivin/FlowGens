---
id: DOC-ROOT-001
title: NextGens Technical & Functional Documentation Index
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - pom.xml
  - src/main/resources/plugin.yml
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - CHANGELOG.md
related_documents:
  - 00-PROJECT-FOUNDATION/01-project-overview.md
  - 00-PROJECT-FOUNDATION/09-existing-software-assessment.md
  - 02-FUNCTIONAL-DESIGN/02-feature-catalog.md
  - 02-FUNCTIONAL-DESIGN/03-module-catalog.md
  - 03-ARCHITECTURE/01-architecture-overview.md
  - 14-TECHNICAL-REFERENCE/01-complete-class-index.md
---

# NextGens — Complete Technical & Functional Documentation

## 1. Project Description

**NextGens** (`com.muhammaddaffa:NextGens`, version `1.3.7` unreleased, `api-version: '1.21'`, `folia-supported: true`, author `NewGreivin`) is a Minecraft Spigot/Paper/Folia **Gens Tycoon** plugin that manages block-based resource generators, tiered upgrades, random and scheduled global events, generator corruption/outages, an economy/selling pipeline with additive multipliers and sellwands, inventory and generator auto-sell, pending overflow refund delivery, configurable GUIs, hologram providers, Discord webhook notifications, and soft integrations with skyblock, shop, protection, and placeholder plugins.

**Status**: `VERIFIED` — all technical claims in this repository are derived directly from static reverse-engineering of the workspace source code at commit `bf537ab` (branch `master`).

- **Java Source Files**: `114` files (`10,624` raw lines / `9,020` non-blank lines)
- **Bundled Resource Files**: `16` files (`plugin.yml`, 12 runtime/example YAML configs, 2 extra generator packs, `data.yml`)
- **Primary Artifact**: `target/NextGens-1.3.7.jar` (shaded with HikariCP and MDLib; built with JDK 25 emitting Java 21 bytecode; bStats and Spigot UpdateChecker removed)
- **Minimum Dependencies**: `Vault`, `PlaceholderAPI` (`depend` in `plugin.yml`)

## 2. Purpose of This Documentation

This documentation repository serves as the definitive, evidence-based technical and functional reference for the **existing purchased NextGens codebase** as inspected on `2026-12-28`. It is **strictly descriptive** — no source files, build scripts, or configurations were modified, refactored, or added outside `documentation/`.

It also incorporates and cross-checks the vendor's summary documentation provided by the owner:
- [Features & Installation](https://docs.blocksmith.studio/nextgens/features-and-installation) (`EXTERNAL`)
- [Commands & Permissions](https://docs.blocksmith.studio/nextgens/commands-and-permissions) (`EXTERNAL`)
- [Generators & Events](https://docs.blocksmith.studio/nextgens/generators-and-events) (`EXTERNAL`)
- [Holograms](https://docs.blocksmith.studio/nextgens/holograms) (`EXTERNAL`)
- [Placeholders](https://docs.blocksmith.studio/nextgens/placeholders) (`EXTERNAL`)
- [Developer API](https://docs.blocksmith.studio/nextgens/developer-api) (`EXTERNAL`)

Where vendor docs or bundled repository notes (`docs/holograms.md`, `docs/refunds.md`, `config.yml` help text) diverge from actual source code, the source code is treated as authoritative and the discrepancy is explicitly flagged.

## 3. Document Status Definitions

| Status | Meaning |
|---|---|
| `VERIFIED` | Directly confirmed by inspected source code, descriptor, or YAML resource in this workspace. |
| `PARTIALLY VERIFIED` | Supported by source code, with part of the behavior depending on external plugins, MDLib internals, or runtime state. |
| `INFERRED` | Reasonable architectural or business interpretation that cannot be strictly proven from source alone. |
| `UNVERIFIED` | Insufficient evidence in workspace (e.g., runtime-only behavior, external MDLib bytecode, live Folia/Paper execution). |
| `NOT IMPLEMENTED` | Requested template module or common Gens feature does **not** exist in the inspected source code. |
| `EXTERNAL` | Behavior provided by an external plugin, library, or vendor documentation portal. |

## 4. Identifier Conventions

| Prefix | Entity | Example |
|---|---|---|
| `DOC` | Documentation meta/root | `DOC-ROOT-001` |
| `FR` / `NFR` | Functional / Non-functional requirement | `FR-001`, `NFR-001` |
| `MOD` | Logical software module | `MOD-GEN-001` |
| `FEAT` | Implemented feature | `FEAT-GEN-001` |
| `UC` / `US` | Use case / User story | `UC-001`, `US-001` |
| `ADR` | Reconstructed architecture decision | `ADR-001` |
| `ERR` | Error condition / code | `ERR-001` |
| `RSK` | Security, reliability, or technical debt risk | `RSK-001` |
| `TC` | Test case (proposed or external) | `TC-GEN-001` |

## 5. High-Level Architecture Diagram

```mermaid
flowchart TB
    subgraph Platform["Minecraft Server (Spigot / Paper / Folia 1.21+)"]
        Bukkit["Bukkit/Paper API & Events"]
        Vault["Vault Economy (required)"]
        PAPI["PlaceholderAPI (required)"]
        Optional["Optional: DecentHolograms, FancyHolograms,\nHolographicDisplays, ShopGUIPlus, SuperiorSkyblock2,\nBentoBox, WildTools, DeluxeSellwands, LWC, Bolt,\nAdvancedChests, Slimefun"]
    end

    subgraph NextGens["NextGens Plugin (com.muhammaddaffa.nextgens)"]
        Entry["NextGens (JavaPlugin)"]
        Cmd["Commands & Subcommands (24)"]
        GUI["FastInv Menus (6 + Pagination)"]
        Gen["Generator Module\n(Manager, Tasks, Listeners, Helpers)"]
        Evt["Event Module\n(EventManager, WorldBoostCache)"]
        Econ["Economy Pipeline\n(SellManager, Calculator, Multipliers,\nSellwand, Autosell, Worth)"]
        User["User Module\n(UserManager, UserRepository)"]
        Refund["RefundManager\n(data.yml Queue)"]
        Holo["HologramManager\n(3 Providers)"]
        Hooks["Hooks & API\n(GeneratorAPI, 11 Events, PAPI, SSB2, Bento)"]
        Disc["DiscordExecute & DiscordWebHook"]
        DB["DatabaseManager (HikariCP)"]
    end

    subgraph Storage["Persistence"]
        SQL["SQLite (generators.db) or MySQL"]
        YAML["YAML Configs + data.yml"]
    end

    Bukkit --> Entry
    Entry --> Cmd & GUI & Gen & Evt & Econ & User & Refund & Holo & Hooks & DB
    Cmd --> Gen & Econ & User & Evt & GUI & Refund
    GUI --> Gen & Econ & User & Refund
    Gen --> DB & Holo & Evt & Econ & Refund
    Econ --> Vault & User & Evt & Optional
    Hooks --> PAPI & Optional & Gen & Refund & User
    Evt --> Disc
    User --> DB
    Refund --> YAML
    DB --> SQL
```

## 6. Documentation Navigation & Directory Structure

| Section | Directory | Files | Purpose |
|---|---|---|---|
| **00** | [`00-PROJECT-FOUNDATION/`](00-PROJECT-FOUNDATION/01-project-overview.md) | 9 | Overview, scope, glossary, principles, and actual software assessment. |
| **01** | [`01-REQUIREMENTS/`](01-REQUIREMENTS/01-functional-requirements.md) | 8 | Reconstructed FR/NFR, business rules, user stories, use cases, traceability. |
| **02** | [`02-FUNCTIONAL-DESIGN/`](02-FUNCTIONAL-DESIGN/01-functional-overview.md) | 21 | Feature & module catalogs, deep dives for every module (and explicit absences). |
| **03** | [`03-ARCHITECTURE/`](03-ARCHITECTURE/01-architecture-overview.md) | 16 | Stack, components, packages, classes, interfaces, data flow, concurrency, ADRs. |
| **04** | [`04-DATABASE/`](04-DATABASE/01-database-overview.md) | 12 | SQLite/MySQL schema, `data.yml`, caching, batching, migrations, integrity. |
| **05** | [`05-GAME-DESIGN/`](05-GAME-DESIGN/01-gameplay-loop.md) | 10 | Gameplay loop, balancing, pricing, formulas, anti-exploit, restrictions. |
| **06** | [`06-API-INTEGRATIONS/`](06-API-INTEGRATIONS/01-command-reference.md) | 10 | Commands, permissions, events, `GeneratorAPI`, PAPI, Vault, external plugins. |
| **07** | [`07-USER-INTERFACE/`](07-USER-INTERFACE/01-ui-ux-guidelines.md) | 8 | 6 FastInv menus, interactions, messages, sounds, particles, item builders. |
| **08** | [`08-CONFIGURATION/`](08-CONFIGURATION/01-configuration-overview.md) | 10 | All 16 resource files, key tables, defaults, validation, reload behavior. |
| **09** | [`09-SECURITY-PERFORMANCE/`](09-SECURITY-PERFORMANCE/01-security-overview.md) | 10 | Security audit, permission gaps, dupes, economy exploits, async/memory audit. |
| **10** | [`10-TESTING-QA/`](10-TESTING-QA/01-testing-strategy.md) | 10 | Testing strategy, external suite info, proposed unit/integration/E2E test cases. |
| **11** | [`11-DEPLOYMENT-OPERATIONS/`](11-DEPLOYMENT-OPERATIONS/01-installation-guide.md) | 10 | Installation, server requirements, deployment, updates, backups, troubleshooting. |
| **12** | [`12-DEVELOPMENT/`](12-DEVELOPMENT/01-development-environment.md) | 8 | Dev setup, coding conventions, Maven build, CI workflow, review guidelines. |
| **13** | [`13-ROADMAP-CHANGELOG/`](13-ROADMAP-CHANGELOG/01-product-roadmap.md) | 7 | Version history, changelog, known issues, deprecated/stale items, tech debt. |
| **14** | [`14-TECHNICAL-REFERENCE/`](14-TECHNICAL-REFERENCE/01-complete-class-index.md) | 11 | Complete 114-class index, package/method/event catalogs, data dictionary, diagrams. |

## 7. Real Module Index

| Module ID | Name | Primary Package(s) | Status |
|---|---|---|---|
| `MOD-CORE-001` | Plugin Bootstrap & Lifecycle | `com.muhammaddaffa.nextgens` | `VERIFIED` |
| `MOD-GEN-001` | Generator System & Lifecycle | `generators.*` | `VERIFIED` |
| `MOD-CORR-001` | Corruption & Repair System | `generators.runnables`, `generators.listeners.helpers`, `gui.FixInventory` | `VERIFIED` |
| `MOD-EVT-001` | Global Events System | `events.*` | `VERIFIED` |
| `MOD-CACHE-001` | World Boost Cache | `cache.*` | `VERIFIED` |
| `MOD-REQ-001` | Placement/Upgrade Requirements | `requirements.*` | `VERIFIED` |
| `MOD-ECON-001` | Selling & Multiplier Pipeline | `sell.*`, `worth.*`, `utils.Utils` | `VERIFIED` |
| `MOD-SWAND-001` | Sellwand System | `sellwand.*` | `VERIFIED` |
| `MOD-AUTO-001` | Autosell System | `autosell.*` | `VERIFIED` |
| `MOD-SHOP-001` | Generator Shop | `gui.ShopInventory`, `commands.ShopCommand` | `VERIFIED` |
| `MOD-USER-001` | Player Data, Limits & Trust | `users.*`, `commands.subcommands.TrustCommand` | `VERIFIED` |
| `MOD-REF-001` | Pending Generator Refund Queue | `refund.*` | `VERIFIED` |
| `MOD-HOLO-001` | Hologram Provider Abstraction | `hologram.*`, `generators.CorruptedHologram` | `VERIFIED` |
| `MOD-GUI-001` | Inventory Menu Layer | `gui.*` | `VERIFIED` |
| `MOD-CMD-001` | Command Layer | `commands.*` | `VERIFIED` |
| `MOD-DB-001` | Database & Chunk Index Layer | `database.*` | `VERIFIED` |
| `MOD-API-001` | Public Developer API & Events | `api.*` | `VERIFIED` |
| `MOD-HOOK-001` | External Plugin Hooks & PAPI | `hooks.*`, `NextGens#hooks()` | `VERIFIED` |
| `MOD-DISC-001` | Discord Webhook Notifications | `discord.*` | `VERIFIED` |
| `MOD-UTIL-001` | Shared Utilities & Config Models | `utils.*` | `VERIFIED` |

Modules from the template framework that are **`NOT IMPLEMENTED`**: Quests/Missions, Leaderboards, Standalone Player Profiles (beyond `User` DB record + `/gens view` + `/genssettings`), Generator Storage/Collectors (external).

## 8. Verification Methodology & Known Documentation Gaps

- **Methodology**: Every single Java file (`114/114`) and resource file (`16/16`) plus `pom.xml`, `CHANGELOG.md`, `AGENTS.md`, `CODEX_WORKFLOW.md`, `.github/workflows/build-test-jar.yml`, `docs/holograms.md`, `docs/refunds.md`, and `update_logs/*.yml` were inspected directly in read-only mode.
- **Documentation Gaps (`UNVERIFIED`)**:
  - Shaded dependency internals of `com.muhammaddaffa:MDLib:2.4.9` (source not present in workspace) — covers `ExecutorManager`, `RoutedCommand`, `FastInv`, `Config`, `ConfigUpdater`, `ItemBuilder`, `VaultEconomy`, `Common`, `Logger`, `TimeUtils`, `LocationUtils`. *(Note: `MDLib.inject()`/`onEnable()` verified via bytecode not to start telemetry or update checks.)*
  - External private regression suite referenced in `AGENTS.md` and `docs/refunds.md` (not stored in this repository).
  - Live runtime behavior on Paper, Spigot, and Folia servers with live optional plugins.
  - Full verbatim text of the 6 `docs.blocksmith.studio/nextgens/*` pages (domain not fully indexed via web search; incorporated from indexed Blocksmith/GitBook summaries and cross-checked against workspace `docs/` and source).

## 9. Maintenance Guidelines

1. Re-verify claims whenever `pom.xml`, `plugin.yml`, or Java packages change.
2. Keep stable IDs (`FR-`, `MOD-`, `FEAT-`, `RSK-`, `TC-`) unchanged across updates.
3. Never document planned features as `VERIFIED` until implemented in source code.
4. Keep the repository's `documentation/` folder separate from `src/main/java` and `src/main/resources`.
