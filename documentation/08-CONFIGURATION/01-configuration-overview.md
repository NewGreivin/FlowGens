---
id: CFG-002
title: Configuration Overview (Index)
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
related_documents:
  - 02-configuration-file-catalog.md
---

# Configuration Overview

*(See [`02-configuration-file-catalog.md`](02-configuration-file-catalog.md) for the complete 16-file catalog, [`03-config-yml.md`](03-config-yml.md) for every `config.yml` key, and [`09-reload-behavior.md`](09-reload-behavior.md) for live reload semantics.)*

NextGens separates runtime configuration into:
- **Core settings & messages**: `config.yml`
- **Generator definitions**: `generators.yml` + `generators/*.yml` (example template: `generators_example.yml`)
- **Economy & events**: `worth.yml`, `shop.yml`, `events.yml`
- **Menus**: `gui/corrupt_gui.yml`, `gui/settings_gui.yml`, `gui/upgrade_gens_gui.yml`, `gui/upgrade_gui.yml`, `gui/view_gui.yml`
- **Integrations**: `webhook.yml`
- **Mutable runtime state**: `data.yml` (pending refunds + active event state)
- **Plugin descriptor**: `plugin.yml` (bundled, filtered with Maven `${project.version}`)
