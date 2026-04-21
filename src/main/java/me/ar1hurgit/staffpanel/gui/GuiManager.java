package me.ar1hurgit.staffpanel.gui;

import java.util.Map;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.service.ChatControlService;
import me.ar1hurgit.staffpanel.service.CpsMonitorService;
import me.ar1hurgit.staffpanel.service.FreezeService;
import me.ar1hurgit.staffpanel.service.InspectionService;
import me.ar1hurgit.staffpanel.service.ReportService;
import me.ar1hurgit.staffpanel.service.SanctionService;
import me.ar1hurgit.staffpanel.service.StaffModeService;
import me.ar1hurgit.staffpanel.service.TeleportService;
import me.ar1hurgit.staffpanel.service.VanishService;
import org.bukkit.entity.Player;

public final class GuiManager {

    private final StaffPanelConfig configuration;
    private final InspectionService inspectionService;
    private final SanctionService sanctionService;
    private final ReportService reportService;
    private final FreezeService freezeService;
    private final TeleportService teleportService;
    private final ChatControlService chatControlService;
    private final CpsMonitorService cpsMonitorService;
    private final VanishService vanishService;
    private final StaffModeService staffModeService;

    public GuiManager(
        StaffPanelConfig configuration,
        InspectionService inspectionService,
        SanctionService sanctionService,
        ReportService reportService,
        FreezeService freezeService,
        TeleportService teleportService,
        ChatControlService chatControlService,
        CpsMonitorService cpsMonitorService,
        VanishService vanishService,
        StaffModeService staffModeService
    ) {
        this.configuration = configuration;
        this.inspectionService = inspectionService;
        this.sanctionService = sanctionService;
        this.reportService = reportService;
        this.freezeService = freezeService;
        this.teleportService = teleportService;
        this.chatControlService = chatControlService;
        this.cpsMonitorService = cpsMonitorService;
        this.vanishService = vanishService;
        this.staffModeService = staffModeService;
    }

    public void openStaffPanel(Player player) {
        new StaffPanelMenu(this, configuration, vanishService, staffModeService, reportService, teleportService).open(player);
        configuration.send(player, "panel.opened");
        configuration.play(player, "gui-open");
    }

    public void openSelector(Player viewer, String actionName, PlayerSelectionAction action) {
        new PlayerSelectorMenu(configuration, actionName, action).open(viewer);
        configuration.send(viewer, "panel.selector-opened", Map.of("action", actionName));
    }

    public void openReports(Player viewer) {
        new ReportsMenu(configuration, reportService).open(viewer);
    }

    public void openQuickSanctions(Player viewer, Player target) {
        new QuickSanctionsMenu(configuration, sanctionService, freezeService, target).open(viewer);
    }

    public void openChatControl(Player viewer) {
        new ChatControlMenu(configuration, chatControlService).open(viewer);
    }

    public void openPlayerInfo(Player viewer, Player target) {
        new PlayerInfoMenu(configuration, inspectionService, freezeService, cpsMonitorService, target).open(viewer);
    }

    public InspectionService inspectionService() {
        return inspectionService;
    }

    public FreezeService freezeService() {
        return freezeService;
    }

    public TeleportService teleportService() {
        return teleportService;
    }

    public CpsMonitorService cpsMonitorService() {
        return cpsMonitorService;
    }
}
