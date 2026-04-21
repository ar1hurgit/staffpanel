package me.ar1hurgit.staffpanel.service;

import java.util.UUID;

import me.ar1hurgit.staffpanel.manager.RuntimeState;
import me.ar1hurgit.staffpanel.model.StaffProfile;
import me.ar1hurgit.staffpanel.storage.StorageCoordinator;
import org.bukkit.entity.Player;

public final class StaffProfileService {

    private final RuntimeState state;
    private final StorageCoordinator storageCoordinator;

    public StaffProfileService(RuntimeState state, StorageCoordinator storageCoordinator) {
        this.state = state;
        this.storageCoordinator = storageCoordinator;
    }

    public StaffProfile touch(Player player) {
        return state.profiles().compute(player.getUniqueId(), (uuid, existing) -> {
            if (existing == null) {
                return new StaffProfile(uuid, player.getName(), false, false, false);
            }
            return existing.withName(player.getName());
        });
    }

    public StaffProfile getOrCreate(UUID playerId, String playerName) {
        return state.profiles().compute(playerId, (uuid, existing) -> {
            if (existing == null) {
                return new StaffProfile(uuid, playerName, false, false, false);
            }
            return existing.withName(playerName);
        });
    }

    public StaffProfile profile(UUID playerId) {
        return state.profiles().get(playerId);
    }

    public boolean isVanished(UUID playerId) {
        StaffProfile profile = state.profiles().get(playerId);
        return profile != null && profile.vanished();
    }

    public boolean isStaffMode(UUID playerId) {
        StaffProfile profile = state.profiles().get(playerId);
        return profile != null && profile.staffMode();
    }

    public boolean isStaffChatEnabled(UUID playerId) {
        StaffProfile profile = state.profiles().get(playerId);
        return profile != null && profile.staffChat();
    }

    public StaffProfile setVanished(UUID playerId, String playerName, boolean vanished) {
        StaffProfile updated = state.profiles().compute(playerId, (uuid, existing) -> {
            StaffProfile profile = existing == null ? new StaffProfile(uuid, playerName, false, false, false) : existing.withName(playerName);
            return profile.withVanished(vanished);
        });
        persist();
        return updated;
    }

    public StaffProfile setStaffMode(UUID playerId, String playerName, boolean enabled) {
        StaffProfile updated = state.profiles().compute(playerId, (uuid, existing) -> {
            StaffProfile profile = existing == null ? new StaffProfile(uuid, playerName, false, false, false) : existing.withName(playerName);
            return profile.withStaffMode(enabled);
        });
        persist();
        return updated;
    }

    public StaffProfile setStaffChat(UUID playerId, String playerName, boolean enabled) {
        StaffProfile updated = state.profiles().compute(playerId, (uuid, existing) -> {
            StaffProfile profile = existing == null ? new StaffProfile(uuid, playerName, false, false, false) : existing.withName(playerName);
            return profile.withStaffChat(enabled);
        });
        persist();
        return updated;
    }

    private void persist() {
        storageCoordinator.saveAsync(state.snapshot());
    }
}
