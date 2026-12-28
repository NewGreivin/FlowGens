---
id: FD-GEN-011
title: Storage System
status: not_implemented
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
  - docs/refunds.md
related_documents:
  - 10-resource-collection.md
  - ../04-DATABASE/01-database-overview.md
---

# Storage System

> [!IMPORTANT]
> Status: **`NOT IMPLEMENTED`** for resource/drop virtual storage, generator banks, or chunk collectors.

NextGens does **not** implement virtual resource storage, internal generator buffers, stash chests, or collector hoppers. Those capabilities are left to vanilla Minecraft containers, `AdvancedChests` (supported for sellwand selling), or external collector plugins (`EXTERNAL`).

## Only Implemented Pending Item Buffer: `RefundManager`

The sole plugin-managed item buffer is the **Pending Generator Refund Queue** (`src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java`):
- **Stores**: Only undelivered **generator IDs** (not drops, not arbitrary items) as `List<String>` under `items.<player-UUID>` in `data.yml`.
- **Triggers**: Admin `/gens give`, `/pickupgens`, `/gens view` pickups, `/genshop` purchases, first-join generators, `drop-on-break: false` pickups, SSB2/BentoBox `island-pickup: true` removals, and `GeneratorAPI#giveGenerator()`.
- **Delivery**: Automatic on login and retried every 1 second for online players; fills partial stacks and empty storage slots (ignores armor/offhand). No claim command exists.
- **Reminders**: Immediate + every 60 seconds via `messages.pending-refund` (`{generators}`, `{slots}`).
- **Unknown IDs**: Retained in `data.yml` with a logged warning (once per ID) until the generator definition is restored.
