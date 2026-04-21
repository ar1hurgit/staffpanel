package me.ar1hurgit.staffpanel.service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.manager.RuntimeState;
import me.ar1hurgit.staffpanel.model.ReportRecord;
import me.ar1hurgit.staffpanel.model.ReportStatus;
import me.ar1hurgit.staffpanel.storage.StorageCoordinator;
import me.ar1hurgit.staffpanel.utils.Permissions;
import org.bukkit.entity.Player;

public final class ReportService {

    private final RuntimeState state;
    private final StorageCoordinator storageCoordinator;
    private final StaffPanelConfig configuration;
    private final StaffLogService staffLogService;
    private final AlertService alertService;

    public ReportService(
        RuntimeState state,
        StorageCoordinator storageCoordinator,
        StaffPanelConfig configuration,
        StaffLogService staffLogService,
        AlertService alertService
    ) {
        this.state = state;
        this.storageCoordinator = storageCoordinator;
        this.configuration = configuration;
        this.staffLogService = staffLogService;
        this.alertService = alertService;
    }

    public ReportRecord create(Player reporter, Player target, String reason) {
        ReportRecord record = new ReportRecord(
            UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
            reporter.getUniqueId(),
            reporter.getName(),
            target.getUniqueId(),
            target.getName(),
            reason,
            Instant.now(),
            ReportStatus.OPEN,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        );
        state.reports().put(record.id(), record);
        storageCoordinator.saveAsync(state.snapshot());
        staffLogService.log(reporter, "REPORT_CREATE", target, reason);
        alertService.notifyStaff(
            Permissions.REPORTS,
            "reports.received-alert",
            Map.of("reporter", reporter.getName(), "target", target.getName(), "reason", reason),
            "report"
        );
        return record;
    }

    public Optional<ReportRecord> claim(String reportId, Player claimer) {
        ReportRecord current = state.reports().get(reportId);
        if (current == null || current.status() == ReportStatus.CLOSED) {
            return Optional.empty();
        }
        ReportRecord updated = current.claim(claimer.getUniqueId(), claimer.getName());
        state.reports().put(updated.id(), updated);
        storageCoordinator.saveAsync(state.snapshot());
        staffLogService.log(claimer, "REPORT_CLAIM", claimer, "Report #" + reportId);
        return Optional.of(updated);
    }

    public Optional<ReportRecord> close(String reportId, Player closer, String note) {
        ReportRecord current = state.reports().get(reportId);
        if (current == null || current.status() == ReportStatus.CLOSED) {
            return Optional.empty();
        }
        ReportRecord updated = current.close(closer.getUniqueId(), closer.getName(), note);
        state.reports().put(updated.id(), updated);
        storageCoordinator.saveAsync(state.snapshot());
        staffLogService.log(closer, "REPORT_CLOSE", closer, "Report #" + reportId + " fermé");
        return Optional.of(updated);
    }

    public List<ReportRecord> openReports() {
        return state.reports().values().stream()
            .filter(report -> report.status() != ReportStatus.CLOSED)
            .sorted(Comparator.comparing(ReportRecord::createdAt).reversed())
            .toList();
    }

    public List<ReportRecord> history(UUID targetId) {
        return state.reports().values().stream()
            .filter(report -> targetId.equals(report.targetId()))
            .sorted(Comparator.comparing(ReportRecord::createdAt).reversed())
            .toList();
    }

    public Optional<ReportRecord> find(String reportId) {
        return Optional.ofNullable(state.reports().get(reportId));
    }
}
