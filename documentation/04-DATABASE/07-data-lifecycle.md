---
id: DB-007
title: Data Lifecycle
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
related_documents:
  - 04-player-data.md
  - 05-generator-data.md
---

# Data Lifecycle

| Entity | Created | Loaded | Updated / Flushed | Deleted |
|---|---|---|---|---|
| **User (`nextgens_user`)** | Lazy `computeIfAbsent` in `UserManager#getUser(UUID)` | All rows loaded once async in `onEnable()` | Async `saveUser()` on admin max/multi cmds, trust cmds, `performSell()` *(missing: settings GUI, gen autosell, shutdown)* | Never deleted automatically |
| **Generator (`nextgens_generator`)** | `GeneratorManager#registerGenerator()` | Index on boot (`loadChunkCoords()`); rows lazily on `ChunkLoadEvent` / `PlayerMoveEvent` | Coalesced async batch (100 rows) + `onDisable()` flush | `unregisterGenerator()` queues delete (pickup, `/pickupgens`, `/gens view`, `/gens removegenerators`, explosion w/ `anti-explosion: false`, island removal) |
| **Pending Refund (`data.yml` `items.*`)** | `RefundManager#refundGenerators()` | `RefundManager#load()` in `onEnable()` | Saved synchronously on every enqueue and partial/full delivery + `onDisable()` `saveAll()` | Removed from `items.<uuid>` when list becomes empty |
| **Event State (`data.yml` `events.*`)** | `EventManager#save()` | `EventManager#load()` in `onEnable()` | Saved on `onDisable()` only (NOT periodically!) | Overwritten with `null` when no event active on disable |
| **Generator Break Cooldown** | `GeneratorDupeFixListener` | In-memory `HashMap` | Updated on every break | **Never evicted** (leak) |
| **Trust Invitations** | `User#addInvitation()` *(unused)* | In-memory `ConcurrentHashMap` | 60s expiry checked on read | Removed lazily on `getValidInvitation()` |
