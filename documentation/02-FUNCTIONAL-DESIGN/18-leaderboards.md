---
id: FD-LB-018
title: Leaderboards
status: not_implemented
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references: []
related_documents:
  - 21-feature-limitations.md
  - ../06-API-INTEGRATIONS/07-placeholderapi-integration.md
---

# Leaderboards

> [!IMPORTANT]
> Status: **`NOT IMPLEMENTED`**.

NextGens does **not** implement leaderboards, top-player rankings, SQL `ORDER BY` ranking queries, leaderboard GUIs, leaderboard holograms, or `%nextgens_top_*%` placeholders.

Per-player statistics (`earnings`, `items_sold`, `normal_sell`, `sellwand_sell`, `total_sell`, and per-generator counts) **are** tracked and exposed via PlaceholderAPI (`GensExpansion`) and `GeneratorAPI#getUser()`, so external leaderboard plugins (e.g., ajLeaderboards) can read them for online players (`EXTERNAL`).
