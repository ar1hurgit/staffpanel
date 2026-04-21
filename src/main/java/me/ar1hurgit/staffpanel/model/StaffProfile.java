package me.ar1hurgit.staffpanel.model;

import java.util.UUID;

public record StaffProfile(
    UUID playerId,
    String lastKnownName,
    boolean vanished,
    boolean staffMode,
    boolean staffChat
) {

    public StaffProfile withName(String name) {
        return new StaffProfile(playerId, name, vanished, staffMode, staffChat);
    }

    public StaffProfile withVanished(boolean value) {
        return new StaffProfile(playerId, lastKnownName, value, staffMode, staffChat);
    }

    public StaffProfile withStaffMode(boolean value) {
        return new StaffProfile(playerId, lastKnownName, vanished, value, staffChat);
    }

    public StaffProfile withStaffChat(boolean value) {
        return new StaffProfile(playerId, lastKnownName, vanished, staffMode, value);
    }
}
