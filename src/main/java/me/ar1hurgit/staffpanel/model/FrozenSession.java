package me.ar1hurgit.staffpanel.model;

import java.time.Instant;
import java.util.UUID;

public record FrozenSession(
    UUID targetId,
    String targetName,
    UUID actorId,
    String actorName,
    String reason,
    Instant frozenAt
) {
}
