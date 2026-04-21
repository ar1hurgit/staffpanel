package me.ar1hurgit.staffpanel.model;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public record SanctionRecord(
    String id,
    UUID targetId,
    String targetName,
    UUID actorId,
    String actorName,
    SanctionType type,
    String reason,
    Instant createdAt,
    Instant expiresAt,
    boolean active,
    String revokedBy,
    Instant revokedAt
) {

    public boolean isPermanent() {
        return expiresAt == null;
    }

    public boolean isExpired() {
        return expiresAt != null && expiresAt.isBefore(Instant.now());
    }

    public boolean isCurrentlyActive() {
        return active && !isExpired();
    }

    public Duration remainingDuration() {
        return expiresAt == null ? null : Duration.between(Instant.now(), expiresAt);
    }

    public SanctionRecord deactivate(String revokedByName) {
        return new SanctionRecord(id, targetId, targetName, actorId, actorName, type, reason, createdAt, expiresAt, false, revokedByName, Instant.now());
    }
}
