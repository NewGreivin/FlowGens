---
id: FND-001
title: Project Overview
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
  - 02-vision-and-objectives.md
  - 04-project-scope.md
  - 09-existing-software-assessment.md
---

# Project Overview

## Summary

**NextGens** is a commercial Minecraft Gens/Tycoon plugin currently attributed to **NewGreivin** (forked from `com.muhammaddaffa`, Blocksmith Studio) and built for Bukkit-derivative servers supporting Minecraft `1.21+` (`Spigot`, `Paper`, and `Folia`). Its core value proposition is providing a complete, configurable generator-driven economy loop where players acquire, place, protect, repair, upgrade, and monetize tiered resource generators while competing under dynamic global events and world boosts.

| Attribute | Value | Verification |
|---|---|---|
| Plugin Name | `NextGens` | `VERIFIED` (`plugin.yml:1`) |
| Maven Coordinates | `com.muhammaddaffa:NextGens:1.3.7` | `VERIFIED` (`pom.xml:7-9`) |
| Release State | `1.3.7 — Unreleased` (last released: `1.3.6`) | `VERIFIED` (`CHANGELOG.md:3-12`) |
| Entry Point | `com.muhammaddaffa.nextgens.NextGens` | `VERIFIED` (`plugin.yml:3`) |
| Minimum API Version | `1.21` | `VERIFIED` (`plugin.yml:4`) |
| Bytecode Target | Java `21` (built with JDK `25`) | `VERIFIED` (`pom.xml:16`, `AGENTS.md`) |
| Folia Support | `folia-supported: true` | `VERIFIED` (`plugin.yml:10`) |
| Load Phase | `POSTWORLD` | `VERIFIED` (`plugin.yml:8`) |
| Required Dependencies | `Vault`, `PlaceholderAPI` | `VERIFIED` (`plugin.yml:9`) |
| Author / Website | `NewGreivin` / `https://muhammaddaffa.com` | `VERIFIED` (`plugin.yml:5,7`) |
| Spigot / BuiltByBit IDs | *Removed* (`111857` / `30903` deleted in `1.3.7`) | `VERIFIED` (`NextGens.java`) |
| bStats Plugin ID | *Removed* (`19417` and `bstats-bukkit` deleted in `1.3.7`) | `VERIFIED` (`NextGens.java`, `pom.xml`) |
| Vendor Docs | `https://docs.blocksmith.studio/nextgens/features-and-installation` | `EXTERNAL` |

## What the Plugin Does

1. **Generator Lifecycle**: Loads generator definitions from `generators.yml` and `generators/*.yml` (28 bundled tiers across 3 files), tracks placed generators per chunk in SQLite/MySQL, protects them from environmental/player griefing, and spawns timed item drops or console commands.
2. **Tiered Upgrades & Requirements**: Supports linear `next-generator` upgrade chains with configurable Vault costs, permission/PlaceholderAPI requirements, single-block upgrade GUI (`/upgradegens` bulk menu and shift-right-click menu), and cashback rewards.
3. **Corruption ("Power Outages")**: Periodically corrupts a percentage of active generators, spawning optional holograms and requiring repair via money (GUI, shift-right-click, `/repairgens`, or admin `/gens repair`).
4. **Global Events & World Boosts**: Schedules cyclic or random server-wide events (`sell_multiplier`, `generator_upgrade`, `generator_speed`, `drop_multiplier`, `mixed_up`) plus per-world multipliers and generator whitelists, with optional Discord webhook notifications.
5. **Economy & Selling Pipeline**: Overrides `/sell`, provides `/worth`, hand-sell interactions, persistent NBT/PDC sellwands (with LWC/Bolt/SSB2/BentoBox/AdvancedChests checks), additive sell multiplier providers (event, permission, sellwand, user, world), and inventory/generator auto-sell.
6. **Player Management & Pending Delivery**: Persists bonus slots, multipliers, sell stats, notification toggles, and trusted generator members per player UUID. Delivers overflow/offline generators via a persistent `data.yml` refund queue with automated retries and reminders.
7. **Extensibility**: Exposes `GeneratorAPI`, 11 custom Bukkit events, a `SellMultiplierRegistry`, a `HologramProvider` registry, and 23 PlaceholderAPI placeholders (`%nextgens_*%`).

## Repository Provenance & Vendor Docs Reconciliation

The vendor documentation (`https://docs.blocksmith.studio/nextgens/*`) summarizes NextGens as an optimized tycoon/gens plugin with up to 28 bundled generator tiers, corruption waves, events, sellwands, auto-sell, multipliers, cashback, holograms, placeholders, and a developer API (`EXTERNAL`). This matches the core implementation in source code; specific differences (such as missing default config keys, broken/unimplemented help commands, and dependency version drift) are documented in [`09-existing-software-assessment.md`](09-existing-software-assessment.md) and [`../13-ROADMAP-CHANGELOG/04-known-issues.md`](../13-ROADMAP-CHANGELOG/04-known-issues.md).
