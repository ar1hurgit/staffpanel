package me.ar1hurgit.staffpanel.service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.model.PlayerNote;
import me.ar1hurgit.staffpanel.model.ReportRecord;
import me.ar1hurgit.staffpanel.model.SanctionRecord;
import me.ar1hurgit.staffpanel.utils.Text;
import org.bukkit.OfflinePlayer;

public final class HistoryService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
        .withZone(ZoneId.systemDefault());

    private final StaffPanelConfig configuration;
    private final SanctionService sanctionService;
    private final ReportService reportService;
    private final NoteService noteService;

    public HistoryService(
        StaffPanelConfig configuration,
        SanctionService sanctionService,
        ReportService reportService,
        NoteService noteService
    ) {
        this.configuration = configuration;
        this.sanctionService = sanctionService;
        this.reportService = reportService;
        this.noteService = noteService;
    }

    public List<String> renderHistory(OfflinePlayer target) {
        UUID targetId = target.getUniqueId();
        List<SanctionRecord> sanctions = sanctionService.history(targetId);
        List<ReportRecord> reports = reportService.history(targetId);
        List<PlayerNote> notes = noteService.notes(targetId);

        List<String> lines = new ArrayList<>();
        lines.add(configuration.message("history.header", Map.of("player", target.getName() == null ? "Unknown" : target.getName())));
        lines.add(configuration.message("history.sanctions-section"));
        if (sanctions.isEmpty()) {
            lines.add(" &7Aucune sanction.");
        } else {
            sanctions.stream().limit(10).forEach(record -> lines.add(" &8- &f" + record.type() + " &7• " + record.reason() + " &8• &7" + FORMATTER.format(record.createdAt())));
        }

        lines.add(configuration.message("history.reports-section"));
        if (reports.isEmpty()) {
            lines.add(" &7Aucun report.");
        } else {
            reports.stream().limit(10).forEach(record -> lines.add(" &8- &f#" + record.id() + " &7• " + record.reason() + " &8• &7" + FORMATTER.format(record.createdAt())));
        }

        lines.add(configuration.message("history.notes-section"));
        if (notes.isEmpty()) {
            lines.add(" &7Aucune note.");
        } else {
            notes.stream().limit(10).forEach(record -> lines.add(" &8- &f" + record.authorName() + " &7• " + record.note() + " &8• &7" + FORMATTER.format(record.createdAt())));
        }
        return lines.stream().map(Text::color).toList();
    }
}
