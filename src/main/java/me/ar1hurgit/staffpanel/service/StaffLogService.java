package me.ar1hurgit.staffpanel.service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.manager.RuntimeState;
import me.ar1hurgit.staffpanel.model.StaffLogEntry;
import me.ar1hurgit.staffpanel.storage.StorageCoordinator;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class StaffLogService {

    private final RuntimeState state;
    private final StorageCoordinator storageCoordinator;
    private final StaffPanelConfig configuration;

    public StaffLogService(RuntimeState state, StorageCoordinator storageCoordinator, StaffPanelConfig configuration) {
        this.state = state;
        this.storageCoordinator = storageCoordinator;
        this.configuration = configuration;
    }

    public void log(CommandSender actor, String action, OfflinePlayer target, String details) {
        add(new StaffLogEntry(
            UUID.randomUUID().toString(),
            actor instanceof Player player ? player.getUniqueId() : null,
            actor.getName(),
            action,
            target == null ? null : target.getName(),
            target == null ? null : target.getUniqueId(),
            details,
            Instant.now()
        ));
    }

    public void logSystem(String action, String targetName, UUID targetId, String details) {
        add(new StaffLogEntry(
            UUID.randomUUID().toString(),
            null,
            "System",
            action,
            targetName,
            targetId,
            details,
            Instant.now()
        ));
    }

    public List<StaffLogEntry> recent(int limit) {
        return state.staffLogs().stream()
            .sorted(Comparator.comparing(StaffLogEntry::createdAt).reversed())
            .limit(limit)
            .toList();
    }

    private void add(StaffLogEntry entry) {
        state.staffLogs().addLast(entry);
        while (state.staffLogs().size() > configuration.maxStaffLogs()) {
            state.staffLogs().pollFirst();
        }
        storageCoordinator.saveAsync(state.snapshot());
    }
}
