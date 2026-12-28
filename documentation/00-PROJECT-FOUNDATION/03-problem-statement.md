---
id: FND-003
title: Problem Statement
status: inferred
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/generators/managers/GeneratorManager.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
  - src/main/java/com/muhammaddaffa/nextgens/hologram/HologramManager.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/GeneratorPreventionListener.java
related_documents:
  - 01-project-overview.md
  - 02-vision-and-objectives.md
---

# Problem Statement

Vanilla Minecraft provides no native concept of upgradeable passive economy blocks ("generators"), player placement caps, dynamic server-wide multiplier events, or safe bulk item selling. Server owners building Gens/Tycoon experiences face six core operational problems that NextGens addresses:

| Problem | How NextGens Solves It | Status |
|---|---|---|
| **1. Persistent passive production at scale** | Tracks placed block generators in SQLite/MySQL (`nextgens_generator`) and loads only active chunks into memory using `ChunkCoord` indexing (`GeneratorManager#loadChunkCoords()`, `requestChunkLoad()`). | `VERIFIED` |
| **2. Item loss and inventory overflow** | Prevents dropped or lost generators during full-inventory grants, `/pickupgens`, shop purchases, first join, and island disbands by queuing leftovers in `data.yml` (`RefundManager`). | `VERIFIED` |
| **3. Economy & multiplier complexity** | Centralizes item valuation (`GeneratorAPI#getWorth()`), additive multiplier stacking with configurable caps (`SellDataCalculator`), sellwands (`SellwandManager`), and auto-sell (`AutosellManager`, `GeneratorTask`). | `VERIFIED` |
| **4. Griefing, exploits, and duplication** | Intercepts explosions, pistons, water flow, falling blocks, leaf decay, block fade, grindstones, crafting, drop-placement, and sponge absorption (`GeneratorPreventionListener`); applies break cooldown (`GeneratorDupeFixListener`) and transaction locks (`GeneratorActionHelper`, `SellManager#activeSales`). | `VERIFIED` |
| **5. Stagnant gameplay loops** | Introduces scheduled/random global events (`EventManager`), periodic corruption outages requiring repairs (`CorruptionTask`), tiered upgrades (`UpgradeGensInventory`, `UpgradeInventory`), and trust sharing (`TrustCommand`). | `VERIFIED` |
| **6. Fragmented Minecraft plugin ecosystems** | Abstracts holograms (`HologramProvider`), island cleanup (`SSB2Listener`, `BentoListener`), chest protections (`LWC`, `Bolt`, `AdvancedChests`), external pricing (`ShopGUIPlus`), and external sellwands (`WildTools`, `DeluxeSellwands`). | `VERIFIED` |
