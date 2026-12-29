---
id: RM-007
title: Technical Debt Register
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 04-known-issues.md
  - ../14-TECHNICAL-REFERENCE/08-risk-register.md
---

# Technical Debt Register

| Debt ID | Area | Description | Effort | Impact |
|---|---|---|---|---|
| `TD-001` | Concurrency | Refactor `CorruptionTask`, `NotifyTask`, `UpgradeGensInventory`, `ViewInventory`, and particle helpers to full Folia-safe region/entity scheduling. *(`GeneratorTask`, `AutosellManager`, `PickupCommand`, `SSB2Listener`, and `BentoListener` updated in `1.3.7`.)* | High | High |
| `TD-002` | Architecture | Reduce static singleton coupling (`NextGens.getInstance()`, `NextGens.*_CONFIG`) to enable clean unit testing without server mocks. | High | Medium |
| `TD-003` | Persistence | Migrate `UserRepository` from positional `ResultSet` indices to column names; fix MySQL `TEXT UNIQUE` DDL; replace hardcoded SQLite path with `plugin.getDataFolder()`. | Medium | High |
| `TD-004` | Memory | Add `ChunkUnloadEvent` eviction for `activeGenerators`/`LOADED_CHUNKS` and LRU/unload policy for `UserManager.userMap`. *(`delayMap` `ConcurrentHashMap` + quit/TTL eviction completed in `1.3.7`.)* | Medium | Medium |
| `TD-005` | Performance | Pre-compute cumulative drop weight array in `Generator` instead of allocating/shuffling `ArrayList` per drop; index `UserManager` by lowercase name; optimize `generator-place-distance` with spatial grid. | Medium | High |
| `TD-006` | Config / Docs | Sync `config.yml` help text. *(`commands.repair_gens.enabled: true`, `messages.multiplier-decrease`, `docs/holograms.md` `2.10.0`, and bundled generator YAML lore/price fixes completed in `1.3.7`.)* | Low | High |
| `TD-007` | Code Hygiene | Remove unused imports/fields (`SellManager.eventManager`, `FixInventory`/`UpgradeInventory` unused managers, `Settings` `LinkerServices`, `CorruptedHologram.active`, etc.); unify `imp` vs `impl` package naming. | Low | Low |
| `TD-008` | Validation | Centralize config validation, numeric finiteness/range checks, `Locale.ROOT` casing, and `allowed_mentions` / URL validation in `DiscordWebHook`. | Medium | Medium |
| `TD-009` | Packaging | Narrow Maven `<filtering>true</filtering>` to `plugin.yml` only so YAML `${...}` strings aren't filtered accidentally. | Low | Low |
