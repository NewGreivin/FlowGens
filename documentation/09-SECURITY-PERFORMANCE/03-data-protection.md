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
- **SSRF & Redirect Hardening (`Fixed in 1.3.7`)**: `DiscordWebHook#validateWebhookUri` enforces `https://`, an allowlist of official Discord webhook domains (`discord.com`, `discordapp.com`, `ptb.*`, `canary.*`), and `/api/webhooks/<id>` paths, disables HTTP redirects (`setInstanceFollowRedirects(false)`), and skips delivery silently when `webhook-event.url` is blank.
- **JSON Escaping (`Fixed in 1.3.7`)**: `DiscordWebHook.JSONObject#quote()` escapes `\`, `"`, `\b`, `\f`, `\n`, `\r`, `\t`, and all `U+0000`–`U+001F` control characters (`\u00XX`).
- **Mention Suppression (`Fixed in 1.3.7`)**: Payloads include `"allowed_mentions":{"parse":[]}` so event display names cannot trigger `@everyone`, `@here`, or role pings.
- **Credential Exposure (`LOW`)**: MySQL password stored in plaintext inside `config.yml` (standard for Minecraft plugins; `useSSL` defaults to `false`!).

## Command Input Validation
- **`TrustCommand.java` (`Fixed in 1.3.7`)**: Resolves online and known NextGens players in `O(1)` via `UserManager`, rejects invalid Minecraft/Geyser usernames upfront, and offloads uncached `Bukkit.getOfflinePlayer(String)` calls asynchronously with per-player in-flight spam protection.
- **`GiveCommand.java:34-37`**: No upper cap on `amount` (admin typo like `999999999` can OOM/hang).
- **Double/Int Admin Commands**: `addmax`, `removemax`, `addmultiplier`, `removemultiplier`, `setmultiplier`, `sellwand` accept negative/extreme/`NaN`/`Infinity` values.
