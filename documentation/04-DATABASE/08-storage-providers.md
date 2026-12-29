---
id: DB-008
title: Storage Providers
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/resources/config.yml
related_documents:
  - 01-database-overview.md
---

# Storage Providers (`DatabaseManager#connect()`)

| Setting | SQLite (`mysql.enabled: false`, default) | MySQL (`mysql.enabled: true`) |
|---|---|---|
| Driver Class | `org.sqlite.JDBC` | Auto-detected: `com.mysql.cj.jdbc.Driver` → `com.mysql.jdbc.Driver` → `org.mariadb.jdbc.Driver` (or JDBC `ServiceLoader`) |
| JDBC URL | `jdbc:sqlite:<pluginDataFolder>/generators.db` | `jdbc:mysql://<host>:<port>/<database>?useSSL=<useSSL>` |
| Pool Name | `NextGens Database Pool` | `NextGens Database Pool` |
| Max Pool Size | `10` | `50` (`minimumIdle: 5`) |
| Max Lifetime | `1,000,000 ms` (~16.7m) | `1,000,000 ms` |
| Connection Timeout | `30,000 ms` | `30,000 ms` |
| Idle Timeout | `600,000 ms` (10m) | `600,000 ms` |
| Leak Detection | `360,000 ms` (6m) | `360,000 ms` |
| Test Query | `SELECT 1` | `SELECT 1` |
| Encoding Props | `characterEncoding=utf8`, `useUnicode=true` | `characterEncoding=utf8`, `useUnicode=true` |
| Upsert Dialect | `ON CONFLICT(location/uuid) DO UPDATE` | `ON DUPLICATE KEY UPDATE` |

*(No MariaDB-specific URL, PostgreSQL, H2, MongoDB, or Redis support exists.)*
