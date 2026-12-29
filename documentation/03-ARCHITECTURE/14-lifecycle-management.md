---
id: ARCH-014
title: Lifecycle Management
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
  - 01-architecture-overview.md
  - ../08-CONFIGURATION/09-reload-behavior.md
---

# Lifecycle Management

## Startup Initialization Sequence

```mermaid
sequenceDiagram
    participant Bukkit as Server
    participant NG as NextGens
    participant MD as MDLib
    participant DB as DatabaseManager
    participant GM as GeneratorManager
    participant UR as UserRepository
    participant RM as RefundManager
    participant EM as EventManager

    Bukkit->>NG: onLoad()
    NG->>MD: MDLib.inject(this)
    Bukkit->>NG: onEnable()
    NG->>MD: MDLib.onEnable(this)
    NG->>NG: userManager.beginLoading(), STOPPING=false, LOADED_CHUNKS.clear()
    NG->>NG: keys(), configs(), update(), Settings.init(), hologramManager.load()
    NG->>DB: connect(), createGeneratorTable(), createUserTable()
    NG->>GM: loadGenerators()
    NG->>RM: load()
    NG->>EM: loadEvents(), load()
    NG->>NG: worthManager.load()
    par Async Data Load
        NG->>UR: loadUsers() (calls finishLoading)
        NG->>GM: loadChunkCoords() (chunkIndexReady=true)
    end
    Note over NG: On SQL error: disablePlugin(this)
    NG->>NG: sync(finishStartup)
    NG->>NG: commands(), listeners(), hooks(), tasks()
    NG->>RM: start()
    NG->>EM: startTask()
    NG->>GM: requestChunkLoad(chunk) for all loaded chunks
    Note over NG: +40 ticks later: reload generators & async refreshActiveGenerator()
```

## Shutdown Sequence (`NextGens#onDisable()`)

1. Set `STOPPING = true` (blocks breaks, pickups, upgrades, repairs, chunk loads, refund deliveries, Discord enqueues).
2. `DiscordExecute.shutdown()` (cancels active webhook worker and clears bounded queue).
3. `refundManager.stop()` (stops timer, clears `scheduled` and `nextReminder`).
4. `ExecutorManager.shutdown()` (cancels scheduled tasks).
5. `GeneratorTask.flush()` (destroys holograms).
6. `save()`: calls `refundManager.saveAll()`, `eventManager.save()` (`data.yml`), and `sellManager.flushDirtyUsersNow()` (persists dirty generator-autosell `User` stats).
7. `dbm.close()` (sets `closing = true`, runs `flushGeneratorWrites()`, logs severe error if unsaved writes remain, closes HikariCP pool).
8. `MDLib.shutdown()` (runs last in `finally` so persistence errors can still log!).

> [!NOTE]
> **Shutdown Persistence (`1.3.7`)**: `PlayerSettingsInventory` toggles save immediately on click, `SellManager` flushes dirty generator-autosell user stats inside `save()`, and `DiscordExecute.shutdown()` stops the webhook worker cleanly before `ExecutorManager.shutdown()`.
