---
id: API-DEP-001
title: Dependency Integrations
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - pom.xml
  - src/main/resources/plugin.yml
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 07-placeholderapi-integration.md
  - 08-vault-integration.md
  - 09-external-plugin-integrations.md
---

# Dependency Integrations Overview

| Plugin | Dependency Type | Active Hook? | Integration Mechanism |
|---|---|---|---|
| **Vault** | `depend` (required) | Yes | Via MDLib `VaultEconomy` (`getBalance`, `withdraw`, `deposit`). |
| **PlaceholderAPI** | `depend` (required) | Yes | `GensExpansion` (`%nextgens_*%`), `PlaceholderRequirement`, `SellwandManager`, `UpgradeInventory`. |
| **DecentHolograms** | `softdepend` | Yes | `DecentHologramsProvider` (`DHAPI`). |
| **FancyHolograms** | `softdepend` | Yes | `FancyHologramProvider` (direct API `de.oliver.fancyholograms.api.*`, `pom.xml: 2.10.0`). |
| **HolographicDisplays** | `softdepend` | Yes | `HolographicDisplaysProvider` (`HolographicDisplaysAPI`). |
| **ShopGUIPlus** | `softdepend` | Yes | `ShopGuiPlusApi.getItemStackPriceSell(stack)` in `GeneratorAPI#getWorth()`. |
| **SuperiorSkyblock2** | `softdepend` | Yes | `SSB2Listener` + `SellwandListener#hasAccess()`. |
| **BentoBox** | `softdepend` | Yes | `BentoListener` + `SellwandListener#hasAccess()`. |
| **WildTools** | `softdepend` | Yes | Price provider hook in `NextGens#hooks()` (`sellwand.hooks.wildtools`). |
| **DeluxeSellwands** | `softdepend` | Yes | `"NEXTGENS"` price handler in `NextGens#hooks()` *(null-safe in `1.3.7`)*. |
| **LWC** | `softdepend` | Yes | `canAccessProtection()` in `SellwandListener#hasAccess()`. |
| **Bolt** | `softdepend` | Yes | `BoltAPI#canAccess(block, player, "interact")` in `SellwandListener#hasAccess()`. |
| **AdvancedChests** | `softdepend` | Yes | Multi-page container selling in `SellwandListener#onInteract()`. |
| **Slimefun** | `softdepend` | Yes *(Fixed in `1.3.7`)* | Registers `GeneratorSlimefunPreventionListener` when `Slimefun` is enabled (`NextGens.java:267`). |
| **FabledSkyblock** | `softdepend` | No | Zero code references (`NOT IMPLEMENTED`). |
| **AxBoosters** | `softdepend` | No | Zero code references (`NOT IMPLEMENTED`). |
| **ItemsAdder** | `softdepend` | `UNVERIFIED` | Zero direct references in NextGens (may exist in shaded `MDLib`). |
| **MyWorlds / Multiverse-Core** | `softdepend` | Load order | Ensures worlds exist before `POSTWORLD` chunk indexing. |
| **PlotSquared / SquirrelID** | `pom.xml` only | No | Not even in `plugin.yml`; zero code references (`NOT IMPLEMENTED`). |
