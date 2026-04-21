package me.ar1hurgit.staffpanel.storage;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import me.ar1hurgit.staffpanel.model.PlayerNote;
import me.ar1hurgit.staffpanel.model.ReportRecord;
import me.ar1hurgit.staffpanel.model.ReportStatus;
import me.ar1hurgit.staffpanel.model.SanctionRecord;
import me.ar1hurgit.staffpanel.model.SanctionType;
import me.ar1hurgit.staffpanel.model.StaffLogEntry;
import me.ar1hurgit.staffpanel.model.StaffProfile;
import org.bukkit.plugin.java.JavaPlugin;

public final class SqliteStaffStorage implements StaffStorage {

    private final File databaseFile;

    public SqliteStaffStorage(JavaPlugin plugin, String fileName) {
        this.databaseFile = new File(plugin.getDataFolder(), fileName);
    }

    @Override
    public StorageSnapshot load() {
        try (Connection connection = open()) {
            initialize(connection);

            Map<UUID, StaffProfile> profiles = new HashMap<>();
            try (Statement statement = connection.createStatement();
                 var resultSet = statement.executeQuery("SELECT * FROM profiles")) {
                while (resultSet.next()) {
                    UUID uuid = UUID.fromString(resultSet.getString("player_id"));
                    profiles.put(uuid, new StaffProfile(
                        uuid,
                        resultSet.getString("player_name"),
                        resultSet.getBoolean("vanished"),
                        resultSet.getBoolean("staff_mode"),
                        resultSet.getBoolean("staff_chat")
                    ));
                }
            }

            return new StorageSnapshot(
                profiles,
                loadSanctions(connection),
                loadReports(connection),
                loadNotes(connection),
                loadLogs(connection)
            );
        } catch (SQLException exception) {
            throw new IllegalStateException("Impossible de charger le stockage SQLite staff.", exception);
        }
    }

    @Override
    public void save(StorageSnapshot snapshot) {
        try (Connection connection = open()) {
            initialize(connection);
            connection.setAutoCommit(false);

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("DELETE FROM profiles");
                statement.executeUpdate("DELETE FROM sanctions");
                statement.executeUpdate("DELETE FROM reports");
                statement.executeUpdate("DELETE FROM notes");
                statement.executeUpdate("DELETE FROM staff_logs");
            }

            saveProfiles(connection, snapshot.profiles());
            saveSanctions(connection, snapshot.sanctions());
            saveReports(connection, snapshot.reports());
            saveNotes(connection, snapshot.notes());
            saveLogs(connection, snapshot.staffLogs());

            connection.commit();
        } catch (SQLException exception) {
            throw new IllegalStateException("Impossible de sauvegarder le stockage SQLite staff.", exception);
        }
    }

    @Override
    public void close() {
    }

    private Connection open() throws SQLException {
        databaseFile.getParentFile().mkdirs();
        return DriverManager.getConnection("jdbc:sqlite:" + databaseFile.getAbsolutePath());
    }

    private void initialize(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS profiles (
                    player_id TEXT PRIMARY KEY,
                    player_name TEXT NOT NULL,
                    vanished INTEGER NOT NULL,
                    staff_mode INTEGER NOT NULL,
                    staff_chat INTEGER NOT NULL
                )
                """);
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS sanctions (
                    id TEXT PRIMARY KEY,
                    target_id TEXT,
                    target_name TEXT,
                    actor_id TEXT,
                    actor_name TEXT,
                    type TEXT,
                    reason TEXT,
                    created_at INTEGER,
                    expires_at INTEGER,
                    active INTEGER,
                    revoked_by TEXT,
                    revoked_at INTEGER
                )
                """);
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS reports (
                    id TEXT PRIMARY KEY,
                    reporter_id TEXT,
                    reporter_name TEXT,
                    target_id TEXT,
                    target_name TEXT,
                    reason TEXT,
                    created_at INTEGER,
                    status TEXT,
                    claimed_by_id TEXT,
                    claimed_by_name TEXT,
                    claimed_at INTEGER,
                    closed_by_id TEXT,
                    closed_by_name TEXT,
                    closed_at INTEGER,
                    closure_note TEXT
                )
                """);
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS notes (
                    id TEXT PRIMARY KEY,
                    target_id TEXT,
                    target_name TEXT,
                    author_id TEXT,
                    author_name TEXT,
                    note TEXT,
                    created_at INTEGER
                )
                """);
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS staff_logs (
                    id TEXT PRIMARY KEY,
                    actor_id TEXT,
                    actor_name TEXT,
                    action TEXT,
                    target_name TEXT,
                    target_id TEXT,
                    details TEXT,
                    created_at INTEGER
                )
                """);
        }
    }

    private List<SanctionRecord> loadSanctions(Connection connection) throws SQLException {
        List<SanctionRecord> sanctions = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             var resultSet = statement.executeQuery("SELECT * FROM sanctions")) {
            while (resultSet.next()) {
                sanctions.add(new SanctionRecord(
                    resultSet.getString("id"),
                    uuid(resultSet.getString("target_id")),
                    resultSet.getString("target_name"),
                    uuid(resultSet.getString("actor_id")),
                    resultSet.getString("actor_name"),
                    SanctionType.valueOf(resultSet.getString("type")),
                    resultSet.getString("reason"),
                    instant(resultSet.getLong("created_at")),
                    resultSet.getLong("expires_at") == 0L ? null : instant(resultSet.getLong("expires_at")),
                    resultSet.getBoolean("active"),
                    resultSet.getString("revoked_by"),
                    resultSet.getLong("revoked_at") == 0L ? null : instant(resultSet.getLong("revoked_at"))
                ));
            }
        }
        return sanctions;
    }

    private List<ReportRecord> loadReports(Connection connection) throws SQLException {
        List<ReportRecord> reports = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             var resultSet = statement.executeQuery("SELECT * FROM reports")) {
            while (resultSet.next()) {
                reports.add(new ReportRecord(
                    resultSet.getString("id"),
                    uuid(resultSet.getString("reporter_id")),
                    resultSet.getString("reporter_name"),
                    uuid(resultSet.getString("target_id")),
                    resultSet.getString("target_name"),
                    resultSet.getString("reason"),
                    instant(resultSet.getLong("created_at")),
                    ReportStatus.valueOf(resultSet.getString("status")),
                    uuid(resultSet.getString("claimed_by_id")),
                    resultSet.getString("claimed_by_name"),
                    resultSet.getLong("claimed_at") == 0L ? null : instant(resultSet.getLong("claimed_at")),
                    uuid(resultSet.getString("closed_by_id")),
                    resultSet.getString("closed_by_name"),
                    resultSet.getLong("closed_at") == 0L ? null : instant(resultSet.getLong("closed_at")),
                    resultSet.getString("closure_note")
                ));
            }
        }
        return reports;
    }

    private List<PlayerNote> loadNotes(Connection connection) throws SQLException {
        List<PlayerNote> notes = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             var resultSet = statement.executeQuery("SELECT * FROM notes")) {
            while (resultSet.next()) {
                notes.add(new PlayerNote(
                    resultSet.getString("id"),
                    uuid(resultSet.getString("target_id")),
                    resultSet.getString("target_name"),
                    uuid(resultSet.getString("author_id")),
                    resultSet.getString("author_name"),
                    resultSet.getString("note"),
                    instant(resultSet.getLong("created_at"))
                ));
            }
        }
        return notes;
    }

    private List<StaffLogEntry> loadLogs(Connection connection) throws SQLException {
        List<StaffLogEntry> logs = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             var resultSet = statement.executeQuery("SELECT * FROM staff_logs")) {
            while (resultSet.next()) {
                logs.add(new StaffLogEntry(
                    resultSet.getString("id"),
                    uuid(resultSet.getString("actor_id")),
                    resultSet.getString("actor_name"),
                    resultSet.getString("action"),
                    resultSet.getString("target_name"),
                    uuid(resultSet.getString("target_id")),
                    resultSet.getString("details"),
                    instant(resultSet.getLong("created_at"))
                ));
            }
        }
        return logs;
    }

    private void saveProfiles(Connection connection, Map<UUID, StaffProfile> profiles) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
            "INSERT INTO profiles(player_id, player_name, vanished, staff_mode, staff_chat) VALUES (?, ?, ?, ?, ?)"
        )) {
            for (StaffProfile profile : profiles.values()) {
                statement.setString(1, profile.playerId().toString());
                statement.setString(2, profile.lastKnownName());
                statement.setBoolean(3, profile.vanished());
                statement.setBoolean(4, profile.staffMode());
                statement.setBoolean(5, profile.staffChat());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void saveSanctions(Connection connection, List<SanctionRecord> sanctions) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
            "INSERT INTO sanctions(id, target_id, target_name, actor_id, actor_name, type, reason, created_at, expires_at, active, revoked_by, revoked_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
        )) {
            for (SanctionRecord record : sanctions) {
                statement.setString(1, record.id());
                statement.setString(2, value(record.targetId()));
                statement.setString(3, record.targetName());
                statement.setString(4, value(record.actorId()));
                statement.setString(5, record.actorName());
                statement.setString(6, record.type().name());
                statement.setString(7, record.reason());
                statement.setLong(8, record.createdAt().toEpochMilli());
                statement.setLong(9, value(record.expiresAt()));
                statement.setBoolean(10, record.active());
                statement.setString(11, record.revokedBy());
                statement.setLong(12, value(record.revokedAt()));
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void saveReports(Connection connection, List<ReportRecord> reports) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
            "INSERT INTO reports(id, reporter_id, reporter_name, target_id, target_name, reason, created_at, status, claimed_by_id, claimed_by_name, claimed_at, closed_by_id, closed_by_name, closed_at, closure_note) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
        )) {
            for (ReportRecord record : reports) {
                statement.setString(1, record.id());
                statement.setString(2, value(record.reporterId()));
                statement.setString(3, record.reporterName());
                statement.setString(4, value(record.targetId()));
                statement.setString(5, record.targetName());
                statement.setString(6, record.reason());
                statement.setLong(7, record.createdAt().toEpochMilli());
                statement.setString(8, record.status().name());
                statement.setString(9, value(record.claimedById()));
                statement.setString(10, record.claimedByName());
                statement.setLong(11, value(record.claimedAt()));
                statement.setString(12, value(record.closedById()));
                statement.setString(13, record.closedByName());
                statement.setLong(14, value(record.closedAt()));
                statement.setString(15, record.closureNote());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void saveNotes(Connection connection, List<PlayerNote> notes) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
            "INSERT INTO notes(id, target_id, target_name, author_id, author_name, note, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)"
        )) {
            for (PlayerNote record : notes) {
                statement.setString(1, record.id());
                statement.setString(2, value(record.targetId()));
                statement.setString(3, record.targetName());
                statement.setString(4, value(record.authorId()));
                statement.setString(5, record.authorName());
                statement.setString(6, record.note());
                statement.setLong(7, record.createdAt().toEpochMilli());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void saveLogs(Connection connection, List<StaffLogEntry> logs) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
            "INSERT INTO staff_logs(id, actor_id, actor_name, action, target_name, target_id, details, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)"
        )) {
            for (StaffLogEntry record : logs) {
                statement.setString(1, record.id());
                statement.setString(2, value(record.actorId()));
                statement.setString(3, record.actorName());
                statement.setString(4, record.action());
                statement.setString(5, record.targetName());
                statement.setString(6, value(record.targetId()));
                statement.setString(7, record.details());
                statement.setLong(8, record.createdAt().toEpochMilli());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private UUID uuid(String value) {
        return value == null || value.isBlank() ? null : UUID.fromString(value);
    }

    private String value(UUID uuid) {
        return uuid == null ? null : uuid.toString();
    }

    private long value(Instant instant) {
        return instant == null ? 0L : instant.toEpochMilli();
    }

    private Instant instant(long epochMillis) {
        return Instant.ofEpochMilli(epochMillis);
    }
}
