package me.ar1hurgit.staffpanel.manager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.ConcurrentMap;

import me.ar1hurgit.staffpanel.model.PlayerNote;
import me.ar1hurgit.staffpanel.model.ReportRecord;
import me.ar1hurgit.staffpanel.model.SanctionRecord;
import me.ar1hurgit.staffpanel.model.StaffLogEntry;
import me.ar1hurgit.staffpanel.model.StaffProfile;
import me.ar1hurgit.staffpanel.storage.StorageSnapshot;

public final class RuntimeState {

    private final ConcurrentMap<UUID, StaffProfile> profiles = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, SanctionRecord> sanctions = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, ReportRecord> reports = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, PlayerNote> notes = new ConcurrentHashMap<>();
    private final ConcurrentLinkedDeque<StaffLogEntry> staffLogs = new ConcurrentLinkedDeque<>();

    public RuntimeState(StorageSnapshot snapshot) {
        profiles.putAll(snapshot.profiles());
        snapshot.sanctions().forEach(record -> sanctions.put(record.id(), record));
        snapshot.reports().forEach(record -> reports.put(record.id(), record));
        snapshot.notes().forEach(record -> notes.put(record.id(), record));
        staffLogs.addAll(snapshot.staffLogs());
    }

    public ConcurrentMap<UUID, StaffProfile> profiles() {
        return profiles;
    }

    public ConcurrentMap<String, SanctionRecord> sanctions() {
        return sanctions;
    }

    public ConcurrentMap<String, ReportRecord> reports() {
        return reports;
    }

    public ConcurrentMap<String, PlayerNote> notes() {
        return notes;
    }

    public ConcurrentLinkedDeque<StaffLogEntry> staffLogs() {
        return staffLogs;
    }

    public StorageSnapshot snapshot() {
        return new StorageSnapshot(
            Map.copyOf(profiles),
            List.copyOf(sanctions.values()),
            List.copyOf(reports.values()),
            List.copyOf(notes.values()),
            new ArrayList<>(staffLogs)
        );
    }
}
