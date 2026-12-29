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
| `GeneratorTask.java` | `world.isChunkLoaded()`, `CorruptedHologram#spawn()`/`destroy()`, `Bukkit.getPlayer(UUID)` | Main thread (Spigot/Paper) or `region` (Folia) | Fixed in `1.3.7`. |
| `NotifyTask.java` | `player.playSound(player.getLocation(), ...)` | `asyncTimer` → `sync` (+ Folia `EntityScheduler`) | Fixed in `1.3.7`. |
| `GeneratorPlaceListener.java`, `GeneratorBreakListener.java`, `GeneratorFixHelper.java`, `GeneratorUpdateHelper.java` | `GeneratorParticle.successParticle()` / `breakParticle()` (`spawnParticle`, cached `BlockData`) | Owning main thread or Folia `region` | Fixed in `1.3.7`. |
| `RepairCommand.java` | `GeneratorManager#repairOwnerGeneratorsAsync` / `repairAllGeneratorsAsync` | Synchronized memory + async SQL + `sync` message callback | Fixed in `1.3.7`. |
| `GeneratorManager.java:611` | `active.getLocation().getBlock().getType()` | Called from `async(refreshActiveGenerator)` only if `active.getGenerator() == null` | Rare fallback path; unsafe async block read if triggered. |
| `AutosellManager.java` | `player.getInventory()`, `VaultEconomy.deposit()` | Global `syncTimer` + Folia `EntityScheduler` | Fixed in `1.3.7` (dispatched onto owning `EntityScheduler` on Folia). |
| `UpgradeGensInventory.java` | `upgradeGenerator()`, `gui.setItem()`, `VaultEconomy` | Global `syncTimer` | Task leak fixed in `1.3.7`; still global `syncTimer` on Folia. |
| `ViewInventory.java` | `GeneratorManager#clearGeneratorBlock` | Owning main thread / Folia `region` / lazy chunk cleanup | Fixed in `1.3.7`. |
| `EventManager.java` | `eventList`, `activeEvent`, `waitTime` | `CopyOnWriteArrayList` + `volatile` state | Fixed in `1.3.7`. |
| `DiscordExecute.java` | `NextGens.WEBHOOK_CONFIG.getConfig()` | `asyncTimer` (stopped via `DiscordExecute.shutdown()`) | Low risk during `/gens reload`. |
