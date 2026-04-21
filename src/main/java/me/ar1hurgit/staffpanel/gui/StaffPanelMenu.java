package me.ar1hurgit.staffpanel.gui;

import java.util.List;
import java.util.Map;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.service.ReportService;
import me.ar1hurgit.staffpanel.service.StaffModeService;
import me.ar1hurgit.staffpanel.service.TeleportService;
import me.ar1hurgit.staffpanel.service.VanishService;
import me.ar1hurgit.staffpanel.utils.ItemFactory;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

public final class StaffPanelMenu extends BaseMenu {

    private final GuiManager guiManager;
    private final StaffPanelConfig configuration;
    private final VanishService vanishService;
    private final StaffModeService staffModeService;
    private final ReportService reportService;
    private final TeleportService teleportService;

    public StaffPanelMenu(
        GuiManager guiManager,
        StaffPanelConfig configuration,
        VanishService vanishService,
        StaffModeService staffModeService,
        ReportService reportService,
        TeleportService teleportService
    ) {
        super(27, configuration.guiTitle("staff-panel-title", Map.of()));
        this.guiManager = guiManager;
        this.configuration = configuration;
        this.vanishService = vanishService;
        this.staffModeService = staffModeService;
        this.reportService = reportService;
        this.teleportService = teleportService;
        build();
    }

    private void build() {
        setItem(10, ItemFactory.item(Material.ENDER_EYE, "&bVanish ON/OFF", List.of("&7Active ou désactive ton vanish staff.")));
        setItem(11, ItemFactory.item(Material.NETHER_STAR, "&6Staff Mode ON/OFF", List.of("&7Equipe automatiquement tes outils staff.")));
        setItem(12, ItemFactory.item(Material.PACKED_ICE, "&cFreeze joueur", List.of("&7Choisis un joueur à freeze.")));
        setItem(13, ItemFactory.item(Material.FEATHER, "&bTeleport random player", List.of("&7Téléporte-toi sur un joueur aléatoire.")));
        setItem(14, ItemFactory.item(Material.BOOK, "&ePlayer Infos", List.of("&7Consulte les infos staff d'un joueur.")));
        setItem(15, ItemFactory.item(Material.PAPER, "&aOpen Reports", List.of("&7" + reportService.openReports().size() + " report(s) encore ouverts.")));
        setItem(16, ItemFactory.item(Material.CLOCK, "&dCPS Checker", List.of("&7Lance une surveillance CPS en direct.")));
        setItem(19, ItemFactory.item(Material.CHEST, "&6Inventory Inspect", List.of("&7Ouvre l'inventaire d'un joueur.")));
        setItem(20, ItemFactory.item(Material.ENDER_CHEST, "&5EnderChest Inspect", List.of("&7Ouvre l'ender chest d'un joueur.")));
        setItem(21, ItemFactory.item(Material.OAK_SIGN, "&3Chat Control", List.of("&7Contrôle l'état global du chat.")));
        setItem(22, ItemFactory.item(Material.REDSTONE_BLOCK, "&cSanctions rapides", List.of("&7Applique rapidement une sanction.")));
        fillBorders();
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        switch (event.getRawSlot()) {
            case 10 -> vanishService.toggle(player);
            case 11 -> staffModeService.toggle(player);
            case 12 -> guiManager.openSelector(player, "freeze", (viewer, target) ->
                guiManager.freezeService().freeze(target, viewer, "Sélection via le panel staff"));
            case 13 -> {
                Player target = teleportService.randomTeleport(player);
                if (target == null) {
                    configuration.send(player, "generic.not-enough-players");
                }
            }
            case 14 -> guiManager.openSelector(player, "infos joueur", guiManager::openPlayerInfo);
            case 15 -> guiManager.openReports(player);
            case 16 -> guiManager.openSelector(player, "CPS checker", (viewer, target) -> {
                guiManager.cpsMonitorService().watch(viewer, target);
                configuration.send(viewer, "inspect.cps-started", Map.of("player", target.getName()));
            });
            case 19 -> guiManager.openSelector(player, "inventory inspect", guiManager.inspectionService()::openInventory);
            case 20 -> guiManager.openSelector(player, "ender chest inspect", guiManager.inspectionService()::openEnderChest);
            case 21 -> guiManager.openChatControl(player);
            case 22 -> guiManager.openSelector(player, "sanctions rapides", guiManager::openQuickSanctions);
            default -> {
            }
        }
    }
}
