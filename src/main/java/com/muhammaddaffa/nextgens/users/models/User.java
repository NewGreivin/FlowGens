package com.muhammaddaffa.nextgens.users.models;

import com.muhammaddaffa.nextgens.NextGens;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class User {

    private final UUID uuid;
    private volatile String cachedName;
    private volatile boolean nameResolved;
    private int bonus;
    // multiplier system
    private double multiplier;
    // statistics
    private double earnings;
    private int itemsSold;
    private int normalSell, sellwandSell;
    // settings
    private boolean toggleCashback = true;
    private boolean toggleInventoryAutoSell = false;
    private boolean toggleGensAutoSell = false;

    private volatile int interval;

    // member
    private final Set<UUID> memberSet = ConcurrentHashMap.newKeySet();
    private final Map<User, Long> invitationMap = new ConcurrentHashMap<>();

    public User(UUID uuid) {
        this.uuid = uuid;
    }

    public User(UUID uuid, int bonus, double multiplier, double earnings, int itemsSold, int normalSell, int sellwandSell,
                boolean toggleCashback, boolean toggleInventoryAutoSell, boolean toggleGensAutoSell, Set<UUID> memberSet) {
        this.uuid = uuid;
        this.bonus = bonus;
        this.multiplier = multiplier;
        this.earnings = earnings;
        this.itemsSold = itemsSold;
        this.normalSell = normalSell;
        this.sellwandSell = sellwandSell;
        this.toggleCashback = toggleCashback;
        this.toggleInventoryAutoSell = toggleInventoryAutoSell;
        this.toggleGensAutoSell = toggleGensAutoSell;
        this.memberSet.addAll(memberSet);
    }

    public UUID getUniqueId() {
        return uuid;
    }

    public void setCachedName(String name) {
        if (name != null && !name.isBlank()) {
            this.cachedName = name;
            this.nameResolved = true;
        }
    }

    public String getCachedName() {
        return this.cachedName;
    }

    public String getName() {
        if (Bukkit.getServer() != null) {
            Player online = Bukkit.getPlayer(this.uuid);
            if (online != null) {
                String onlineName = online.getName();
                this.cachedName = onlineName;
                this.nameResolved = true;
                return onlineName;
            }
        }
        String cached = this.cachedName;
        if (cached != null || this.nameResolved || Bukkit.getServer() == null) {
            return cached;
        }
        String offlineName = Bukkit.getOfflinePlayer(this.uuid).getName();
        this.cachedName = offlineName;
        this.nameResolved = true;
        return offlineName;
    }

    public static String resolvePlayerName(UUID id) {
        if (id == null) {
            return null;
        }
        NextGens plugin = NextGens.getInstance();
        if (plugin != null && plugin.getUserManager() != null) {
            return plugin.getUserManager().getKnownName(id);
        }
        if (Bukkit.getServer() == null) {
            return null;
        }
        Player online = Bukkit.getPlayer(id);
        if (online != null) {
            return online.getName();
        }
        return Bukkit.getOfflinePlayer(id).getName();
    }

    public synchronized int getBonus() {
        return bonus;
    }

    public synchronized void setBonus(int bonus) {
        this.bonus = bonus;
        if (this.bonus < 0) {
            this.bonus = 0;
        }
    }

    public synchronized void addBonus(int amount) {
        this.bonus += amount;
    }

    public synchronized void removeBonus(int amount) {
        this.bonus -= amount;
        if (this.bonus < 0) {
            this.bonus = 0;
        }
    }

    public double getMultiplier() {
        return multiplier;
    }

    public double getVisualMultiplier() {
        double visual = multiplier - 1;
        if (visual < 0) visual = 0;
        return visual;
    }

    public void setMultiplier(double multiplier) {
        this.multiplier = multiplier;
    }

    public void addMultiplier(double amount) {
        this.multiplier += amount;
    }

    public void removeMultiplier(double amount) {
        this.multiplier -= amount;
    }

    public synchronized double getEarnings() {
        return earnings;
    }

    public synchronized void setEarnings(double earnings) {
        this.earnings = earnings;
    }

    public synchronized void addEarnings(double amount) {
        this.earnings += amount;
    }

    public synchronized void removeEarnings(double amount) {
        this.earnings -= amount;
    }

    public synchronized int getItemsSold() {
        return itemsSold;
    }

    public synchronized void setItemsSold(int itemsSold) {
        this.itemsSold = itemsSold;
    }

    public synchronized void addItemsSold(int amount) {
        this.itemsSold += amount;
    }

    public synchronized void removeItemsSold(int amount) {
        this.itemsSold -= amount;
    }

    public synchronized int getNormalSell() {
        return normalSell;
    }

    public synchronized void setNormalSell(int normalSell) {
        this.normalSell = normalSell;
    }

    public synchronized void addNormalSell(int amount) {
        this.normalSell += amount;
    }

    public synchronized void removeNormalSell(int amount) {
        this.normalSell -= amount;
    }

    public synchronized int getSellwandSell() {
        return sellwandSell;
    }

    public synchronized void setSellwandSell(int sellwandSell) {
        this.sellwandSell = sellwandSell;
    }

    public synchronized void addSellwandSell(int amount) {
        this.sellwandSell += amount;
    }

    public synchronized void removeSellwandSell(int amount) {
        this.sellwandSell -= amount;
    }

    public synchronized int getTotalSell() {
        return this.normalSell + this.sellwandSell;
    }

    public boolean isToggleCashback() {
        return toggleCashback;
    }

    public void setToggleCashback(boolean toggleCashback) {
        this.toggleCashback = toggleCashback;
    }

    public boolean isToggleInventoryAutoSell() {
        return toggleInventoryAutoSell;
    }

    public void setToggleInventoryAutoSell(boolean toggleInventoryAutoSell) {
        this.toggleInventoryAutoSell = toggleInventoryAutoSell;
    }

    public boolean isToggleGensAutoSell() {
        return toggleGensAutoSell;
    }

    public void setToggleGensAutoSell(boolean toggleGensAutoSell) {
        this.toggleGensAutoSell = toggleGensAutoSell;
    }

    public int getInterval() {
        return interval;
    }

    public void updateInterval(int amount) {
        this.interval += amount;
    }

    public void setInterval(int amount) {
        this.interval = amount;
    }

    public Set<UUID> getMemberSet() {
        return memberSet;
    }

    public List<String> getMemberNames() {
        List<String> names = new ArrayList<>(this.memberSet.size());
        for (UUID id : this.memberSet) {
            String name = resolvePlayerName(id);
            if (name != null && !name.isBlank()) {
                names.add(name);
            }
        }
        return names;
    }

    public boolean isMember(UUID uuid) {
        if (uuid == null) return false;
        return this.memberSet.contains(uuid);
    }

    public boolean isMember(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            return false;
        }
        for (String member : getMemberNames()) {
            if (member != null && member.equalsIgnoreCase(playerName)) {
                return true;
            }
        }
        return false;
    }

    public void addMember(UUID uuid) {
        if (uuid != null) {
            this.memberSet.add(uuid);
        }
    }

    public void removeMember(UUID uuid) {
        if (uuid != null) {
            this.memberSet.remove(uuid);
        }
    }

    public UUID removeMemberAndGetId(String playerName) {
        if (playerName == null || playerName.isBlank()) {
            return null;
        }
        UUID removed = null;
        for (UUID id : List.copyOf(this.memberSet)) {
            String name = resolvePlayerName(id);
            if (name != null && name.equalsIgnoreCase(playerName)) {
                if (this.memberSet.remove(id) && removed == null) {
                    removed = id;
                }
            }
        }
        return removed;
    }

    public void removeMember(String playerName) {
        removeMemberAndGetId(playerName);
    }

    public void clearMember() {
        this.memberSet.clear();
    }

    public Map<User, Long> getInvitationMap() {
        return invitationMap;
    }

    public List<User> getValidInvitation() {
        List<User> validInvitation = new ArrayList<>();
        // Filter the invitation
        this.invitationMap.forEach((user, elapsed) -> {
            // Get the elapsed time in seconds
            long elapsedInSeconds = TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis() - elapsed);
            if (elapsedInSeconds > 60) {
                this.invitationMap.remove(user);
                return;
            }
            validInvitation.add(user);
        });
        return validInvitation;
    }

    public List<String> getInvitationNames() {
        return this.getValidInvitation().stream()
                .map(User::getName)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    public boolean hasInvitation(User user) {
        return this.getValidInvitation().stream()
                .anyMatch(u -> u.getUniqueId().equals(user.getUniqueId()));
    }

    public void addInvitation(User user) {
        this.invitationMap.put(user, System.currentTimeMillis());
    }

    public void removeInvitation(User user) {
        this.invitationMap.remove(user);
    }



}
