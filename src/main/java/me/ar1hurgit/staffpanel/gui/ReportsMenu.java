package me.ar1hurgit.staffpanel.gui;

import java.util.List;
import java.util.Map;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.model.ReportRecord;
import me.ar1hurgit.staffpanel.service.ReportService;
import me.ar1hurgit.staffpanel.utils.ItemFactory;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;

public final class ReportsMenu extends BaseMenu {

    private final StaffPanelConfig configuration;
    private final ReportService reportService;
    private final java.util.Map<Integer, String> slotToReportId = new java.util.HashMap<>();

    public ReportsMenu(StaffPanelConfig configuration, ReportService reportService) {
        super(54, configuration.guiTitle("reports-title", Map.of()));
        this.configuration = configuration;
        this.reportService = reportService;
        build();
    }

    private void build() {
        List<ReportRecord> reports = reportService.openReports();
        if (reports.isEmpty()) {
            setItem(22, ItemFactory.item(Material.BARRIER, "&cAucun report", List.of("&7La file de reports est vide.")));
            fillBorders();
            return;
        }

        int slot = 0;
        for (ReportRecord report : reports.stream().limit(45).toList()) {
            slotToReportId.put(slot, report.id());
            setItem(slot, ItemFactory.item(
                Material.PAPER,
                "&cReport #" + report.id() + " &8• &f" + report.targetName(),
                List.of(
                    "&7Reporter: &f" + report.reporterName(),
                    "&7Raison: &f" + report.reason(),
                    "&7Etat: &f" + report.status().name(),
                    report.claimedByName() == null ? "&7Claimé par: &fPersonne" : "&7Claimé par: &f" + report.claimedByName(),
                    "&aLeft-click: claim",
                    "&cRight-click: close"
                )
            ));
            slot++;
        }
        fillBorders();
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        String reportId = slotToReportId.get(event.getRawSlot());
        if (reportId == null) {
            return;
        }

        if (event.getClick() == ClickType.LEFT) {
            reportService.claim(reportId, player).ifPresent(report -> {
                configuration.send(player, "reports.claimed", Map.of("id", report.id()));
                new ReportsMenu(configuration, reportService).open(player);
            });
            return;
        }

        reportService.close(reportId, player, "Fermé via l'interface staff").ifPresent(report -> {
            configuration.send(player, "reports.closed", Map.of("id", report.id()));
            new ReportsMenu(configuration, reportService).open(player);
        });
    }
}
