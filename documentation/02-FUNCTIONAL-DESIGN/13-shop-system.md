---
id: FD-SHOP-013
title: Shop System
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/commands/ShopCommand.java
  - src/main/java/com/muhammaddaffa/nextgens/gui/ShopInventory.java
  - src/main/resources/shop.yml
related_documents:
  - 12-economy-system.md
  - ../07-USER-INTERFACE/03-menu-catalog.md
---

# Shop System (`MOD-SHOP-001`)

`/genshop [player]` (aliases: `/gensshop`; permission `nextgens.shop`, target others `nextgens.shop.others`) opens `ShopInventory` (`FastInv`), a paginated **buy-only** generator shop configured via `shop.yml`.

## Behavior

- **Pagination**: Groups `items.*` by integer `page` (default `1`) in a custom `paginationMap` (does **not** use `gui.helpers.Pagination`). Default `shop.yml` ships **2 pages** containing all **24** core generators (`wheat_generator` `$50` through `anchor_generator` `$200,000,000`). The 4 add-on pack generators (`snow`, `earth`, `omega`, `space`) are **not** in default `shop.yml`.
- **Item Types**:
  - `GENERATOR`: Looks up `generator` ID and `cost`. Checks Vault balance (`< cost` → `messages.not-enough-money` + bass sound + optional close via `close-on-no-money`), withdraws cost via `VaultEconomy.withdraw()` (checks `transactionSuccess()` and catches `RuntimeException` → `messages.transaction-failed`), delivers 1 generator via `RefundManager#giveGeneratorItems()`, sends `messages.gen-purchase`, optionally closes via `close-on-purchase`.
  - `NEXT_PAGE` / `PREVIOUS_PAGE`: Switches page if key exists in `paginationMap`.
  - `CLOSE`: Closes inventory.
  - Any other type (including `DUMMY`): Executes `commands` list as console sender (`{player}` replaced) on every click!
- **Absences / Bugs**:
  - Does **not** support selling items back, bulk buy (`x16`/`x64`), dynamic prices, purchase limits, or item requirements.
  - Does **not** validate `cost >= 0` and finite.
  - Does **not** trigger `Utils#performCashback()` (unlike upgrade and repair).
  - Default `shop.yml` lists duplicate slot `47` in `filler` and `filler_page_2`, and `next_page_page_2` shows `"Coming Soon!"` lore even though no page 3 exists.
