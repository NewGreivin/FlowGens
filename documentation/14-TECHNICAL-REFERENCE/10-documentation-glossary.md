---
id: REF-010
title: Documentation Glossary
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references: []
related_documents:
  - ../00-PROJECT-FOUNDATION/07-glossary.md
---

# Documentation & Status Glossary

| Term / Marker | Meaning |
|---|---|
| `VERIFIED` | Directly confirmed by inspected source code, descriptor, or YAML resource. |
| `PARTIALLY VERIFIED` | Supported by source code, with part of behavior external/runtime-dependent or affected by known defects. |
| `INFERRED` | Reasonable interpretation of architecture or intent that cannot be strictly proven from source alone. |
| `UNVERIFIED` | Insufficient evidence (e.g., runtime-only behavior, external private tests, shaded MDLib internals). |
| `NOT IMPLEMENTED` | Template module or referenced capability does not exist in the inspected codebase. |
| `EXTERNAL` | Behavior provided by an external plugin, library, or vendor documentation page. |
| `PDC` | Bukkit `PersistentDataContainer` (type-safe NBT tag storage on `ItemMeta`). |
| `Folia` | Regionized multithreaded Paper fork requiring entity/region-owned scheduling. |
| `MDLib` | Shaded dependency `com.muhammaddaffa:MDLib:2.4.9` relocated under `.nextgens.mdlib`. |

For domain-specific NextGens terminology, see [`../00-PROJECT-FOUNDATION/07-glossary.md`](../00-PROJECT-FOUNDATION/07-glossary.md).
