package me.ar1hurgit.staffpanel.model;

import java.time.Instant;
import java.util.UUID;

public record StaffLogEntry(
    String id,
    UUID actorId,
    String actorName,
    String action,
    String targetName,
    UUID targetId,
    String details,
    Instant createdAt
) {
}
