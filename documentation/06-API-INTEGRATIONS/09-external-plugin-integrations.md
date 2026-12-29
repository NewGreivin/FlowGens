---
id: API-EXT-001
title: External Plugin & Service Integrations
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/hologram/imp/DecentHologramsProvider.java
  - src/main/java/com/muhammaddaffa/nextgens/hologram/imp/FancyHologramProvider.java
  - src/main/java/com/muhammaddaffa/nextgens/hologram/imp/HolographicDisplaysProvider.java
  - src/main/java/com/muhammaddaffa/nextgens/hooks/bento/BentoListener.java
  - src/main/java/com/muhammaddaffa/nextgens/hooks/ssb2/SSB2Listener.java
  - src/main/java/com/muhammaddaffa/nextgens/sellwand/listeners/SellwandListener.java
  - src/main/java/com/muhammaddaffa/nextgens/discord/DiscordExecute.java
  - src/main/java/com/muhammaddaffa/nextgens/discord/DiscordWebHook.java
related_documents:
  - 05-dependency-integrations.md
---

# External Plugin & Service Integrations

## Hologram Plugins
- **DecentHolograms** (`2.10.2`): `DHAPI.createHologram` / `DHAPI.getHologram(name).destroy()`. No pre-existence check on create.
- **FancyHolograms** (`2.10.0` in `pom.xml` and `docs/holograms.md`): Direct API imports (`FancyHologramsPlugin`, `TextHologramData`). Non-persistent (`setPersistent(false)`). Reads `holograms.fancyholograms.*` (`billboard`, `scale`, `text-alignment`, `text-shadow`, `see-through`, `background`). Note: `parseBackground` lacks `.trim()` and rejects ARGB hex.
- **HolographicDisplays** (`3.0.5`): `HolographicDisplaysAPI.get(plugin).createHologram(Position.of(loc))`. Ignores `name`, matches by exact `Location` on destroy.

## Skyblock Plugins
- **BentoBox** (`3.23.4`): `BentoListener` (`IslandPreclearEvent`, `TeamKickEvent`, `TeamLeaveEvent` at `HIGHEST`, `ignoreCancelled=true`; `TeamJoinEvent` wipe removed in `1.3.7`), island-scoped via `island.inIslandSpace(location)` with lazy unloaded-chunk cleanup (`nextgens_pending_removals`) and bounded retry; `SellwandListener` checks `islandAt.getMemberSet().contains(uuid)` (blocks wilderness/coop!).
- **SuperiorSkyblock2** (`2026.3`): `SSB2Listener` (`IslandDisbandEvent`, `IslandKickEvent`, `IslandQuitEvent`, `IslandBanEvent` at `MONITOR`, `ignoreCancelled=true`; `BlockStackEvent` at `HIGHEST`, `ignoreCancelled=true` — fixed in `1.3.7`), island-scoped via `island.isInside(location)` with lazy unloaded-chunk cleanup and bounded retry; `SellwandListener` checks player island UUID == island-at UUID.
- **Critical Bug in Both**: `check()` removes **ALL** generators owned by the player across every world/island (not scoped to the affected island), calls `refundGenerators` even when empty, and never calls `GeneratorTask.destroy(active)`.

## Protection & Container Plugins
- **Bolt** (`1.2.22`): Fails closed (`bolt == null || !bolt.canAccess(block, player, "interact")`).
- **LWC** (`2.4.2`): `canAccessProtection(player, block)`.
- **AdvancedChests** (`3.3`): Collects all page inventories (`InteractiveInventory::getBukkitInventory`), additionally enforces `owner || advancedchests-member-sell`.

## Shop & Sellwand Price Hooks
- **ShopGUIPlus** (`3.2.0`): `ShopGuiPlusApi.getItemStackPriceSell(stack)` (when `sell-options.hook_shopguiplus: true` and no `nextgens_drop_value` PDC).
- **WildTools** (`2026.3`): `setPricesProvider((p, stack) -> api.getWorth(stack))` (gated by `sellwand.hooks.wildtools`).
- **DeluxeSellwands** (`32c`): Registers `"NEXTGENS"` price handler returning `null` when `getWorth` is `null`, non-finite, or `<= 0` *(unboxing NPE fixed in `1.3.7`)*.

## Slimefun (`RC-37`)
- `GeneratorSlimefunPreventionListener` cancels `ExplosiveToolBreakBlocksEvent` when `Slimefun` is enabled (`NextGens.java:267`; `"Slimfun"` typo fixed in `1.3.7`).

## Discord Webhooks (`discord/`)
- Async batched worker (`DiscordExecute`) using `HttpsURLConnection` (`DiscordWebHook`, 10s connect/read timeouts, max 3 retries, `2,000` char split, `4,096` embed limit, bounded `256`-chunk queue).
- Placeholders: `{event-name}`, `{duration}`, `{next-duration}`.
- **Hardening (`1.3.7`)**: Silent early exit when `webhook-event.url` is blank; strict `https://` official Discord domain + `/api/webhooks/` validation (`URI#toURL`, redirects disabled); full RFC 8259 JSON escaping (`\t`, `\b`, `\f`, control chars `U+0000`–`U+001F`); `"allowed_mentions":{"parse":[]}`; clean stop via `DiscordExecute.shutdown()` in `NextGens#onDisable()`.
