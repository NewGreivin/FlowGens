---
id: ARCH-012
title: Error Handling Strategy
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/sell/SellManager.java
  - src/main/java/com/muhammaddaffa/nextgens/generators/listeners/helpers/GeneratorActionHelper.java
  - src/main/java/com/muhammaddaffa/nextgens/hologram/HologramManager.java
  - src/main/java/com/muhammaddaffa/nextgens/discord/DiscordExecute.java
related_documents:
  - ../14-TECHNICAL-REFERENCE/05-error-code-reference.md
---

# Error Handling Strategy

NextGens uses **no centralized exception handler or typed error codes**. Error handling follows five distinct ad-hoc patterns:

1. **Fail-Fast Startup Abort**: `NextGens#onEnable()` and `#finishStartup()` catch `RuntimeException` / `LinkageError` during data load and activation, log a severe message, and disable the plugin (`Bukkit.getPluginManager().disablePlugin(this)`). `DatabaseManager#connect()` throws `RuntimeException` on SQLite file creation failure.
2. **Rollback & Compensating Transactions**:
   - `GeneratorActionHelper#withdraw()`: Refunds Vault withdrawal if state becomes stale mid-transaction; logs severe error if refund itself fails.
   - `SellManager#sellInventories()`: Restores cleared inventory slots in `finally` if Vault deposit fails or throws `RuntimeException`.
   - `DatabaseManager#writeGeneratorBatch()`: Calls `connection.rollback()` and retains failed writes in `pendingGenerators` via `putIfAbsent` so newer writes win.
3. **Graceful Degradation (Skip & Warn)**:
   - `HologramManager`: Catches `LinkageError | RuntimeException`, skips broken provider, falls back to next provider, or disables holograms.
   - `RefundManager`: Retains unknown generator IDs in `data.yml` and warns once per missing ID.
   - `DiscordExecute`: Retries up to `3` times on `IOException | RuntimeException` before discarding with a warning.
   - `FancyHologramProvider`: Invalid billboard/alignment/background logs warning and falls back to defaults.
4. **Silent Ignore (Risky)**:
   - `DatabaseManager#createUserTable()`: `ALTER TABLE ...` swallows all `SQLException`s (`ex -> {}`) to tolerate already-existing columns.
   - `SellCommand`: Unregistering existing `/sell` catches and ignores all `Exception`s.
   - `PermissionSellMultiplierProvider`, `UserManager#getMaxSlot()`, `Utils#getCashback()`: Ignore `NumberFormatException` on malformed permission suffixes.
5. **Unhandled Exception Risks**:
   - `GeneratorManager#loadGenerators()`: Re-throws `RuntimeException(e)` on drop parse failure, aborting loading of all subsequent generators.
   - `GensExpansion`: Null `player` causes uncaught `NullPointerException`.
   - `EventManager#getRandomEvent()` / `getNextEvent()`: Can throw `StackOverflowError` or `IllegalArgumentException` on misconfigured events.
