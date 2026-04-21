package me.ar1hurgit.staffpanel.model;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public record PlayerInventorySnapshot(
    ItemStack[] contents,
    ItemStack[] armor,
    ItemStack[] extra,
    int heldSlot,
    GameMode gameMode
) {

    public static PlayerInventorySnapshot capture(Player player) {
        PlayerInventory inventory = player.getInventory();
        return new PlayerInventorySnapshot(
            inventory.getContents().clone(),
            inventory.getArmorContents().clone(),
            inventory.getExtraContents().clone(),
            inventory.getHeldItemSlot(),
            player.getGameMode()
        );
    }

    public void restore(Player player) {
        PlayerInventory inventory = player.getInventory();
        inventory.setContents(contents.clone());
        inventory.setArmorContents(armor.clone());
        inventory.setExtraContents(extra.clone());
        inventory.setHeldItemSlot(heldSlot);
        player.setGameMode(gameMode);
        player.updateInventory();
    }
}
