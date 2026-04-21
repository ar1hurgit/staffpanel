package me.ar1hurgit.staffpanel.gui;

import java.util.List;
import java.util.Map;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.service.CpsMonitorService;
import me.ar1hurgit.staffpanel.service.FreezeService;
import me.ar1hurgit.staffpanel.service.InspectionService;
import me.ar1hurgit.staffpanel.utils.ItemFactory;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

public final class PlayerInfoMenu extends BaseMenu {

    private final StaffPanelConfig configuration;
    private final InspectionService inspectionService;
    private final FreezeService freezeService;
    private final CpsMonitorService cpsMonitorService;
    private final Player target;

    public PlayerInfoMenu(
        StaffPanelConfig configuration,
        InspectionService inspectionService,
        FreezeService freezeService,
        CpsMonitorService cpsMonitorService,
        Player target
    ) {
        super(27, configuration.guiTitle("player-info-title", Map.of("player", target.getName())));
        this.configuration = configuration;
        this.inspectionService = inspectionService;
        this.freezeService = freezeService;
        this.cpsMonitorService = cpsMonitorService;
        this.target = target;
        build();
    }

    private void build() {
        setItem(11, ItemFactory.item(Material.BOOK, "&eRésumé joueur", inspectionService.playerInfo(target)));
        setItem(13, ItemFactory.item(Material.CHEST, "&6Ouvrir l'inventaire", List.of("&7Inspecte l'inventaire du joueur.")));
        setItem(14, ItemFactory.item(Material.ENDER_CHEST, "&5Ouvrir l'ender chest", List.of("&7Inspecte l'ender chest du joueur.")));
        setItem(15, ItemFactory.item(Material.CLOCK, "&dDémarrer le CPS checker", List.of("&7Surveille ses clics en direct.")));
        setItem(16, ItemFactory.item(Material.PACKED_ICE, freezeService.isFrozen(target.getUniqueId()) ? "&aUnfreeze" : "&cFreeze", List.of("&7Bascule l'état freeze du joueur.")));
        fillBorders();
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        switch (event.getRawSlot()) {
            case 13 -> inspectionService.openInventory(player, target);
            case 14 -> inspectionService.openEnderChest(player, target);
            case 15 -> {
                cpsMonitorService.watch(player, target);
                configuration.send(player, "inspect.cps-started", Map.of("player", target.getName()));
                player.closeInventory();
            }
            case 16 -> {
                if (freezeService.isFrozen(target.getUniqueId())) {
                    freezeService.unfreeze(target, player);
                } else {
                    freezeService.freeze(target, player, "Freeze depuis la fiche joueur");
                }
                player.closeInventory();
            }
            default -> {
            }
        }
    }
}
