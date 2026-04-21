package me.ar1hurgit.staffpanel.storage;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import me.ar1hurgit.staffpanel.model.PlayerNote;
import me.ar1hurgit.staffpanel.model.ReportRecord;
import me.ar1hurgit.staffpanel.model.SanctionRecord;
import me.ar1hurgit.staffpanel.model.StaffLogEntry;
import me.ar1hurgit.staffpanel.model.StaffProfile;

public record StorageSnapshot(
    Map<UUID, StaffProfile> profiles,
    List<SanctionRecord> sanctions,
    List<ReportRecord> reports,
    List<PlayerNote> notes,
    List<StaffLogEntry> staffLogs
) {

    public static StorageSnapshot empty() {
        return new StorageSnapshot(Map.of(), List.of(), List.of(), List.of(), List.of());
    }
}
