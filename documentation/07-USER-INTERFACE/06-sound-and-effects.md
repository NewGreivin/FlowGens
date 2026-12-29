---
id: UI-006
title: Sound and Visual Effects
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/utils/PlayableSound.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/helpers/GeneratorParticle.java
  - src/main/java/com/muhammaddaffa/nextgens/utils/Utils.java
related_documents:
  - 05-message-system.md
---

# Sound and Visual Effects

## Configurable Sounds (`PlayableSound`)
- Parsed from `sound.name`, `sound.volume`, `sound.pitch` inside `sell-options`, `generator-place-options`, `generator-break-options`, `generator-upgrade-options`, `corrupt-fix-options`.
- Uses MDLib `XSound.of(name)`; if not found, falls back to raw `player.playSound(loc, name, volume, pitch)` (supports custom resource-pack sounds).
- **Single Playback (`PlayableSound.java:19-30`)**: Resolves `XSound.of(this.name)` and plays once (falling back to `player.playSound(...)` for custom sound names), skipping null/blank sound names. *(Double-playback bug fixed in `1.3.7`.)*

## Hardcoded Sounds
- `Utils.bassSound()`: `XSound.BLOCK_NOTE_BLOCK_BASS` (`1.0f, 2.0f`) on denials/errors.
- `PickupCommand`: `XSound.ENTITY_PLAYER_LEVELUP` (`1.0f, 2.0f`).
- `NotifyTask`: `XSound.BLOCK_NOTE_BLOCK_PLING` (called async!).
- `SellwandManager`: `XSound.ENTITY_ITEM_BREAK` (`1.0f, 1.0f`) on sellwand break.
- `PlayerSettingsInventory`: `XSound.UI_BUTTON_CLICK` / `XSound.ENTITY_VILLAGER_NO`.
- `ViewInventory`: `XSound.UI_BUTTON_CLICK`.

## Particles (`GeneratorParticle`)
- `successParticle(Block, Generator)`: Spawns `XParticle.BLOCK` (`30`, offset `0.5`, speed `2.5`, `createBlockData()`) and `XParticle.HAPPY_VILLAGER` (`50`, offset `0.5`, speed `2.5`) at `loc + (0.5, 0.85, 0.5)`.
- **Bugs**: Invoked off main/region thread in all 4 callers (`GeneratorPlaceListener`, `GeneratorBreakListener`, `GeneratorFixHelper`, `GeneratorUpdateHelper`); `createBlockData()` throws `IllegalArgumentException` for non-block materials.
