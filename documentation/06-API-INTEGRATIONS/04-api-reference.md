---
id: API-DEV-001
title: Public Developer API Reference
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/api/GeneratorAPI.java
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/java/com/muhammaddaffa/nextgens/hologram/HologramManager.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/multipliers/SellMultiplierRegistry.java
related_documents:
  - 03-events-reference.md
  - 06-hooks-and-extensions.md
---

# Public Developer API Reference

Cross-referenced with vendor documentation [Developer API](https://docs.blocksmith.studio/nextgens/developer-api) (`EXTERNAL`).

## Entry Point
```java
GeneratorAPI api = NextGens.getApi();
```

## `GeneratorAPI` Public Methods (`api/GeneratorAPI.java`)

| Method | Return | Behavior |
|---|---|---|
| `getGenerator(@NotNull String id)` | `@Nullable Generator` | Looks up template by ID. |
| `getGenerator(@NotNull ItemStack stack)` | `@Nullable Generator` | Looks up template from item PDC `nextgens_generator_id`. |
| `getActiveGenerator()` | `Collection<ActiveGenerator>` | Returns all loaded active generators. |
| `getActiveGenerator(@NotNull UUID uuid)` | `@NotNull List<ActiveGenerator>` | Streams and filters active generators by owner UUID. |
| `getActiveGenerator(@Nullable Block block)` | `@Nullable ActiveGenerator` | Null-safe wrapper over `Location` lookup. |
| `getActiveGenerator(@NotNull Location location)` | `@Nullable ActiveGenerator` | Looks up active generator by serialized location. |
| `unregisterGenerator(@NotNull Block \| @NotNull Location)` | `void` | Unregisters generator and queues DB deletion. |
| `giveGenerator(@NotNull Player \| @NotNull OfflinePlayer \| @NotNull UUID, @NotNull String id)` | `void` | Queues 1 generator via `RefundManager#delayedGiveGeneratorItem()`. |
| `getUser(@NotNull Player \| @NotNull UUID)` | `@NotNull User` | Returns or creates cached `User` (throws while loading!). |
| `getGeneratorLimit(@NotNull Player player)` | `int` | Delegates to `UserManager#getMaxSlot(player)`. |
| `getGeneratorBonusPlace(@NotNull Player \| @NotNull UUID)` | `int` | Returns `user.getBonus()`. |
| `getGeneratorCurrentPlaced(@NotNull Player \| @NotNull UUID)` | `int` | Returns `generatorManager.getGeneratorCount(uuid)`. |
| `getWorth(@Nullable ItemStack stack)` | `@Nullable Double` | Priority: reject gen item → ShopGUIPlus → PDC → custom → material. |
| `createSellwand(double multiplier, int uses)` | `@NotNull ItemStack` | Delegates to `SellwandManager#create()`. |
| `updateSellwand(@Nullable ItemStack stack)` | `void` | Updates sellwand lore/display name from PDC. |
| `getActiveEvent()` | `@Nullable Event` | Currently running global event. |
| `getEvent(String id)` | `@Nullable Event` | Case-sensitive lookup by ID. |
| `getRandomEvent()` | `@NotNull Event` | Delegates to `EventManager#getRandomEvent()` *(bug risk!)*. |
| `getEvents()` | `@NotNull List<Event>` | Returns copy of loaded events list. |

*(Note: `getActiveGenerator(Player)` is commented out in `GeneratorAPI.java:63-66`.)*

## Additional Extension Points
- `NextGens.getInstance().getMultiplierRegistry().registerMultiplier(SellMultiplierProvider)`
- `HologramManager.register(HologramProvider)` / `HologramManager.unregister(String id)`
