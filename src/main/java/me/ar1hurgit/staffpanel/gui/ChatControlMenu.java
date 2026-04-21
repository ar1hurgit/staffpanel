package me.ar1hurgit.staffpanel.gui;

import java.util.List;
import java.util.Map;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.service.ChatControlService;
import me.ar1hurgit.staffpanel.utils.ItemFactory;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

public final class ChatControlMenu extends BaseMenu {

    private final StaffPanelConfig configuration;
    private final ChatControlService chatControlService;

    public ChatControlMenu(StaffPanelConfig configuration, ChatControlService chatControlService) {
        super(27, configuration.guiTitle("chat-control-title", Map.of()));
        this.configuration = configuration;
        this.chatControlService = chatControlService;
        build();
    }

    private void build() {
        setItem(10, ItemFactory.item(Material.LIME_CONCRETE, "&aChat normal", List.of("&7Repasse le chat en mode normal.")));
        setItem(11, ItemFactory.item(Material.RED_CONCRETE, "&cLock chat", List.of("&7Bloque le chat pour les joueurs.")));
        setItem(12, ItemFactory.item(Material.YELLOW_CONCRETE, "&eSlowmode 5s", List.of("&75 secondes entre chaque message.")));
        setItem(13, ItemFactory.item(Material.ORANGE_CONCRETE, "&6Slowmode 10s", List.of("&710 secondes entre chaque message.")));
        setItem(14, ItemFactory.item(Material.BOOK, "&bClear chat", List.of("&7Vide le chat global.")));
        fillBorders();
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        switch (event.getRawSlot()) {
            case 10 -> chatControlService.reset(player);
            case 11 -> chatControlService.setLocked(player, true);
            case 12 -> chatControlService.setSlowMode(player, 5);
            case 13 -> chatControlService.setSlowMode(player, 10);
            case 14 -> chatControlService.clearChat(player);
            default -> {
                return;
            }
        }
        configuration.send(player, "generic.state-updated");
        player.closeInventory();
    }
}
