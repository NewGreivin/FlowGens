---
id: API-HOOK-001
title: Hooks and Extension Points
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/hologram/HologramManager.java
  - src/main/java/com/muhammaddaffa/nextgens/hologram/HologramProvider.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/multipliers/SellMultiplierRegistry.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/multipliers/SellMultiplierProvider.java
related_documents:
  - 04-api-reference.md
  - 05-dependency-integrations.md
---

# Hooks and Extension Points

## 1. Custom Hologram Providers (`HologramManager`)
Cross-referenced with vendor docs [Holograms](https://docs.blocksmith.studio/nextgens/holograms) (`EXTERNAL`) and repo [`docs/holograms.md`](../../docs/holograms.md).
- Implement `HologramProvider` (`id()`, `pluginName()`, `default isAvailable()`, `spawn()`, `destroy()`).
- Register via `HologramManager.register(provider)` (stored in lowercase-keyed `LinkedHashMap`; duplicate IDs warn and are ignored).
- Built-in discovery order: `DecentHolograms` → `FancyHologram` (alias `FancyHolograms`) → `HolographicDisplays`.
- Unregister via `HologramManager.unregister(id)`.

## 2. Custom Sell Multiplier Providers (`SellMultiplierRegistry`)
- Implement `SellMultiplierProvider#getMultiplier(Player, User, SellwandData)`.
- Register via `NextGens.getInstance().getMultiplierRegistry().registerMultiplier(provider)`.
- Values `> 0` are summed additively inside `SellDataCalculator#calculateSellData()` and `GensExpansion` (`%nextgens_multiplier*%`).
- *(Note: `getMultipliers()` returns the mutable internal `ArrayList`, not thread-safe for concurrent registration during live sales.)*

## 3. Custom Event Listeners
Register standard Bukkit listeners for any of the 11 classes in `com.muhammaddaffa.nextgens.api.events.*` (see [`03-events-reference.md`](03-events-reference.md)).

## 4. Custom `Event.Type.CUSTOM` Global Events
`Event.Type.CUSTOM` is accepted by `events.yml` (`Event#createEvent()`) without built-in effect, allowing addons to poll `GeneratorAPI#getActiveEvent()` and apply custom behavior.
