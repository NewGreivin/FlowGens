---
id: ARCH-005
title: Package Structure
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - ../14-TECHNICAL-REFERENCE/02-package-index.md
---

# Package Structure

All `114` Java files reside under root package `com.muhammaddaffa.nextgens` across `43` packages (`9,020` non-blank lines / `10,624` raw lines):

```mermaid
flowchart TB
    Root["com.muhammaddaffa.nextgens"]
    Root --> api["api (1) & events (11)"]
    Root --> autosell["autosell (2)"]
    Root --> cache["cache (2)"]
    Root --> commands["commands (8) & subcommands (16)"]
    Root --> database["database (2) & listeners (1)"]
    Root --> discord["discord (2)"]
    Root --> events["events (1) & managers (1)"]
    Root --> generators["generators (4) + action (1) + listeners (8)\n+ helpers (4) + managers (1) + runnables (3)"]
    Root --> gui["gui (6) & helpers (1)"]
    Root --> hologram["hologram (2) & imp (3)"]
    Root --> hooks["hooks: bento (1), papi (1), ssb2 (1)"]
    Root --> refund["refund (1) & listeners (1)"]
    Root --> requirements["requirements (1) & impl (2)"]
    Root --> sell["sell (2) + listeners (1) + multipliers (2) + providers (5)"]
    Root --> sellwand["sellwand: listeners (1), managers (1), models (1)"]
    Root --> users["users (2) & models (1)"]
    Root --> utils["utils (8)"]
    Root --> worth["worth (1)"]
```

For exact per-package line counts and class inventories, see [`../14-TECHNICAL-REFERENCE/02-package-index.md`](../14-TECHNICAL-REFERENCE/02-package-index.md).
