package me.ar1hurgit.staffpanel.gui;

import java.util.List;
import java.util.Map;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.service.FreezeService;
import me.ar1hurgit.staffpanel.service.SanctionService;
import me.ar1hurgit.staffpanel.utils.ItemFactory;
import me.ar1hurgit.staffpanel.utils.TimeParser;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

public final class QuickSanctionsMenu extends BaseMenu {

    private final StaffPanelConfig configuration;
    private final SanctionService sanctionService;
    private final FreezeService freezeService;
    private final Player target;

    public QuickSanctionsMenu(
        StaffPanelConfig configuration,
        SanctionService sanctionService,
        FreezeService freezeService,
        Player target
    ) {
        super(27, configuration.guiTitle("sanctions-title", Map.of("player", target.getName())));
        this.configuration = configuration;
        this.sanctionService = sanctionService;
        this.freezeService = freezeService;
        this.target = target;
        build();
    }

    private void build() {
        setItem(10, ItemFactory.item(Material.YELLOW_CONCRETE, "&eWarn", List.of("&7Avertissement rapide.")));
        setItem(11, ItemFactory.item(Material.GOLDEN_SWORD, "&6Kick", List.of("&7Kick immédiat.")));
        setItem(12, ItemFactory.item(Material.ORANGE_CONCRETE, "&6Mute 30m", List.of("&7Mute rapide depuis le panel.")));
        setItem(13, ItemFactory.item(Material.RED_CONCRETE, "&cTempBan 1d", List.of("&7Tempban rapide depuis le panel.")));
        setItem(14, ItemFactory.item(Material.BEDROCK, "&4Ban permanent", List.of("&7Ban permanent immédiat.")));
        setItem(15, ItemFactory.item(Material.PACKED_ICE, freezeService.isFrozen(target.getUniqueId()) ? "&aUnfreeze" : "&cFreeze", List.of("&7Bascule l'état freeze du joueur.")));
        fillBorders();
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        switch (event.getRawSlot()) {
            case 10 -> sanctionService.warn(player, target, "Avertissement rapide via le panel");
            case 11 -> sanctionService.kick(player, target, "Kick rapide via le panel");
            case 12 -> sanctionService.mute(player, target, TimeParser.parseDuration(configuration.quickMuteDuration()), "Mute rapide via le panel");
            case 13 -> sanctionService.tempBan(player, target, TimeParser.parseDuration(configuration.quickTempbanDuration()), "Tempban rapide via le panel");
            case 14 -> sanctionService.ban(player, target, "Ban rapide via le panel");
            case 15 -> {
                if (freezeService.isFrozen(target.getUniqueId())) {
                    freezeService.unfreeze(target, player);
                } else {
                    freezeService.freeze(target, player, "Freeze rapide via le panel");
                }
            }
            default -> {
                return;
            }
        }
        player.closeInventory();
    }
}
