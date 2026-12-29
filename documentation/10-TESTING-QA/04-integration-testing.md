---
id: QA-004
title: Integration Testing Plan
status: unverified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/hologram/HologramManager.java
  - src/main/java/com/muhammaddaffa/nextgens/hooks/ssb2/SSB2Listener.java
  - src/main/java/com/muhammaddaffa/nextgens/hooks/bento/BentoListener.java
related_documents:
  - 01-testing-strategy.md
---

# Integration Testing Plan (Proposed — Not Executed)

| Integration Boundary | Key Scenarios to Test Live |
|---|---|
| **SQLite / MySQL** | Fresh schema creation (check strict-mode MySQL `TEXT UNIQUE`!), `ALTER TABLE` on legacy schema, batch rollback + retry on dropped connection, shutdown flush with >100 pending rows. |
| **Vault Economy** | Insufficient balance, `transactionSuccess() == false`, exception during deposit (slot restore verification), refund deposit failure during stale upgrade. |
| **Holograms** | Each provider solo (`DecentHolograms`, `FancyHolograms` 2.9/2.10, `HolographicDisplays`), none installed, invalid `holograms.type` fallback, FancyHolograms background hex parsing. |
| **Skyblock** | Multi-island / multi-world players on SSB2 & BentoBox — verify island leave/disband behavior, `island-pickup: false` vs `true`, offline owner refunds. |
| **Container Protections** | Sellwand against LWC, Bolt, SSB2, BentoBox, and multi-page AdvancedChests (`advancedchests-member-sell: false/true`). |
| **ShopGUIPlus / WildTools / DeluxeSellwands** | Stack-size pricing accuracy and `null` worth handling in WildTools & DeluxeSellwands *(unboxing NPE fixed in `1.3.7`; live test still required)*. |
| **Slimefun** | Verify explosive pickaxe against placed generators (`"Slimfun"` typo fixed in `1.3.7`; live test still required). |
| **Discord Webhooks** | Plain & embed payloads, blank URL behavior, HTTP 429/500 retry, shutdown with queued events. |
