---
id: ARCH-011
title: Service Layer
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/managers/GeneratorManager.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellManager.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
  - src/main/java/com/muhammaddaffa/nextgens/events/managers/EventManager.java
related_documents:
  - 03-system-components.md
---

# Service / Manager Layer

NextGens has no separate `*Service` naming layer; domain logic is encapsulated in **Manager**, **Repository**, **Calculator**, **Registry**, and **Helper** classes:

| Class | Role | Statefulness | Synchronization |
|---|---|---|---|
| `GeneratorManager` | Generator template registry, placed generator cache, chunk index, DB coordinator | Stateful (`ConcurrentHashMap`s) | `synchronized` on lifecycle/load methods |
| `EventManager` | Event catalog, active event rotation, countdown, Discord trigger, persistence | Stateful (`ArrayList`, fields) | **None** (thread-safety bug) |
| `SellManager` | Inventory & single-item selling, event dispatch, Vault deposit/rollback, visuals | Stateful (`activeSales`) | `ConcurrentHashMap.newKeySet()` per `Inventory` object |
| `SellDataCalculator` | Additive multiplier sum, limit cap, payout formula | Stateless (static) | Pure function reading config |
| `SellMultiplierRegistry` | Registry of 5 `SellMultiplierProvider`s | Stateful (`ArrayList`) | **None** |
| `SellwandManager` | Sellwand PDC factory, executor, and lore updater | Stateless | Delegates lock to `SellManager` |
| `AutosellManager` | 1s online-player inventory autosell ticker | Stateless record | Global `syncTimer` + Folia `EntityScheduler` dispatch (`1.3.7`) |
| `WorthManager` | Material & custom item worth lookup tables | Stateful (`HashMap`s) | **None** (reload race) |
| `UserManager` | In-memory user cache, loading gate, max-slot calculation | Stateful (`ConcurrentHashMap`, `volatile loading`) | Thread-safe map |
| `UserRepository` | SQL CRUD batching for `nextgens_user` | Stateless | JDBC try-with-resources |
| `RefundManager` | Persistent `data.yml` overflow queue + retry scheduler | Stateful maps/sets | `synchronized` methods |
| `HologramManager` | Provider registry + deterministic lazy selector | Stateful (`synchronizedMap`) | Synchronized snapshot |
| `GeneratorActionHelper` | Action reservation set, ownership checks, guarded Vault withdraw/refund | Static `pending` set | `ConcurrentHashMap.newKeySet()` |
| `GeneratorFixHelper` | Single & bulk repair transactions | Stateless | `synchronized(generatorManager)` |
| `GeneratorUpdateHelper` | Single & bulk-target upgrade transactions | Stateless | `synchronized(generatorManager)` |
