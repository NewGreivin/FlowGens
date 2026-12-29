---
id: FD-GEN-006
title: Generator Management
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/commands/PickupCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/subcommands/ViewCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/commands/subcommands/TrustCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/ViewInventory.java
  - src/main/java/com/muhammaddaffa/nextgens/refund/RefundManager.java
related_documents:
  - 04-generator-system.md
  - 19-player-profiles.md
---

# Generator Management

Players and staff manage placed generators through four implemented channels:

1. **In-World Interaction**: Place (`BlockPlaceEvent`), pick up (`LEFT` or block break when `animation-break: true`), repair (`SHIFT_RIGHT` on corrupted), upgrade (`SHIFT_RIGHT` on uncorrupted). Configurable in `config.yml` `interaction.*`.
2. **Bulk Pickup (`/pickupgens [player]`)**: Unregisters all generators for the target player under `synchronized(manager)`, skipping corrupted ones if `broken-pickup: false`, sets blocks to `Material.AIR`, and delivers all removed items through `RefundManager#giveGeneratorItems()`. *(Minor bug: self-pickup sends both `force-pickup` and `pickup-gens` messages; Folia region risk on `setType(AIR)`.)*
3. **Generator List GUI (`/gens view [player]`)**: Paginated `ViewInventory` showing each active generator with `{x}`, `{y}`, `{z}`, `{world}` coordinates. Clicking picks up the generator via `RefundManager` if the viewer has `nextgens.pickupgui` (own) or `nextgens.pickupgui.others` (other). *(Bugs: omitting `[player]` fails with `invalid-user`; does not check `broken-pickup` or `NextGens.STOPPING`; reads `generator-break-options` from `view_gui.yml` instead of `config.yml`; accepts any click type, not just left-click.)*
4. **Trust Sharing (`/gens trust add|remove|list`)**: Adds/removes player `UUID`s in `user.member_set` (persisted asynchronously to `nextgens_user`). Trusted members can break, upgrade, and repair the owner's generators. *(Note: `User#invitationMap` implements 60s invitations, but `TrustCommand` adds members immediately without an invite/accept flow!)*
5. **Skyblock Island Cleanup**: `SSB2Listener` and `BentoListener` automatically remove and optionally refund (`island-pickup: true`) only the generators inside the affected island (`isInside` / `inIslandSpace`) across loaded and unloaded chunks (deferred lazy AIR cleanup via `nextgens_pending_removals`, `owner` index, `O(k)` lookup, per-UUID lock). *(Fixed in `1.3.7`.)*
