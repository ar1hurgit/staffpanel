package me.ar1hurgit.staffpanel.module;

import java.util.Set;

import me.ar1hurgit.commandframework.framework.core.CommandFramework;
import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.gui.GuiManager;
import me.ar1hurgit.staffpanel.listeners.ChatListener;
import me.ar1hurgit.staffpanel.listeners.CpsListener;
import me.ar1hurgit.staffpanel.listeners.FreezeListener;
import me.ar1hurgit.staffpanel.listeners.GuiListener;
import me.ar1hurgit.staffpanel.listeners.PlayerSessionListener;
import me.ar1hurgit.staffpanel.listeners.SanctionListener;
import me.ar1hurgit.staffpanel.listeners.StaffModeListener;
import me.ar1hurgit.staffpanel.listeners.StaffToolListener;
import me.ar1hurgit.staffpanel.manager.RuntimeState;
import me.ar1hurgit.staffpanel.manager.StaffItemManager;
import me.ar1hurgit.staffpanel.model.StorageMode;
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
import me.ar1hurgit.staffpanel.storage.SqliteStaffStorage;
import me.ar1hurgit.staffpanel.storage.StaffStorage;
import me.ar1hurgit.staffpanel.storage.StorageCoordinator;
import me.ar1hurgit.staffpanel.storage.StorageSnapshot;
import me.ar1hurgit.staffpanel.storage.YamlStaffStorage;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class StaffPanelBootstrap {

    private final JavaPlugin plugin;
    private final StaffPanelConfig configuration;
    private StorageCoordinator storageCoordinator;
    private RuntimeState runtimeState;
    private FreezeService freezeService;
    private CpsMonitorService cpsMonitorService;

    public StaffPanelBootstrap(JavaPlugin plugin, StaffPanelConfig configuration) {
        this.plugin = plugin;
        this.configuration = configuration;
    }

    public void enable() {
        StaffStorage storage = configuration.storageMode() == StorageMode.SQLITE
            ? new SqliteStaffStorage(plugin, configuration.sqliteFileName())
            : new YamlStaffStorage(plugin);

        storageCoordinator = new StorageCoordinator(plugin, storage);
        StorageSnapshot snapshot = storageCoordinator.load();
        runtimeState = new RuntimeState(snapshot);

        StaffItemManager itemManager = new StaffItemManager(plugin);
        StaffProfileService profileService = new StaffProfileService(runtimeState, storageCoordinator);
        StaffLogService staffLogService = new StaffLogService(runtimeState, storageCoordinator, configuration);
        AlertService alertService = new AlertService(plugin, configuration);
        SanctionService sanctionService = new SanctionService(plugin, runtimeState, storageCoordinator, configuration, staffLogService, alertService);
        ReportService reportService = new ReportService(runtimeState, storageCoordinator, configuration, staffLogService, alertService);
        NoteService noteService = new NoteService(runtimeState, storageCoordinator, staffLogService);
        VanishService vanishService = new VanishService(plugin, configuration, profileService, staffLogService);
        StaffModeService staffModeService = new StaffModeService(configuration, profileService, vanishService, staffLogService, itemManager);
        TeleportService teleportService = new TeleportService(configuration);
        freezeService = new FreezeService(plugin, configuration, sanctionService, staffLogService);
        ChatControlService chatControlService = new ChatControlService(plugin, configuration, profileService, staffLogService);
        cpsMonitorService = new CpsMonitorService(plugin, configuration, alertService, staffLogService);
        InspectionService inspectionService = new InspectionService(configuration, sanctionService, reportService, noteService, freezeService, cpsMonitorService);
        HistoryService historyService = new HistoryService(configuration, sanctionService, reportService, noteService);
        GuiManager guiManager = new GuiManager(configuration, inspectionService, sanctionService, reportService, freezeService, teleportService, chatControlService, cpsMonitorService, vanishService, staffModeService);

        StaffPanelRuntime runtime = new StaffPanelRuntime(
            plugin,
            configuration,
            itemManager,
            profileService,
            staffLogService,
            alertService,
            sanctionService,
            reportService,
            noteService,
            historyService,
            vanishService,
            staffModeService,
            teleportService,
            freezeService,
            chatControlService,
            inspectionService,
            cpsMonitorService,
            guiManager
        );
        RuntimeProvider.initialize(runtime);

        CommandFramework commandFramework = CommandFramework.builder(plugin)
            .messages(new FrameworkMessageResolver(configuration))
            .middleware(new CommandAuditMiddleware(staffLogService))
            .build();

        runtime.setCommandFramework(commandFramework);

        new CommandConflictResolver(plugin).unregister(Set.of(
            "staffpanel", "ban", "tempban", "mute", "kick", "warn", "unban", "clearwarns",
            "vanish", "staffmode", "freeze", "unfreeze", "invsee", "ecsee", "staffchat",
            "tp", "tphere", "randomtp", "gmsp", "gmc", "feed", "heal", "reports", "report",
            "history", "notes", "stafflogs"
        ));

        commandFramework.scanAndRegister("me.ar1hurgit.staffpanel.commands");
        registerListeners(guiManager, inspectionService, sanctionService, reportService, profileService, vanishService, staffModeService, chatControlService, itemManager, teleportService, freezeService, cpsMonitorService, alertService);

        freezeService.start();
        cpsMonitorService.start();
    }

    public void disable() {
        if (freezeService != null) {
            freezeService.shutdown();
        }
        if (cpsMonitorService != null) {
            cpsMonitorService.shutdown();
        }
        if (storageCoordinator != null && runtimeState != null) {
            storageCoordinator.shutdown(runtimeState.snapshot());
        }
        RuntimeProvider.clear();
    }

    private void registerListeners(
        GuiManager guiManager,
        InspectionService inspectionService,
        SanctionService sanctionService,
        ReportService reportService,
        StaffProfileService profileService,
        VanishService vanishService,
        StaffModeService staffModeService,
        ChatControlService chatControlService,
        StaffItemManager itemManager,
        TeleportService teleportService,
        FreezeService freezeService,
        CpsMonitorService cpsMonitorService,
        AlertService alertService
    ) {
        PluginManager pluginManager = plugin.getServer().getPluginManager();
        pluginManager.registerEvents(new GuiListener(), plugin);
        pluginManager.registerEvents(new PlayerSessionListener(vanishService, staffModeService, freezeService, profileService, sanctionService, alertService), plugin);
        pluginManager.registerEvents(new FreezeListener(configuration, freezeService), plugin);
        pluginManager.registerEvents(new StaffModeListener(staffModeService), plugin);
        pluginManager.registerEvents(new StaffToolListener(guiManager, inspectionService, itemManager, freezeService, teleportService, cpsMonitorService, staffModeService), plugin);
        pluginManager.registerEvents(new ChatListener(plugin, configuration, sanctionService, chatControlService), plugin);
        pluginManager.registerEvents(new SanctionListener(configuration, sanctionService), plugin);
        pluginManager.registerEvents(new CpsListener(cpsMonitorService), plugin);
    }
}
