package me.ar1hurgit.staffpanel.gui;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.utils.ItemFactory;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

public final class PlayerSelectorMenu extends BaseMenu {

    private final StaffPanelConfig configuration;
    private final String actionName;
    private final PlayerSelectionAction action;
    private final Map<Integer, UUID> slotToPlayer = new HashMap<>();

    public PlayerSelectorMenu(StaffPanelConfig configuration, String actionName, PlayerSelectionAction action) {
        super(54, configuration.guiTitle("selector-title", Map.of("action", actionName)));
        this.configuration = configuration;
        this.actionName = actionName;
        this.action = action;
        build();
    }

    private void build() {
        List<Player> players = Bukkit.getOnlinePlayers().stream().map(Player.class::cast).limit(45).toList();
        if (players.isEmpty()) {
            setItem(22, ItemFactory.item(Material.BARRIER, "&cAucun joueur", List.of("&7Aucun joueur en ligne à sélectionner.")));
            fillBorders();
            return;
        }

        int slot = 0;
        for (Player player : players) {
            slotToPlayer.put(slot, player.getUniqueId());
            setItem(slot, ItemFactory.head(
                player,
                "&f" + player.getName(),
                List.of(
                    "&7Action: &f" + actionName,
                    "&7Monde: &f" + player.getWorld().getName(),
                    "&7Ping: &f" + player.getPing() + "ms",
                    "&aClique pour sélectionner"
                )
            ));
            slot++;
        }
        fillBorders();
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player viewer)) {
            return;
        }

        UUID targetId = slotToPlayer.get(event.getRawSlot());
        if (targetId == null) {
            return;
        }

        Player target = Bukkit.getPlayer(targetId);
        if (target == null) {
            configuration.send(viewer, "generic.not-enough-players");
            viewer.closeInventory();
            return;
        }

        if (target.getUniqueId().equals(viewer.getUniqueId())) {
            configuration.send(viewer, "generic.target-self");
            return;
        }

        viewer.closeInventory();
        action.accept(viewer, target);
    }
}
