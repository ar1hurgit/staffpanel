package me.ar1hurgit.staffpanel.model;

import java.time.Instant;
import java.util.UUID;

public record ReportRecord(
    String id,
    UUID reporterId,
    String reporterName,
    UUID targetId,
    String targetName,
    String reason,
    Instant createdAt,
    ReportStatus status,
    UUID claimedById,
    String claimedByName,
    Instant claimedAt,
    UUID closedById,
    String closedByName,
    Instant closedAt,
    String closureNote
) {

    public ReportRecord claim(UUID claimerId, String claimerName) {
        return new ReportRecord(
            id,
            reporterId,
            reporterName,
            targetId,
            targetName,
            reason,
            createdAt,
            ReportStatus.CLAIMED,
            claimerId,
            claimerName,
            Instant.now(),
            closedById,
            closedByName,
            closedAt,
            closureNote
        );
    }

    public ReportRecord close(UUID closerId, String closerName, String note) {
        return new ReportRecord(
            id,
            reporterId,
            reporterName,
            targetId,
            targetName,
            reason,
            createdAt,
            ReportStatus.CLOSED,
            claimedById,
            claimedByName,
            claimedAt,
            closerId,
            closerName,
            Instant.now(),
            note
        );
    }
}
