package me.ar1hurgit.staffpanel.storage;

import java.io.File;
import java.io.IOException;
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
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class YamlStaffStorage implements StaffStorage {

    private final File file;

    public YamlStaffStorage(JavaPlugin plugin) {
        this.file = new File(plugin.getDataFolder(), "staff-data.yml");
    }

    @Override
    public StorageSnapshot load() {
        if (!file.exists()) {
            return StorageSnapshot.empty();
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        Map<UUID, StaffProfile> profiles = new HashMap<>();
        ConfigurationSection profileSection = yaml.getConfigurationSection("profiles");
        if (profileSection != null) {
            for (String key : profileSection.getKeys(false)) {
                UUID uuid = UUID.fromString(key);
                ConfigurationSection section = profileSection.getConfigurationSection(key);
                profiles.put(uuid, new StaffProfile(
                    uuid,
                    section.getString("name", "Unknown"),
                    section.getBoolean("vanished"),
                    section.getBoolean("staffMode"),
                    section.getBoolean("staffChat")
                ));
            }
        }

        return new StorageSnapshot(
            profiles,
            loadSanctions(yaml.getConfigurationSection("sanctions")),
            loadReports(yaml.getConfigurationSection("reports")),
            loadNotes(yaml.getConfigurationSection("notes")),
            loadLogs(yaml.getConfigurationSection("logs"))
        );
    }

    @Override
    public void save(StorageSnapshot snapshot) {
        YamlConfiguration yaml = new YamlConfiguration();

        for (Map.Entry<UUID, StaffProfile> entry : snapshot.profiles().entrySet()) {
            String path = "profiles." + entry.getKey();
            StaffProfile profile = entry.getValue();
            yaml.set(path + ".name", profile.lastKnownName());
            yaml.set(path + ".vanished", profile.vanished());
            yaml.set(path + ".staffMode", profile.staffMode());
            yaml.set(path + ".staffChat", profile.staffChat());
        }

        snapshot.sanctions().forEach(record -> {
            String path = "sanctions." + record.id();
            writeSanction(yaml, path, record);
        });

        snapshot.reports().forEach(record -> {
            String path = "reports." + record.id();
            writeReport(yaml, path, record);
        });

        snapshot.notes().forEach(record -> {
            String path = "notes." + record.id();
            writeNote(yaml, path, record);
        });

        snapshot.staffLogs().forEach(record -> {
            String path = "logs." + record.id();
            writeLog(yaml, path, record);
        });

        try {
            file.getParentFile().mkdirs();
            yaml.save(file);
        } catch (IOException exception) {
            throw new IllegalStateException("Impossible de sauvegarder le stockage YAML staff.", exception);
        }
    }

    @Override
    public void close() {
    }

    private List<SanctionRecord> loadSanctions(ConfigurationSection section) {
        List<SanctionRecord> sanctions = new ArrayList<>();
        if (section == null) {
            return sanctions;
        }
        for (String key : section.getKeys(false)) {
            ConfigurationSection entry = section.getConfigurationSection(key);
            sanctions.add(new SanctionRecord(
                key,
                uuid(entry.getString("targetId")),
                entry.getString("targetName", "Unknown"),
                uuid(entry.getString("actorId")),
                entry.getString("actorName", "Console"),
                SanctionType.valueOf(entry.getString("type", "WARN")),
                entry.getString("reason", ""),
                instant(entry.getLong("createdAt")),
                entry.contains("expiresAt") ? instant(entry.getLong("expiresAt")) : null,
                entry.getBoolean("active", true),
                entry.getString("revokedBy"),
                entry.contains("revokedAt") ? instant(entry.getLong("revokedAt")) : null
            ));
        }
        return sanctions;
    }

    private List<ReportRecord> loadReports(ConfigurationSection section) {
        List<ReportRecord> reports = new ArrayList<>();
        if (section == null) {
            return reports;
        }
        for (String key : section.getKeys(false)) {
            ConfigurationSection entry = section.getConfigurationSection(key);
            reports.add(new ReportRecord(
                key,
                uuid(entry.getString("reporterId")),
                entry.getString("reporterName", "Unknown"),
                uuid(entry.getString("targetId")),
                entry.getString("targetName", "Unknown"),
                entry.getString("reason", ""),
                instant(entry.getLong("createdAt")),
                ReportStatus.valueOf(entry.getString("status", "OPEN")),
                uuid(entry.getString("claimedById")),
                entry.getString("claimedByName"),
                entry.contains("claimedAt") ? instant(entry.getLong("claimedAt")) : null,
                uuid(entry.getString("closedById")),
                entry.getString("closedByName"),
                entry.contains("closedAt") ? instant(entry.getLong("closedAt")) : null,
                entry.getString("closureNote")
            ));
        }
        return reports;
    }

    private List<PlayerNote> loadNotes(ConfigurationSection section) {
        List<PlayerNote> notes = new ArrayList<>();
        if (section == null) {
            return notes;
        }
        for (String key : section.getKeys(false)) {
            ConfigurationSection entry = section.getConfigurationSection(key);
            notes.add(new PlayerNote(
                key,
                uuid(entry.getString("targetId")),
                entry.getString("targetName", "Unknown"),
                uuid(entry.getString("authorId")),
                entry.getString("authorName", "Console"),
                entry.getString("note", ""),
                instant(entry.getLong("createdAt"))
            ));
        }
        return notes;
    }

    private List<StaffLogEntry> loadLogs(ConfigurationSection section) {
        List<StaffLogEntry> logs = new ArrayList<>();
        if (section == null) {
            return logs;
        }
        for (String key : section.getKeys(false)) {
            ConfigurationSection entry = section.getConfigurationSection(key);
            logs.add(new StaffLogEntry(
                key,
                uuid(entry.getString("actorId")),
                entry.getString("actorName", "System"),
                entry.getString("action", "UNKNOWN"),
                entry.getString("targetName"),
                uuid(entry.getString("targetId")),
                entry.getString("details", ""),
                instant(entry.getLong("createdAt"))
            ));
        }
        return logs;
    }

    private void writeSanction(YamlConfiguration yaml, String path, SanctionRecord record) {
        yaml.set(path + ".targetId", value(record.targetId()));
        yaml.set(path + ".targetName", record.targetName());
        yaml.set(path + ".actorId", value(record.actorId()));
        yaml.set(path + ".actorName", record.actorName());
        yaml.set(path + ".type", record.type().name());
        yaml.set(path + ".reason", record.reason());
        yaml.set(path + ".createdAt", record.createdAt().toEpochMilli());
        yaml.set(path + ".expiresAt", record.expiresAt() == null ? null : record.expiresAt().toEpochMilli());
        yaml.set(path + ".active", record.active());
        yaml.set(path + ".revokedBy", record.revokedBy());
        yaml.set(path + ".revokedAt", record.revokedAt() == null ? null : record.revokedAt().toEpochMilli());
    }

    private void writeReport(YamlConfiguration yaml, String path, ReportRecord record) {
        yaml.set(path + ".reporterId", value(record.reporterId()));
        yaml.set(path + ".reporterName", record.reporterName());
        yaml.set(path + ".targetId", value(record.targetId()));
        yaml.set(path + ".targetName", record.targetName());
        yaml.set(path + ".reason", record.reason());
        yaml.set(path + ".createdAt", record.createdAt().toEpochMilli());
        yaml.set(path + ".status", record.status().name());
        yaml.set(path + ".claimedById", value(record.claimedById()));
        yaml.set(path + ".claimedByName", record.claimedByName());
        yaml.set(path + ".claimedAt", record.claimedAt() == null ? null : record.claimedAt().toEpochMilli());
        yaml.set(path + ".closedById", value(record.closedById()));
        yaml.set(path + ".closedByName", record.closedByName());
        yaml.set(path + ".closedAt", record.closedAt() == null ? null : record.closedAt().toEpochMilli());
        yaml.set(path + ".closureNote", record.closureNote());
    }

    private void writeNote(YamlConfiguration yaml, String path, PlayerNote record) {
        yaml.set(path + ".targetId", value(record.targetId()));
        yaml.set(path + ".targetName", record.targetName());
        yaml.set(path + ".authorId", value(record.authorId()));
        yaml.set(path + ".authorName", record.authorName());
        yaml.set(path + ".note", record.note());
        yaml.set(path + ".createdAt", record.createdAt().toEpochMilli());
    }

    private void writeLog(YamlConfiguration yaml, String path, StaffLogEntry record) {
        yaml.set(path + ".actorId", value(record.actorId()));
        yaml.set(path + ".actorName", record.actorName());
        yaml.set(path + ".action", record.action());
        yaml.set(path + ".targetName", record.targetName());
        yaml.set(path + ".targetId", value(record.targetId()));
        yaml.set(path + ".details", record.details());
        yaml.set(path + ".createdAt", record.createdAt().toEpochMilli());
    }

    private UUID uuid(String value) {
        return value == null || value.isBlank() ? null : UUID.fromString(value);
    }

    private String value(UUID uuid) {
        return uuid == null ? null : uuid.toString();
    }

    private Instant instant(long epoch) {
        return Instant.ofEpochMilli(epoch);
    }
}
