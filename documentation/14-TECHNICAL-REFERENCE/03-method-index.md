---
id: REF-003
title: Key Method Index
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/java/com/muhammaddaffa/nextgens/api/GeneratorAPI.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/managers/GeneratorManager.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellManager.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
related_documents:
  - 01-complete-class-index.md
---

# Key Method Index (High-Traffic & Architectural Entry Points)

| Method | Class | Visibility | Purpose |
|---|---|---|---|
| `onLoad()` / `onEnable()` / `finishStartup()` / `onDisable()` | `NextGens` | `public` / `private` | Lifecycle bootstrap, async DB load, hook wiring, graceful flush |
| `getApi()` | `NextGens` | `public static` | Lazy singleton `GeneratorAPI` |
| `getWorth(ItemStack)` | `GeneratorAPI` | `public` | Multi-source worth resolver |
| `loadGenerators()` / `refreshActiveGenerator()` | `GeneratorManager` | `public` | Multi-file YAML loader & live refresh |
| `registerGenerator(...)` / `unregisterGenerator(...)` | `GeneratorManager` | `public synchronized` | State + index + DB mutation |
| `loadChunkCoords()` / `requestChunkLoad(Chunk)` | `GeneratorManager` | `public` | Chunk-lazy index & async hydration |
| `getRandomDrop()` / `createItem(int)` | `Generator` | `public` | Weighted drop pick & PDC item factory |
| `fromConfig(...)` / `getItem()` / `spawn(...)` | `Drop` | `public` | Drop parsing, PDC tagging, drop/cmd execution |
| `corruptGenerators()` / `getPossiblyInfectedGenerators()` | `CorruptionTask` | `public` / `private` | Corruption sampling & sync dispatch |
| `run()` / `flush()` / `destroy(ActiveGenerator)` | `GeneratorTask` | `public` | 5-tick production & hologram lifecycle |
| `upgradeGenerator(...)` | `GeneratorUpdateHelper` | `public static` | Transactional upgrade pipeline |
| `fixGenerator(...)` / `fixGenerators(...)` | `GeneratorFixHelper` | `public static` | Single & bulk repair transactions |
| `withdraw(Player, double, BooleanSupplier)` | `GeneratorActionHelper` | `static` | Guarded Vault withdrawal w/ stale refund |
| `calculateSellData(...)` | `SellDataCalculator` | `public static` | Additive multiplier sum, cap & payout math |
| `performSell(...)` / `sell(Player, ItemStack)` | `SellManager` | `public` | Locked inventory sale & direct item auto-sell |
| `action(...)` / `update(ItemStack)` / `create(double, int)` | `SellwandManager` | `public` | Sellwand execution & PDC/lore management |
| `hasAccess(Player, Block)` | `SellwandListener` | `private` | Bolt, LWC, SSB2, BentoBox access gate |
| `getMaxSlot(Player)` | `UserManager` | `public` | Max generator slot calculator |
| `loadUsers()` / `saveUser(User)` / `saveUsers(List<User>)` | `UserRepository` | `public` | SQL CRUD for `nextgens_user` |
| `giveGeneratorItems(...)` / `refundGenerators(...)` / `deliver(Player)` | `RefundManager` | `public synchronized` | Overflow delivery & retry queue |
| `load()` / `register(HologramProvider)` | `HologramManager` | `public` / `public static` | Provider discovery & fallback |
| `connect()` / `queueGenerator(...)` / `flushGeneratorWrites()` / `close()` | `DatabaseManager` | `public` / `private` | HikariCP + coalesced batched SQL writer |
| `fromSerializedLocation(String)` | `ChunkCoord` | `public static` | Strict coordinate parser & validator |
| `getRandomEvent()` / `getNextEvent(boolean)` / `forceStart(Event)` | `EventManager` | `public` | Event rotation & admin overrides |
| `performCashback(...)` / `getCashback(Player)` | `Utils` | `public static` | Cashback permission & payout |
| `onRequest(OfflinePlayer, String)` | `GensExpansion` | `public` | PlaceholderAPI entry point |
| `sendDiscordNotification(JavaPlugin, String)` | `DiscordExecute` | `public static` | Async webhook queue enqueue |
