package me.ar1hurgit.staffpanel.service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import me.ar1hurgit.staffpanel.manager.RuntimeState;
import me.ar1hurgit.staffpanel.model.PlayerNote;
import me.ar1hurgit.staffpanel.storage.StorageCoordinator;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class NoteService {

    private final RuntimeState state;
    private final StorageCoordinator storageCoordinator;
    private final StaffLogService staffLogService;

    public NoteService(RuntimeState state, StorageCoordinator storageCoordinator, StaffLogService staffLogService) {
        this.state = state;
        this.storageCoordinator = storageCoordinator;
        this.staffLogService = staffLogService;
    }

    public PlayerNote addNote(CommandSender author, OfflinePlayer target, String note) {
        PlayerNote record = new PlayerNote(
            UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
            target.getUniqueId(),
            target.getName() == null ? "Unknown" : target.getName(),
            author instanceof Player player ? player.getUniqueId() : null,
            author.getName(),
            note,
            Instant.now()
        );
        state.notes().put(record.id(), record);
        storageCoordinator.saveAsync(state.snapshot());
        staffLogService.log(author, "NOTE_ADD", target, note);
        return record;
    }

    public List<PlayerNote> notes(UUID targetId) {
        return state.notes().values().stream()
            .filter(record -> targetId.equals(record.targetId()))
            .sorted(Comparator.comparing(PlayerNote::createdAt).reversed())
            .toList();
    }
}
