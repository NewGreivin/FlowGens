---
id: SEC-003
title: Data Protection & Validation Security
status: verified
analysis_status: complete
version: 1.3.7-unreleased
created: 2026-12-28
updated: 2026-12-28
source_references:
  - src/main/java/com/muhammaddaffa/nextgens/database/DatabaseManager.java
  - src/main/java/com/muhammaddaffa/nextgens/discord/DiscordWebHook.java
  - src/main/java/com/muhammaddaffa/nextgens/discord/DiscordExecute.java
  - src/main/java/com/muhammaddaffa/nextgens/users/UserRepository.java
related_documents:
  - 10-known-security-risks.md
---

# Data Protection & Input Security

## SQL Injection Assessment
- **VERIFIED SAFE**: All parameterized queries in `DatabaseManager`, `UserRepository`, and `GeneratorManager` use `PreparedStatement` placeholders (`?`). Dynamic string concatenation is limited to static constants (`GENERATOR_TABLE`, `USER_TABLE`) and `?`-filled `IN (...)` clauses.

## Outbound HTTP / Webhook Security (`DiscordWebHook.java`, `DiscordExecute.java`)
- **Potential SSRF (`MEDIUM`)**: `webhook-event.url` accepts any `https://` URL without host allowlist (`discord.com`/`discordapp.com`) or private/loopback IP blocking; default redirect following is enabled. Non-HTTPS URLs throw `ClassCastException`.
- **JSON Escaping Gap (`MEDIUM`)**: `DiscordWebHook.JSONObject#quote()` escapes only `\`, `"`, `\n`, `\r` — omits `\t`, `\b`, `\f`, and `U+0000`–`U+001F` control characters.
- **Mention Injection (`LOW`)**: Payload omits `allowed_mentions`, so `@everyone`/`@here` inside an event `display-name` could ping Discord members.
- **Credential Exposure (`LOW`)**: MySQL password stored in plaintext inside `config.yml` (standard for Minecraft plugins; `useSSL` defaults to `false`!).

## Command Input Validation
- **`TrustCommand.java:70`**: Calls `Bukkit.getOfflinePlayer(playerName)` synchronously (blocking Mojang HTTP lookup on online-mode servers — potential main-thread freeze/DoS if spammed with random names!).
- **`GiveCommand.java:34-37`**: No upper cap on `amount` (admin typo like `999999999` can OOM/hang).
- **Double/Int Admin Commands**: `addmax`, `removemax`, `addmultiplier`, `removemultiplier`, `setmultiplier`, `sellwand` accept negative/extreme/`NaN`/`Infinity` values.
