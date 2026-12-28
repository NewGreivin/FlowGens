---
id: DB-004
title: Player Data Storage
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/users/UserRepository.java
  - src/main/java/com/muhammaddaffa/nextgens/users/UserManager.java
  - src/main/java/com/muhammaddaffa/nextgens/users/models/User.java
related_documents:
  - 02-data-model.md
---

# Player Data (`nextgens_user`)

- **Loading**: `UserRepository#loadUsers()` runs `SELECT * FROM nextgens_user` once asynchronously during `onEnable()`, reads columns by **positional index `1..11`**, populates `UserManager.userMap`, and calls `finishLoading()`. Throws `IllegalStateException` on `SQLException` (aborts plugin startup).
- **Saving**: `UserRepository#saveUser(User)` delegates to `saveUsers(List.of(user))` using batch upsert (`ON DUPLICATE KEY UPDATE` / `ON CONFLICT(uuid) DO UPDATE`). No explicit transaction wrapper (`autoCommit` remains default `true`).
- **Call Sites of `saveUser(user)`**:
  1. `AddMaxCommand`
  2. `RemoveMaxCommand`
  3. `ResetMaxCommand`
  4. `AddMultiplierCommand`
  5. `RemoveMultiplierCommand`
  6. `SetMultiplierCommand`
  7. `TrustCommand` (`add` & `remove`)
  8. `SellManager#sellInventories()`
- **Missing Save Call Sites (Data Loss Risks)**:
  - `PlayerSettingsInventory` (toggling cashback / inventory autosell / gens autosell)
  - `SellManager#sell(Player, ItemStack)` (generator auto-sell earnings & items sold)
  - `NextGens#onDisable()` (does NOT call `saveUsers`!)
- **Member Set Serialization**: Stored as semicolon-joined UUID string (`""` if empty); deserialized via `split(";")`, trimming blanks and calling `UUID.fromString`.
- **Positional Index Hazard**: `extractUserFromResultSet` reads `result.getString(1)..getString(11)` instead of column names — reordering columns in an existing DB would silently corrupt reads!
