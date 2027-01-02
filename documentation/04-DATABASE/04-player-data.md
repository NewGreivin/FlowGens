---
id: DB-004
title: Player Data Storage
status: verified
analysis_status: complete
version: 1.4.0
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

- **Loading**: `UserRepository#loadUsers()` runs an explicit column `SELECT` from `nextgens_user` once asynchronously during `onEnable()`, reads columns **by name**, populates `UserManager.userMap`, and calls `finishLoading()`. Throws `IllegalStateException` on `SQLException` (aborts plugin startup).
- **Saving**: `UserRepository#saveUser(User)` delegates to `saveUsers(List<User>)`, serialized under `writeLock`, using transactional (`autoCommit = false` + commit/rollback) chunked batch upserts (`250` rows/batch; `ON DUPLICATE KEY UPDATE` / `ON CONFLICT(uuid) DO UPDATE`). `resetAllBonus()` runs one bulk `UPDATE nextgens_user SET bonus = 0 WHERE bonus != 0` under the same `writeLock`.
- **Call Sites of `saveUser(user)`**:
  1. `AddMaxCommand`
  2. `RemoveMaxCommand`
  3. `ResetMaxCommand`
  4. `AddMultiplierCommand`
  5. `RemoveMultiplierCommand`
  6. `SetMultiplierCommand`
  7. `TrustCommand` (`add` & `remove`)
  8. `SellManager#sellInventories()`
- **Persistence Coverage (`1.4.1`)**: `PlayerSettingsInventory` saves toggles asynchronously on click, `SellManager` flushes all dirty sell stats (`/sell`, sellwand, inventory autosell, and generator autosell) in coalesced 3s (`60`-tick) batches and on shutdown (`NextGens#onDisable()`), and `/gens resetmax all` uses `resetAllBonus()`.
- **Member Set Serialization**: Stored as semicolon-joined UUID string (`""` if empty); deserialized via `split(";")`, trimming blanks and calling `UUID.fromString`.
- ~~**Positional Index Hazard**~~ — **FIXED in `1.4.0`** (explicit column list + named `ResultSet` getters).
