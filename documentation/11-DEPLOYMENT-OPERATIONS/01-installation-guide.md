---
id: OPS-001
title: Installation Guide
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/resources/plugin.yml
  - pom.xml
  - docs/holograms.md
related_documents:
  - 02-server-requirements.md
  - 03-deployment-guide.md
---

# Installation Guide

Cross-referenced with vendor documentation [Features & Installation](https://docs.blocksmith.studio/nextgens/features-and-installation) (`EXTERNAL`).

1. **Install required dependencies**: Place **Vault** (plus a Vault-compatible economy plugin such as EssentialsX) and **PlaceholderAPI** inside `plugins/`. Both are mandatory (`depend: [Vault, PlaceholderAPI]`).
2. **Install optional integrations** (as needed): `DecentHolograms`, `FancyHolograms`, `HolographicDisplays`, `ShopGUIPlus`, `SuperiorSkyblock2`, `BentoBox`, `WildTools`, `DeluxeSellwands`, `LWC`, `Bolt`, `AdvancedChests`, `Slimefun`.
3. **Install NextGens**: Copy the primary shaded `NextGens-1.3.7.jar` (never `original-NextGens-*.jar`) into `plugins/`.
4. **First boot**: Start the server. NextGens generates `config.yml`, `generators.yml`, `generators/elemental_generators.yml`, `generators/orion_generators.yml`, `events.yml`, `shop.yml`, `worth.yml`, `webhook.yml`, `data.yml`, `gui/*.yml`, and `generators.db` (if SQLite).
5. **Post-install checklist** *(recommended based on verified defaults)*:
   - Set `holograms.type` if using a specific hologram provider (`docs/holograms.md`).
   - Add `enabled: true` under `commands.repair_gens:` if you want `/repairgens` enabled.
   - Review `worth.yml` defaults (`stone`, `oak_wood`, `carrot`) to match your server economy *(bundled `generators.yml` & add-on pack pricing mismatches fixed in `1.3.7`)*.
   - ~~Fix `messages.multiplier-decrase` → `messages.multiplier-decrease` if desired.~~ *(Fixed in `1.3.7`.)*
   - Keep `events.random: false` until the inverted chance check bug is fixed.
   - Verify no player holds `nextgens.cashback.<n>` with `n > 100`.
