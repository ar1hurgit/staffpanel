package me.ar1hurgit.staffpanel.model;

import java.time.Instant;
import java.util.UUID;

public record PlayerNote(
    String id,
    UUID targetId,
    String targetName,
    UUID authorId,
    String authorName,
    String note,
    Instant createdAt
) {
}
