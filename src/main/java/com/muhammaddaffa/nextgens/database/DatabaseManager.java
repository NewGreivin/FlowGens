package com.muhammaddaffa.nextgens.database;

import com.muhammaddaffa.mdlib.task.ExecutorManager;
import com.muhammaddaffa.mdlib.utils.LocationUtils;
import com.muhammaddaffa.mdlib.utils.Logger;
import com.muhammaddaffa.nextgens.NextGens;
import com.muhammaddaffa.nextgens.generators.ActiveGenerator;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.util.Consumer;

import java.io.File;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DatabaseManager {

    public static final String GENERATOR_TABLE = "nextgens_generator";
    public static final String USER_TABLE = "nextgens_user";
    public static final String PENDING_REMOVAL_TABLE = "nextgens_pending_removals";

    private HikariDataSource dataSource;
    private boolean mysql;
    private final Map<String, GeneratorWrite> pendingGenerators = new LinkedHashMap<>();
    private final Map<String, PendingRemovalWrite> pendingRemovalWrites = new LinkedHashMap<>();
    private final Object generatorWriteLock = new Object();
    private boolean generatorWriteScheduled;
    private boolean closing;

    public void connect() {
        // get all variables we want
        FileConfiguration config = NextGens.DEFAULT_CONFIG.getConfig();
        File dataFolder = NextGens.getInstance().getDataFolder();
        File sqliteFile = new File(dataFolder, "generators.db");
        // create the hikari config
        HikariConfig hikari = new HikariConfig();
        hikari.setConnectionTestQuery("SELECT 1");
        hikari.setPoolName("NextGens Database Pool");
        hikari.setMaxLifetime(1000000);
        hikari.setConnectionTimeout(30000);
        hikari.setIdleTimeout(600000);
        hikari.setLeakDetectionThreshold(360000);
        hikari.addDataSourceProperty("characterEncoding", "utf8");
        hikari.addDataSourceProperty("useUnicode", true);

        if (config.getBoolean("mysql.enabled")) {
            this.mysql = true;
            String host = config.getString("mysql.host");
            int port = config.getInt("mysql.port");
            String database = config.getString("mysql.database");
            String user = config.getString("mysql.user");
            String password = config.getString("mysql.password");
            boolean useSSL = config.getBoolean("mysql.useSSL");
            Logger.info("Trying to connect to the MySQL database...");

            String driverClassName = resolveMysqlDriverClassName();
            if (driverClassName != null) {
                hikari.setDriverClassName(driverClassName);
            }
            hikari.setJdbcUrl(String.format("jdbc:mysql://%s:%d/%s?useSSL=%b",
                    host, port, database, useSSL));
            hikari.setUsername(user);
            hikari.setPassword(password);
            hikari.setMinimumIdle(5);
            hikari.setMaximumPoolSize(50);

            this.dataSource = new HikariDataSource(hikari);
            Logger.info("Successfully established connection with MySQL database!");

        } else {
            this.mysql = false;
            hikari.setConnectionTestQuery("SELECT 1");
            hikari.setDriverClassName("org.sqlite.JDBC");
            hikari.setJdbcUrl("jdbc:sqlite:" + sqliteFile.getAbsolutePath());
            hikari.setMaximumPoolSize(10);

            Logger.info("Trying to connect to the SQLite database...");
            // create the file inside NextGens' plugin data folder if it does not exist
            try {
                if (!dataFolder.exists() && !dataFolder.mkdirs()) {
                    Logger.warning("Could not create plugin data directory: " + dataFolder.getAbsolutePath());
                }
                if (!sqliteFile.exists()) {
                    sqliteFile.createNewFile();
                }
                this.dataSource = new HikariDataSource(hikari);
                Logger.info("Successfully established connection with SQLite database!");
            } catch (IOException ex) {
                Logger.severe("Failed to create the database file, stopping the server!");
                Bukkit.getPluginManager().disablePlugin(NextGens.getInstance());
                throw new RuntimeException(ex);
            }
        }
    }

    static String resolveMysqlDriverClassName() {
        for (String candidate : List.of(
                "com.mysql.cj.jdbc.Driver",
                "com.mysql.jdbc.Driver",
                "org.mariadb.jdbc.Driver"
        )) {
            try {
                Class.forName(candidate, false, DatabaseManager.class.getClassLoader());
                return candidate;
            } catch (ClassNotFoundException ignored) {
            }
        }
        return null;
    }

    public void createGeneratorTable() {
        String createGeneratorTableSql = this.mysql
                ? "CREATE TABLE IF NOT EXISTS " + GENERATOR_TABLE + " (" +
                "owner VARCHAR(255), " +
                "location VARCHAR(255) UNIQUE, " +
                "generator_id VARCHAR(128), " +
                "timer DECIMAL(18,2), " +
                "is_corrupted INT" +
                ");"
                : "CREATE TABLE IF NOT EXISTS " + GENERATOR_TABLE + " (" +
                "owner VARCHAR(255), " +
                "location TEXT UNIQUE, " +
                "generator_id TEXT, " +
                "timer DECIMAL(18,2), " +
                "is_corrupted INT" +
                ");";
        this.executeUpdate(createGeneratorTableSql);
        // Index owner for fast O(log N + k) lookups during global pickups and island cleanups.
        if (this.mysql) {
            this.executeUpdate("CREATE INDEX idx_nextgens_generator_owner ON " + GENERATOR_TABLE + " (owner);", ex -> {});
        } else {
            this.executeUpdate("CREATE INDEX IF NOT EXISTS idx_nextgens_generator_owner ON " + GENERATOR_TABLE + " (owner);");
        }
        // Small table holding unloaded block coordinates queued for lazy AIR cleanup on chunk load.
        this.executeUpdate("CREATE TABLE IF NOT EXISTS " + PENDING_REMOVAL_TABLE + " (" +
                "location VARCHAR(255) NOT NULL PRIMARY KEY, " +
                "world VARCHAR(128) NOT NULL, " +
                "chunk_x INT NOT NULL, " +
                "chunk_z INT NOT NULL" +
                ");");
    }

    public void createUserTable() {
        this.executeUpdate("CREATE TABLE IF NOT EXISTS " + USER_TABLE + " (" +
                "uuid VARCHAR(255) UNIQUE, " +
                "bonus INT, " +
                "multiplier DOUBLE, " +
                "earnings DOUBLE, " +
                "items_sold INTEGER, " +
                "normal_sell INTEGER, " +
                "sellwand_sell INTEGER, " +
                "toggle_cashback BOOL, " +
                "toggle_inventory_sell BOOL, " +
                "toggle_gens_sell BOOL, " +
                "member_set TEXT" +
                ");");
        // add column if not exists
        // directly add the table and ignore the error
        this.executeUpdate("ALTER TABLE " + USER_TABLE + " ADD COLUMN multiplier DOUBLE NOT NULL DEFAULT 0;", ex -> {});
        this.executeUpdate("ALTER TABLE " + USER_TABLE + " ADD COLUMN earnings DOUBLE NOT NULL DEFAULT 0;", ex -> {});
        this.executeUpdate("ALTER TABLE " + USER_TABLE + " ADD COLUMN items_sold INTEGER NOT NULL DEFAULT 0;", ex -> {});
        this.executeUpdate("ALTER TABLE " + USER_TABLE + " ADD COLUMN normal_sell INTEGER NOT NULL DEFAULT 0;", ex -> {});
        this.executeUpdate("ALTER TABLE " + USER_TABLE + " ADD COLUMN sellwand_sell INTEGER NOT NULL DEFAULT 0;", ex -> {});
        this.executeUpdate("ALTER TABLE " + USER_TABLE + " ADD COLUMN toggle_cashback BOOL NOT NULL DEFAULT 1;", ex -> {});
        this.executeUpdate("ALTER TABLE " + USER_TABLE + " ADD COLUMN toggle_inventory_sell BOOL NOT NULL DEFAULT 0;", ex -> {});
        this.executeUpdate("ALTER TABLE " + USER_TABLE + " ADD COLUMN toggle_gens_sell BOOL NOT NULL DEFAULT 0;", ex -> {});
        this.executeUpdate("ALTER TABLE " + USER_TABLE + " ADD COLUMN member_set TEXT", ex -> {});
    }

    public void deleteGenerator(ActiveGenerator active) {
        this.queueGenerator(LocationUtils.serialize(active.getLocation()), new GeneratorWrite(null, null, 0, false));
    }

    public void saveGenerator(ActiveGenerator active) {
        if (active == null || active.getOwner() == null || active.getLocation().getWorld() == null) {
            return;
        }
        this.queueGenerator(LocationUtils.serialize(active.getLocation()), new GeneratorWrite(
                active.getOwner().toString(), active.getGenerator().id(), active.getTimer(), active.isCorrupted()));
    }

    public void saveGenerator(Collection<ActiveGenerator> activeGenerators) {
        activeGenerators.forEach(this::saveGenerator);
    }

    private void queueGenerator(String location, GeneratorWrite write) {
        synchronized (this.pendingGenerators) {
            if (this.closing) {
                throw new IllegalStateException("Generator database is closing");
            }
            // Keep only the latest state for each location, including removals and replacements.
            this.pendingGenerators.put(location, write);
            this.scheduleGeneratorWrites(1L);
        }
    }

    public void queuePendingRemoval(String location, ChunkCoord coord) {
        synchronized (this.pendingGenerators) {
            if (this.closing) {
                return;
            }
            this.pendingRemovalWrites.put(location, new PendingRemovalWrite(coord.world(), coord.x(), coord.z(), true));
            this.scheduleGeneratorWrites(1L);
        }
    }

    public void queuePendingRemovalDeletes(Collection<String> locations) {
        if (locations.isEmpty()) {
            return;
        }
        synchronized (this.pendingGenerators) {
            if (this.closing) {
                return;
            }
            for (String location : locations) {
                this.pendingRemovalWrites.put(location, new PendingRemovalWrite(null, 0, 0, false));
            }
            this.scheduleGeneratorWrites(1L);
        }
    }

    public Map<ChunkCoord, Set<String>> loadPendingRemovals() {
        Map<ChunkCoord, Set<String>> loaded = new HashMap<>();
        String query = "SELECT location, world, chunk_x, chunk_z FROM " + PENDING_REMOVAL_TABLE;
        try (Connection connection = this.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                String location = result.getString("location");
                String world = result.getString("world");
                if (location == null || world == null || world.isBlank()) {
                    continue;
                }
                ChunkCoord coord = new ChunkCoord(world, result.getInt("chunk_x"), result.getInt("chunk_z"));
                loaded.computeIfAbsent(coord, k -> new HashSet<>()).add(location);
            }
        } catch (SQLException ex) {
            Logger.warning("Failed to load pending block removals; continuing startup.");
            ex.printStackTrace();
        }
        return loaded;
    }

    public record StoredOwnedGenerator(String location, String generatorId, boolean corrupted) {}

    public List<StoredOwnedGenerator> loadOwnedGenerators(String ownerUuid) throws SQLException {
        // Flush pending writes first so newly placed or removed rows are reflected accurately.
        this.flushGeneratorWrites();
        List<StoredOwnedGenerator> rows = new ArrayList<>();
        String query = "SELECT location, generator_id, is_corrupted FROM " + GENERATOR_TABLE + " WHERE owner = ?";
        try (Connection connection = this.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, ownerUuid);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    String location = result.getString("location");
                    String generatorId = result.getString("generator_id");
                    if (location == null || generatorId == null) {
                        continue;
                    }
                    rows.add(new StoredOwnedGenerator(location, generatorId, result.getBoolean("is_corrupted")));
                }
            }
        }
        return rows;
    }

    public List<String> deleteOwnedGenerators(String ownerUuid, List<String> locations) throws SQLException {
        if (locations.isEmpty()) {
            return List.of();
        }
        // Serialize against async generator writes so a stale queued write cannot resurrect a deleted row.
        synchronized (this.generatorWriteLock) {
            this.flushGeneratorWritesLocked();
            String deleteQuery = "DELETE FROM " + GENERATOR_TABLE + " WHERE location = ? AND owner = ?";
            List<String> deleted = new ArrayList<>(locations.size());
            try (Connection connection = this.getConnection()) {
                connection.setAutoCommit(false);
                try (PreparedStatement statement = connection.prepareStatement(deleteQuery)) {
                    for (String location : locations) {
                        statement.setString(1, location);
                        statement.setString(2, ownerUuid);
                        statement.addBatch();
                    }
                    int[] counts = statement.executeBatch();
                    connection.commit();
                    for (int i = 0; i < counts.length; i++) {
                        if (counts[i] > 0 || counts[i] == Statement.SUCCESS_NO_INFO) {
                            deleted.add(locations.get(i));
                        }
                    }
                } catch (SQLException ex) {
                    try {
                        connection.rollback();
                    } catch (SQLException rollbackError) {
                        ex.addSuppressed(rollbackError);
                    }
                    throw ex;
                }
            }
            return deleted;
        }
    }

    public void repairOwnedGenerators(String ownerUuid) throws SQLException {
        if (ownerUuid == null || ownerUuid.isBlank()) {
            return;
        }
        synchronized (this.generatorWriteLock) {
            this.flushGeneratorWritesLocked();
            String updateSql = "UPDATE " + GENERATOR_TABLE + " SET is_corrupted = 0 WHERE owner = ? AND is_corrupted != 0";
            try (Connection connection = this.getConnection();
                 PreparedStatement statement = connection.prepareStatement(updateSql)) {
                statement.setString(1, ownerUuid);
                statement.executeUpdate();
            }
        }
    }

    public void repairAllCorruptedGenerators() throws SQLException {
        synchronized (this.generatorWriteLock) {
            this.flushGeneratorWritesLocked();
            String updateSql = "UPDATE " + GENERATOR_TABLE + " SET is_corrupted = 0 WHERE is_corrupted != 0";
            try (Connection connection = this.getConnection();
                 PreparedStatement statement = connection.prepareStatement(updateSql)) {
                statement.executeUpdate();
            }
        }
    }

    private void scheduleGeneratorWrites(long delay) {
        if (this.closing || this.generatorWriteScheduled
                || (this.pendingGenerators.isEmpty() && this.pendingRemovalWrites.isEmpty())) {
            return;
        }
        this.generatorWriteScheduled = true;
        try {
            ExecutorManager.getProvider().asyncLater(delay, this::flushGeneratorWrites);
        } catch (RuntimeException ex) {
            this.generatorWriteScheduled = false;
            throw ex;
        }
    }

    public void flushGeneratorWrites() {
        // Shutdown and the async writer must never execute batches out of order.
        synchronized (this.generatorWriteLock) {
            this.flushGeneratorWritesLocked();
        }
    }

    private void flushGeneratorWritesLocked() {
        try {
            while (true) {
                Map<String, GeneratorWrite> batch = new LinkedHashMap<>();
                Map<String, PendingRemovalWrite> removalBatch = new LinkedHashMap<>();
                synchronized (this.pendingGenerators) {
                    Iterator<Map.Entry<String, GeneratorWrite>> iterator = this.pendingGenerators.entrySet().iterator();
                    while (iterator.hasNext() && batch.size() < 100) {
                        Map.Entry<String, GeneratorWrite> entry = iterator.next();
                        batch.put(entry.getKey(), entry.getValue());
                        iterator.remove();
                    }
                    Iterator<Map.Entry<String, PendingRemovalWrite>> remIterator = this.pendingRemovalWrites.entrySet().iterator();
                    while (remIterator.hasNext() && removalBatch.size() < 100) {
                        Map.Entry<String, PendingRemovalWrite> entry = remIterator.next();
                        removalBatch.put(entry.getKey(), entry.getValue());
                        remIterator.remove();
                    }
                }
                if (batch.isEmpty() && removalBatch.isEmpty()) {
                    return;
                }
                if (!batch.isEmpty()) {
                    try {
                        this.writeGeneratorBatch(batch);
                    } catch (SQLException ex) {
                        synchronized (this.pendingGenerators) {
                            // A newer queued state takes precedence over a failed older write.
                            batch.forEach(this.pendingGenerators::putIfAbsent);
                            removalBatch.forEach(this.pendingRemovalWrites::putIfAbsent);
                        }
                        Logger.severe("Failed to save generator changes; retaining pending writes for retry.");
                        ex.printStackTrace();
                        return;
                    }
                }
                if (!removalBatch.isEmpty()) {
                    try {
                        this.writePendingRemovalBatch(removalBatch);
                    } catch (SQLException ex) {
                        synchronized (this.pendingGenerators) {
                            removalBatch.forEach(this.pendingRemovalWrites::putIfAbsent);
                        }
                        Logger.severe("Failed to save pending block removals; retaining for retry.");
                        ex.printStackTrace();
                        return;
                    }
                }
            }
        } finally {
            synchronized (this.pendingGenerators) {
                this.generatorWriteScheduled = false;
                this.scheduleGeneratorWrites(100L);
            }
        }
    }

    private void writePendingRemovalBatch(Map<String, PendingRemovalWrite> batch) throws SQLException {
        String saveQuery = this.mysql ?
                "INSERT INTO " + PENDING_REMOVAL_TABLE + " (location, world, chunk_x, chunk_z) " +
                        "VALUES (?,?,?,?) ON DUPLICATE KEY UPDATE world = VALUES(world), chunk_x = VALUES(chunk_x), chunk_z = VALUES(chunk_z)" :
                "INSERT INTO " + PENDING_REMOVAL_TABLE + " (location, world, chunk_x, chunk_z) " +
                        "VALUES (?,?,?,?) ON CONFLICT(location) DO UPDATE SET world = excluded.world, chunk_x = excluded.chunk_x, chunk_z = excluded.chunk_z";
        String deleteQuery = "DELETE FROM " + PENDING_REMOVAL_TABLE + " WHERE location = ?";

        try (Connection connection = this.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement save = connection.prepareStatement(saveQuery);
                 PreparedStatement delete = connection.prepareStatement(deleteQuery)) {
                for (Map.Entry<String, PendingRemovalWrite> entry : batch.entrySet()) {
                    PendingRemovalWrite write = entry.getValue();
                    if (!write.add()) {
                        delete.setString(1, entry.getKey());
                        delete.addBatch();
                    } else {
                        save.setString(1, entry.getKey());
                        save.setString(2, write.world());
                        save.setInt(3, write.chunkX());
                        save.setInt(4, write.chunkZ());
                        save.addBatch();
                    }
                }
                delete.executeBatch();
                save.executeBatch();
                connection.commit();
            } catch (SQLException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            }
        }
    }

    private void writeGeneratorBatch(Map<String, GeneratorWrite> batch) throws SQLException {
        String saveQuery = this.mysql ?
                "INSERT INTO " + GENERATOR_TABLE + " " +
                        "(owner, location, generator_id, timer, is_corrupted) " +
                        "VALUES (?,?,?,?,?) ON DUPLICATE KEY UPDATE owner = VALUES(owner), generator_id = VALUES(generator_id), timer = VALUES(timer), is_corrupted = VALUES(is_corrupted)" :
                "INSERT INTO " + GENERATOR_TABLE + " " +
                        "(owner, location, generator_id, timer, is_corrupted) " +
                        "VALUES (?,?,?,?,?) ON CONFLICT(location) DO UPDATE SET owner = excluded.owner, generator_id = excluded.generator_id, timer = excluded.timer, is_corrupted = excluded.is_corrupted";
        String deleteQuery = "DELETE FROM " + GENERATOR_TABLE + " WHERE location=?";

        try (Connection connection = this.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement save = connection.prepareStatement(saveQuery);
                 PreparedStatement delete = connection.prepareStatement(deleteQuery)) {
                for (Map.Entry<String, GeneratorWrite> entry : batch.entrySet()) {
                    GeneratorWrite write = entry.getValue();
                    if (write.owner() == null) {
                        delete.setString(1, entry.getKey());
                        delete.addBatch();
                    } else {
                        save.setString(1, write.owner());
                        save.setString(2, entry.getKey());
                        save.setString(3, write.generatorId());
                        save.setDouble(4, write.timer());
                        save.setBoolean(5, write.corrupted());
                        save.addBatch();
                    }
                }
                delete.executeBatch();
                save.executeBatch();
                connection.commit();
            } catch (SQLException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            }
        }
    }

    private record GeneratorWrite(String owner, String generatorId, double timer, boolean corrupted) {
    }

    private record PendingRemovalWrite(String world, int chunkX, int chunkZ, boolean add) {
    }

    public void executeUpdate(String statement) {
        this.executeUpdate(statement, error -> {
            Logger.severe("An error occurred while running statement: " + statement);
            error.printStackTrace();
        });
    }

    public void executeUpdate(String statement, Consumer<SQLException> onFailure) {
        try (Connection connection = this.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(statement)) {

            preparedStatement.executeUpdate();
        } catch (SQLException ex) {
            onFailure.accept(ex);
        }
    }

    public void executeQuery(String statement, QueryConsumer<ResultSet> callback) {
        this.executeQuery(statement, callback, error -> {
            Logger.severe("An error occurred while running query: " + statement);
            error.printStackTrace();
        });
    }

    public void executeQuery(String statement, QueryConsumer<ResultSet> callback, Consumer<SQLException> onFailure) {
        try (Connection connection = this.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(statement);
                ResultSet result = preparedStatement.executeQuery()) {

            callback.accept(result);
        } catch (SQLException ex) {
            onFailure.accept(ex);
        }
    }

    public void buildStatement(String query, QueryConsumer<PreparedStatement> consumer) {
        this.buildStatement(query, consumer, error -> {
            Logger.severe("An error occurred while building statement: " + query);
            error.printStackTrace();
        });
    }

    public void buildStatement(String query, QueryConsumer<PreparedStatement> consumer, Consumer<SQLException> onFailure) {
        try (Connection connection = this.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            consumer.accept(preparedStatement);
        } catch (SQLException ex) {
            onFailure.accept(ex);
        }
    }

    public Connection getConnection() throws SQLException {
        return this.dataSource.getConnection();
    }

    public boolean isMysql() {
        return mysql;
    }

    public void close() {
        synchronized (this.pendingGenerators) {
            this.closing = true;
        }
        this.flushGeneratorWrites();
        synchronized (this.pendingGenerators) {
            if (!this.pendingGenerators.isEmpty() || !this.pendingRemovalWrites.isEmpty()) {
                Logger.severe("Database closed with " + this.pendingGenerators.size()
                        + " unsaved generator changes and " + this.pendingRemovalWrites.size()
                        + " unsaved pending block removals; check database connectivity before restarting.");
            }
        }
        if (this.dataSource != null) {
            this.dataSource.close();
        }
    }

    public interface QueryConsumer<T> {

        void accept(T value) throws SQLException;

    }

}
