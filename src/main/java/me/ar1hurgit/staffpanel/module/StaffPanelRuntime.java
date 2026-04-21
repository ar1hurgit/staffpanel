package me.ar1hurgit.staffpanel.module;

import me.ar1hurgit.commandframework.framework.core.CommandFramework;
import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.gui.GuiManager;
import me.ar1hurgit.staffpanel.manager.StaffItemManager;
import me.ar1hurgit.staffpanel.service.AlertService;
import me.ar1hurgit.staffpanel.service.ChatControlService;
import me.ar1hurgit.staffpanel.service.CpsMonitorService;
import me.ar1hurgit.staffpanel.service.FreezeService;
import me.ar1hurgit.staffpanel.service.HistoryService;
import me.ar1hurgit.staffpanel.service.InspectionService;
import me.ar1hurgit.staffpanel.service.NoteService;
import me.ar1hurgit.staffpanel.service.ReportService;
import me.ar1hurgit.staffpanel.service.SanctionService;
import me.ar1hurgit.staffpanel.service.StaffLogService;
import me.ar1hurgit.staffpanel.service.StaffModeService;
import me.ar1hurgit.staffpanel.service.StaffProfileService;
import me.ar1hurgit.staffpanel.service.TeleportService;
import me.ar1hurgit.staffpanel.service.VanishService;
import org.bukkit.plugin.java.JavaPlugin;

public final class StaffPanelRuntime {

    private final JavaPlugin plugin;
    private final StaffPanelConfig configuration;
    private final StaffItemManager itemManager;
    private final StaffProfileService profileService;
    private final StaffLogService staffLogService;
    private final AlertService alertService;
    private final SanctionService sanctionService;
    private final ReportService reportService;
    private final NoteService noteService;
    private final HistoryService historyService;
    private final VanishService vanishService;
    private final StaffModeService staffModeService;
    private final TeleportService teleportService;
    private final FreezeService freezeService;
    private final ChatControlService chatControlService;
    private final InspectionService inspectionService;
    private final CpsMonitorService cpsMonitorService;
    private final GuiManager guiManager;
    private CommandFramework commandFramework;

    public StaffPanelRuntime(
        JavaPlugin plugin,
        StaffPanelConfig configuration,
        StaffItemManager itemManager,
        StaffProfileService profileService,
        StaffLogService staffLogService,
        AlertService alertService,
        SanctionService sanctionService,
        ReportService reportService,
        NoteService noteService,
        HistoryService historyService,
        VanishService vanishService,
        StaffModeService staffModeService,
        TeleportService teleportService,
        FreezeService freezeService,
        ChatControlService chatControlService,
        InspectionService inspectionService,
        CpsMonitorService cpsMonitorService,
        GuiManager guiManager
    ) {
        this.plugin = plugin;
        this.configuration = configuration;
        this.itemManager = itemManager;
        this.profileService = profileService;
        this.staffLogService = staffLogService;
        this.alertService = alertService;
        this.sanctionService = sanctionService;
        this.reportService = reportService;
        this.noteService = noteService;
        this.historyService = historyService;
        this.vanishService = vanishService;
        this.staffModeService = staffModeService;
        this.teleportService = teleportService;
        this.freezeService = freezeService;
        this.chatControlService = chatControlService;
        this.inspectionService = inspectionService;
        this.cpsMonitorService = cpsMonitorService;
        this.guiManager = guiManager;
    }

    public JavaPlugin plugin() {
        return plugin;
    }

    public StaffPanelConfig configuration() {
        return configuration;
    }

    public StaffItemManager itemManager() {
        return itemManager;
    }

    public StaffProfileService profileService() {
        return profileService;
    }

    public StaffLogService staffLogService() {
        return staffLogService;
    }

    public AlertService alertService() {
        return alertService;
    }

    public SanctionService sanctionService() {
        return sanctionService;
    }

    public ReportService reportService() {
        return reportService;
    }

    public NoteService noteService() {
        return noteService;
    }

    public HistoryService historyService() {
        return historyService;
    }

    public VanishService vanishService() {
        return vanishService;
    }

    public StaffModeService staffModeService() {
        return staffModeService;
    }

    public TeleportService teleportService() {
        return teleportService;
    }

    public FreezeService freezeService() {
        return freezeService;
    }

    public ChatControlService chatControlService() {
        return chatControlService;
    }

    public InspectionService inspectionService() {
        return inspectionService;
    }

    public CpsMonitorService cpsMonitorService() {
        return cpsMonitorService;
    }

    public GuiManager guiManager() {
        return guiManager;
    }

    public CommandFramework commandFramework() {
        return commandFramework;
    }

    public void setCommandFramework(CommandFramework commandFramework) {
        this.commandFramework = commandFramework;
    }
}
