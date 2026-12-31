package com.muhammaddaffa.nextgens.users;

import com.muhammaddaffa.mdlib.utils.Logger;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.database.DatabaseManager;
import com.muhammaddaffa.nextgens.users.models.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class UserRepository {

    private static final int SAVE_BATCH_SIZE = 250;
    private static final String SELECT_USERS_SQL = "SELECT uuid, bonus, multiplier, earnings, items_sold, " +
            "normal_sell, sellwand_sell, toggle_cashback, toggle_inventory_sell, toggle_gens_sell, member_set FROM ";

    private final DatabaseManager dbManager;
    private final UserManager userManager;
    private final Object writeLock = new Object();

    public UserRepository(DatabaseManager dbManager, UserManager userManager) {
        this.dbManager = dbManager;
        this.userManager = userManager;
    }

    public void loadUsers() {
        String query = SELECT_USERS_SQL + DatabaseManager.USER_TABLE;
        List<User> users = new ArrayList<>();
        try (Connection connection = dbManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                users.add(extractUserFromResultSet(result));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to load users; startup aborted", ex);
        }
        users.forEach(userManager::addUser);
        userManager.finishLoading();
        Logger.info("Successfully loaded " + users.size() + " users data!");
    }

    public void saveUser(User user) {
        if (user == null) {
            return;
        }
        saveUsers(List.of(user));
    }

    public void saveUsers(List<User> users) {
        if (users == null || users.isEmpty()) {
            return;
        }
        String query = NextGens.getInstance().getDatabaseManager().isMysql() ?
                "INSERT INTO " + DatabaseManager.USER_TABLE + " " +
                        "(uuid, bonus, multiplier, earnings, items_sold, normal_sell, sellwand_sell, toggle_cashback, " +
                        "toggle_inventory_sell, toggle_gens_sell, member_set) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE " +
                        "bonus = VALUES(bonus), " +
                        "multiplier = VALUES(multiplier), " +
                        "earnings = VALUES(earnings), " +
                        "items_sold = VALUES(items_sold), " +
                        "normal_sell = VALUES(normal_sell), " +
                        "sellwand_sell = VALUES(sellwand_sell), " +
                        "toggle_cashback = VALUES(toggle_cashback), " +
                        "toggle_inventory_sell = VALUES(toggle_inventory_sell), " +
                        "toggle_gens_sell = VALUES(toggle_gens_sell), " +
                        "member_set = VALUES(member_set)" :
                "INSERT INTO " + DatabaseManager.USER_TABLE + " " +
                        "(uuid, bonus, multiplier, earnings, items_sold, normal_sell, sellwand_sell, toggle_cashback, " +
                        "toggle_inventory_sell, toggle_gens_sell, member_set) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                        "ON CONFLICT(uuid) DO UPDATE SET " +
                        "bonus = excluded.bonus, " +
                        "multiplier = excluded.multiplier, " +
                        "earnings = excluded.earnings, " +
                        "items_sold = excluded.items_sold, " +
                        "normal_sell = excluded.normal_sell, " +
                        "sellwand_sell = excluded.sellwand_sell, " +
                        "toggle_cashback = excluded.toggle_cashback, " +
                        "toggle_inventory_sell = excluded.toggle_inventory_sell, " +
                        "toggle_gens_sell = excluded.toggle_gens_sell, " +
                        "member_set = excluded.member_set";

        synchronized (this.writeLock) {
            try (Connection connection = dbManager.getConnection()) {
                connection.setAutoCommit(false);
                try (PreparedStatement statement = connection.prepareStatement(query)) {
                    int pending = 0;
                    for (User user : users) {
                        if (user == null) {
                            continue;
                        }
                        setStatementParameters(statement, user);
                        statement.addBatch();
                        pending++;
                        if (pending >= SAVE_BATCH_SIZE) {
                            statement.executeBatch();
                            pending = 0;
                        }
                    }
                    if (pending > 0) {
                        statement.executeBatch();
                    }
                    connection.commit();
                    Logger.info("Successfully saved " + users.size() + " users data!");
                } catch (SQLException ex) {
                    try {
                        connection.rollback();
                    } catch (SQLException rollbackEx) {
                        ex.addSuppressed(rollbackEx);
                    }
                    throw ex;
                }
            } catch (SQLException ex) {
                Logger.severe("Failed to save " + users.size() + " users data!");
                ex.printStackTrace();
            }
        }
    }

    public void resetAllBonus() throws SQLException {
        String query = "UPDATE " + DatabaseManager.USER_TABLE + " SET bonus = 0 WHERE bonus != 0";
        synchronized (this.writeLock) {
            try (Connection connection = dbManager.getConnection();
                 PreparedStatement statement = connection.prepareStatement(query)) {
                statement.executeUpdate();
            }
        }
    }

    static User extractUserFromResultSet(ResultSet result) throws SQLException {
        UUID uuid = UUID.fromString(result.getString("uuid"));
        int bonus = result.getInt("bonus");
        double multiplier = result.getDouble("multiplier");
        double earnings = result.getDouble("earnings");
        int itemsSold = result.getInt("items_sold");
        int normalSell = result.getInt("normal_sell");
        int sellwandSell = result.getInt("sellwand_sell");
        boolean toggleCashback = result.getBoolean("toggle_cashback");
        boolean toggleInventorySell = result.getBoolean("toggle_inventory_sell");
        boolean toggleGensSell = result.getBoolean("toggle_gens_sell");

        String memberSet = result.getString("member_set");
        Set<UUID> memberSetUUID = (memberSet == null || memberSet.isEmpty())
                ? Set.of()
                : Arrays.stream(memberSet.split(";"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(UUID::fromString)
                .collect(Collectors.toSet());

        return new User(uuid, bonus, multiplier, earnings, itemsSold, normalSell,
                sellwandSell, toggleCashback, toggleInventorySell, toggleGensSell, memberSetUUID);
    }

    private void setStatementParameters(PreparedStatement statement, User user) throws SQLException {
        statement.setString(1, user.getUniqueId().toString());
        statement.setInt(2, user.getBonus());
        statement.setDouble(3, user.getMultiplier());
        statement.setDouble(4, user.getEarnings());
        statement.setInt(5, user.getItemsSold());
        statement.setInt(6, user.getNormalSell());
        statement.setInt(7, user.getSellwandSell());
        statement.setBoolean(8, user.isToggleCashback());
        statement.setBoolean(9, user.isToggleInventoryAutoSell());
        statement.setBoolean(10, user.isToggleGensAutoSell());
        Set<UUID> memberSet = user.getMemberSet();
        statement.setString(11, memberSet.isEmpty() ? "" : memberSet.stream()
                .map(UUID::toString)
                .collect(Collectors.joining(";")));
    }

}
