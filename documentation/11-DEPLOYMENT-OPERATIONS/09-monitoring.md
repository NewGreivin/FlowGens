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

- **bStats Metrics**: **Removed in `1.3.7`** (previously plugin ID `19417`, `bstats-bukkit:3.1.0` deleted from `pom.xml` and `NextGens.java`).
- **Spigot Update Checker**: **Removed in `1.3.7`** (previously resource `111857` / `nextgens.notifyupdate` deleted from `NextGens.java`).
- **Database Pool Monitoring**: HikariCP `leakDetectionThreshold` set to `360,000 ms` (6 min).
- **Discord Event Alerts**: `webhook.yml` posts global event start/end alerts (not errors/metrics).
- **Prometheus / JMX / `/status` command**: **`NOT IMPLEMENTED`**.
