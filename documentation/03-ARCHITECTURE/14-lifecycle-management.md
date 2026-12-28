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
    NG->>NG: updateCheck() (async)
    NG->>GM: requestChunkLoad(chunk) for all loaded chunks
    Note over NG: +40 ticks later: reload generators & async refreshActiveGenerator()
```

## Shutdown Sequence (`NextGens#onDisable()`)

1. Set `STOPPING = true` (blocks breaks, pickups, upgrades, repairs, chunk loads, refund deliveries).
2. `refundManager.stop()` (stops timer, clears `scheduled` and `nextReminder`).
3. `ExecutorManager.shutdown()` (cancels scheduled tasks & stops update checker — see `CHANGELOG.md` 1.3.7).
4. `GeneratorTask.flush()` (destroys holograms unless `HolographicDisplays` plugin is installed — bug!).
5. `save()`: calls `refundManager.saveAll()` and `eventManager.save()` (`data.yml`).
6. `dbm.close()` (sets `closing = true`, runs `flushGeneratorWrites()`, logs severe error if unsaved writes remain, closes HikariCP pool).
7. `MDLib.shutdown()` (runs last in `finally` so persistence errors can still log!).

> [!WARNING]
> **Shutdown Omissions**: `onDisable()` does **not** call `userRepository.saveUsers(...)` (relying on immediate per-command/per-sell saves; `PlayerSettingsInventory` toggles and `GeneratorTask` autosell stats can be lost!) and does **not** drain `DiscordExecute.messageQueue`.
