---
id: PERF-003
title: Async Processing & Bukkit Thread-Safety Audit
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/GeneratorTask.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/CorruptionTask.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/runnables/NotifyTask.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorPlaceListener.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorBreakListener.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/helpers/GeneratorFixHelper.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/helpers/GeneratorUpdateHelper.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/subcommands/RepairCommand.java
related_documents:
  - ../03-ARCHITECTURE/13-concurrency-and-threading.md
---

# Async Processing & Unsafe Bukkit Access Audit

All confirmed unsafe off-thread / cross-region Bukkit API calls discovered in `src/main/java`:

| File & Line | Call Made Off Main/Region Thread | Context | Risk |
|---|---|---|---|
| `GeneratorTask.java:78,109-122` | `world.isChunkLoaded()`, `CorruptedHologram#spawn()`/`destroy()`, `Bukkit.getPlayer(UUID)` | `asyncTimer(20, 5)` | Paper/Folia async access exception; third-party hologram plugin crashes; `HashMap` CME. |
| `NotifyTask.java:72` | `player.playSound(player.getLocation(), ...)` | `asyncTimer` | Unsafe async entity/sound call. |
| `GeneratorPlaceListener.java:157-161` | `GeneratorParticle.successParticle()` (`spawnParticle`, `createBlockData`) | `ExecutorManager#async()` | Unsafe async world/particle mutation. |
| `GeneratorBreakListener.java:184` | `block.getWorld().spawnParticle(...)` | `ExecutorManager#async()` | Unsafe async world/particle mutation. |
| `GeneratorFixHelper.java:40-44` | `GeneratorParticle.successParticle()` | `ExecutorManager#async()` | Unsafe async world/particle mutation. |
| `GeneratorUpdateHelper.java:80-84` | `GeneratorParticle.successParticle()` | `ExecutorManager#async()` | Unsafe async world/particle mutation. |
| `RepairCommand.java:20-27` | `active.setCorrupted(false)` + `sendMessage` | `ExecutorManager#async()` | Race with `CorruptionTask` / `GeneratorFixHelper` / `PickupCommand`; unsaved! |
| `GeneratorManager.java:611` | `active.getLocation().getBlock().getType()` | Called from `async(refreshActiveGenerator)` | Unsafe async block read! |
| `AutosellManager.java` | `player.getInventory()`, `VaultEconomy.deposit()` | Global `syncTimer` + Folia `EntityScheduler` | Fixed in `1.3.7` (dispatched onto owning `EntityScheduler` on Folia). |
| `UpgradeGensInventory.java:171-249` | `upgradeGenerator()`, `gui.setItem()`, `VaultEconomy` | Global `syncTimer` | **Folia unsafe** (not dispatched to region/entity scheduler). |
| `ViewInventory.java:92` | `block.setType(Material.AIR)` | GUI click thread | **Folia unsafe** if chunk owned by different region. *(`PickupCommand`, `SSB2Listener`, and `BentoListener` now dispatch region-safely or defer to lazy chunk cleanup since `1.3.7`.)* |
| `EventManager.java:165-210` | `eventList`, `activeEvent`, `waitTime`, `WEBHOOK_CONFIG` | `asyncTimer(20, 2)` | Unsynchronized shared mutable state + config reads. |
| `DiscordExecute.java:71` | `NextGens.WEBHOOK_CONFIG.getConfig()` | `asyncTimer` | Unsynchronized YAML config read during reload. |
