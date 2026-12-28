---
id: OPS-009
title: Monitoring & Telemetry
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/NextGens.java
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
related_documents:
  - 02-server-requirements.md
---

# Monitoring & Telemetry

- **bStats Metrics** (`NextGens.java:62,348-371`): Plugin ID `19417`.
  - Custom `SimplePie` charts: `corruption`, `auto_save` *(dead key!)*, `place_permission`, `online_only`, `anti_explosion`, `disable_drop_place`, `shift_pickup` *(dead key!)*, `island_pickup`, `upgrade_gui`, `close_on_purchase`, `close_on_no_money`, `hook_shopguiplus`, `drop_on_break`, `broken_pickup`.
  - Custom `SingleLineChart`: `total_generators` (reports loaded `activeGenerators.size()`).
- **Spigot Update Checker** (`NextGens.java:376-383`): Polls resource `111857` every 24h asynchronously; notifies OPs and `nextgens.notifyupdate` on join. Stopped cleanly on shutdown (`CHANGELOG.md` 1.3.7).
- **Database Pool Monitoring**: HikariCP `leakDetectionThreshold` set to `360,000 ms` (6 min).
- **Discord Event Alerts**: `webhook.yml` posts global event start/end alerts (not errors/metrics).
- **Prometheus / JMX / `/status` command**: **`NOT IMPLEMENTED`**.
