---
id: CFG-004
title: Generators Configuration Schema
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/managers/GeneratorManager.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/Drop.java
  - src/main/resources/generators_example.yml
related_documents:
  - ../02-FUNCTIONAL-DESIGN/05-generator-types.md
---

# Generators Configuration Schema (`generators.yml`, `generators/*.yml`)

Every top-level `ConfigurationSection` key becomes a `Generator.id()` (non-sections like `data: []` on `generators.yml:2301` are skipped).

| Key | Type | Default / Required | Consumer | Notes |
|---|---|---|---|---|
| `<id>.display-name` | String | Required | `GeneratorManager` | Used in messages & holograms. |
| `<id>.interval` | Integer *(stored `double`)* | Required | `GeneratorManager` line 489 | Read with `getInt("interval")` — fractional seconds truncated! |
| `<id>.online-only` | Boolean (nullable) | `null` (uses global) | `GeneratorManager` | Per-generator override (`config.yml` `online-only`). |
| `<id>.corrupted.enabled` | Boolean | `false` | `GeneratorManager` | **Ignored by `CorruptionTask`!** |
| `<id>.corrupted.cost` | Double | `0.0` | `GeneratorFixHelper` | Vault repair cost. |
| `<id>.corrupted.chance` | Double | `0.0` | `CorruptionTask` | Tested against `nextDouble(101)`. |
| `<id>.upgrade.next-generator` | String | `null` | `GeneratorManager` | `"null"` disables upgrades. |
| `<id>.upgrade.upgrade-cost` | Double | `0.0` | `GeneratorUpdateHelper` | Vault upgrade cost. |
| `<id>.place-requirements.<k>` | Section | `[]` | `GeneratorManager#loadRequirement()` | `type`: `PERMISSION` (`permission`) or `PLACEHOLDER` (`placeholder`, `value`), plus `message`. |
| `<id>.upgrade-requirements.<k>` | Section | `[]` | `GeneratorManager#loadRequirement()` | Same format as `place-requirements`. |
| `<id>.item.*` | Section | Required | `ItemBuilder.fromConfig` | Supports `material`, `head;<b64>`, `item-model` (`namespace:key`, 1.21.4+), `display-name`, `lore`, `enchantments`, `flags`, `custom-model-data`. |
| `<id>.drops.<k>.chance` | Double | `0.0` | `Generator#getRandomDrop()` | Rounded integer weight (`Math.round(chance)`). |
| `<id>.drops.<k>.sell-value` | Double (nullable) | `null` | `Drop#fromConfig()` | Stored in `nextgens_drop_value` PDC. |
| `<id>.drops.<k>.commands` | List<String> | `[]` | `Drop#spawn()` | Console commands (`{x}`, `{y}`, `{z}`, `{world}`, `{world_lower}`, `{player}`). |
| `<id>.drops.<k>.item.*` | Section (nullable) | `null` | `Drop#fromConfig()` | Optional (command-only drop if absent — triggers NPE in autosell!). |
