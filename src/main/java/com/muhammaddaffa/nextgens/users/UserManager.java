package com.muhammaddaffa.nextgens.users;

import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.users.models.User;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class UserManager {

    private final Map<UUID, User> userMap = new ConcurrentHashMap<>();
    private final Map<String, UUID> uuidByLowerName = new ConcurrentHashMap<>();
    private final Map<UUID, String> nameByUuid = new ConcurrentHashMap<>();
    private volatile boolean loading;

    public void beginLoading() {
        this.loading = true;
    }

    public void finishLoading() {
        this.loading = false;
    }

    public void cachePlayerName(@NotNull UUID uuid, @Nullable String name) {
        if (name == null || name.isBlank()) {
            return;
        }
        String previous = this.nameByUuid.put(uuid, name);
        if (previous != null && !previous.equalsIgnoreCase(name)) {
            this.uuidByLowerName.remove(previous.toLowerCase(Locale.ROOT), uuid);
        }
        this.uuidByLowerName.put(name.toLowerCase(Locale.ROOT), uuid);
        User existing = this.userMap.get(uuid);
        if (existing != null) {
            existing.setCachedName(name);
        }
    }

    @Nullable
    public String getKnownName(@Nullable UUID uuid) {
        if (uuid == null) {
            return null;
        }
        if (Bukkit.getServer() != null) {
            Player online = Bukkit.getPlayer(uuid);
            if (online != null) {
                String onlineName = online.getName();
                this.cachePlayerName(uuid, onlineName);
                return onlineName;
            }
        }
        String cached = this.nameByUuid.get(uuid);
        if (cached != null) {
            return cached;
        }
        User user = this.userMap.get(uuid);
        if (user != null) {
            String resolved = user.getName();
            if (resolved != null && !resolved.isBlank()) {
                this.cachePlayerName(uuid, resolved);
            }
            return resolved;
        }
        if (Bukkit.getServer() != null) {
            String offlineName = Bukkit.getOfflinePlayer(uuid).getName();
            if (offlineName != null && !offlineName.isBlank()) {
                this.cachePlayerName(uuid, offlineName);
            }
            return offlineName;
        }
        return null;
    }

    @Nullable
    public UUID getKnownUniqueId(@Nullable String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        if (Bukkit.getServer() != null) {
            Player online = Bukkit.getPlayerExact(name);
            if (online != null) {
                this.cachePlayerName(online.getUniqueId(), online.getName());
                return online.getUniqueId();
            }
        }
        return this.uuidByLowerName.get(name.toLowerCase(Locale.ROOT));
    }

    @Nullable
    public User getUser(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        if (Bukkit.getServer() != null) {
            Player online = Bukkit.getPlayerExact(name);
            if (online != null) {
                return this.getUser(online);
            }
        }
        UUID cachedUuid = this.uuidByLowerName.get(name.toLowerCase(Locale.ROOT));
        if (cachedUuid != null) {
            User cachedUser = this.userMap.get(cachedUuid);
            if (cachedUser != null) {
                return cachedUser;
            }
        }
        for (User user : this.userMap.values()) {
            String userName = user.getName();
            if (userName != null && !userName.isBlank()) {
                this.cachePlayerName(user.getUniqueId(), userName);
                if (userName.equalsIgnoreCase(name)) {
                    return user;
                }
            }
        }
        return null;
    }

    @NotNull
    public User getUser(Player player) {
        User user = getUser(player.getUniqueId());
        this.cachePlayerName(player.getUniqueId(), player.getName());
        return user;
    }

    @NotNull
    public User getUser(UUID uuid) {
        if (this.loading) throw new IllegalStateException("User data is still loading");
        return userMap.computeIfAbsent(uuid, id -> {
            User created = new User(id);
            String known = this.nameByUuid.get(id);
            if (known != null) {
                created.setCachedName(known);
            }
            return created;
        });
    }

    public Collection<User> getUsers() {
        return userMap.values();
    }

    public List<String> getUsersName() {
        List<String> names = new ArrayList<>(this.userMap.size());
        for (User user : this.userMap.values()) {
            String name = user.getName();
            if (name != null && !name.isBlank()) {
                this.cachePlayerName(user.getUniqueId(), name);
                names.add(name);
            }
        }
        return names;
    }

    public List<String> getUsersMemberName(Player player) {
        User user = this.getUser(player);
        return user.getMemberNames();
    }

    public List<String> getWhoUserAddedToPlayer(Player player) {
        return this.userMap.values().stream()
                .filter(user -> user.isMember(player.getUniqueId()))
                .map(User::getName)
                .filter(name -> name != null && !name.isBlank())
                .collect(Collectors.toList());
    }

    public void addUser(User user) {
        userMap.put(user.getUniqueId(), user);
        String name = user.getName();
        if (name != null && !name.isBlank()) {
            this.cachePlayerName(user.getUniqueId(), name);
        }
    }

    public void removeUser(UUID uuid) {
        User removed = userMap.remove(uuid);
        String oldName = this.nameByUuid.remove(uuid);
        if (oldName != null) {
            this.uuidByLowerName.remove(oldName.toLowerCase(Locale.ROOT), uuid);
        } else if (removed != null && removed.getCachedName() != null) {
            this.uuidByLowerName.remove(removed.getCachedName().toLowerCase(Locale.ROOT), uuid);
        }
    }

    public int getMaxSlot(Player player) {
        int max = 0;
        FileConfiguration config = NextGens.DEFAULT_CONFIG.getConfig();
        if (config.getBoolean("default-max-generator.enabled")) {
            max += config.getInt("default-max-generator.amount");
        }
        String prefix = "nextgens.max.";
        for (PermissionAttachmentInfo pai : player.getEffectivePermissions()) {
            String permission = pai.getPermission();
            if (!pai.getValue() || !permission.startsWith(prefix)) {
                continue;
            }
            try {
                int current = Integer.parseInt(permission.substring(prefix.length()));
                if (current > max) {
                    max = current;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        int bonusMax = max + this.getUser(player).getBonus();
        int limit = config.getInt("player-generator-limit.limit");
        if (config.getBoolean("player-generator-limit.enabled") && bonusMax > limit) {
            return limit;
        }
        return bonusMax;
    }

}
