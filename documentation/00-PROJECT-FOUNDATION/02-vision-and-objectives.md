---
id: FND-002
title: Vision and Objectives
status: inferred
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/config.yml
  - src/main/resources/plugin.yml
  - update_logs/1.2.2.yml
  - docs/holograms.md
  - docs/refunds.md
related_documents:
  - 01-project-overview.md
  - 03-problem-statement.md
  - 06-product-principles.md
---

# Vision and Objectives

> [!NOTE]
> Because this is a reverse-engineering document for an existing purchased plugin, product vision is marked `INFERRED` from repository headers, update logs, architectural investments, and official vendor descriptions (`EXTERNAL`).

## Product Vision

Per the `config.yml` header (lines 8–10):
> *"We are aiming to be the #1 gens tycoon plugin on the market. We want to provide simple and rich configuration, so you can customize it the way you like."*

Combined with vendor docs (`https://docs.blocksmith.studio/nextgens/features-and-installation`), the product targets high-player-count Gens/Tycoon servers seeking low-overhead, configurable generator automation with modular multi-file definitions and Folia compatibility.

## Observed Engineering Objectives

| Objective | Evidence in Codebase | Status |
|---|---|---|
| **Performance on large servers** | Chunk-indexed lazy generator loading (`generatorsByChunk`), batched SQL writes (100 rows/batch, latest-state coalescing), `ConcurrentHashMap` caches. | `VERIFIED` (`DatabaseManager.java`, `GeneratorManager.java`) |
| **Safe item & generator handling** | Persistent overflow delivery queue (`RefundManager`), `activeSales` inventory locking, `GeneratorActionHelper` reservations, `GeneratorDupeFixListener` break cooldown, `NextGens.STOPPING` shutdown guard. | `VERIFIED` (`RefundManager.java`, `SellManager.java`, `GeneratorActionHelper.java`) |
| **Multi-platform server support** | `folia-supported: true`, MDLib `ExecutorManager` scheduling abstractions, reflective Folia entity scheduler bridge in `RefundManager`, Java 21 bytecode emitted from JDK 25 build. | `VERIFIED` (`plugin.yml`, `pom.xml`, `RefundManager.java`) |
| **Rich operator configurability** | 12 runtime YAML configs, multi-file `generators/` directory loading, customizable GUIs (`gui/*.yml`), command name/alias overrides, auto-updating config via `ConfigUpdater`. | `VERIFIED` (`NextGens.java:282-322`) |
| **Ecosystem interoperability** | Soft-depends and hooks for Vault, PlaceholderAPI, 3 hologram plugins, ShopGUIPlus, SuperiorSkyblock2, BentoBox, WildTools, DeluxeSellwands, LWC, Bolt, AdvancedChests, Slimefun, Discord webhooks. | `VERIFIED` (`NextGens.java:240-278`) |
| **Modularity & maintainability** | Rewritten in `1.2.2` (`update_logs/1.2.2.yml`: *"Complete recode of the plugin, increasing the modularity aspect"*), introducing `SellMultiplierProvider`, `HologramProvider`, `GensRequirement`, and `RoutedCommand`. | `VERIFIED` (`update_logs/1.2.2.yml`) |
| **Backward compatibility** | Preserves `api-version: '1.21'`, reuses server-provided JDBC drivers, avoids loading optional hologram classes unless needed (`docs/holograms.md`). | `VERIFIED` (`AGENTS.md`, `HologramManager.java`) |
