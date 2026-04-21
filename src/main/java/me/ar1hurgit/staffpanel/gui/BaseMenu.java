package me.ar1hurgit.staffpanel.gui;

import me.ar1hurgit.staffpanel.utils.ItemFactory;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public abstract class BaseMenu {

    private final Inventory inventory;

    protected BaseMenu(int size, String title) {
        this.inventory = Bukkit.createInventory(new MenuHolder(this), size, title);
    }

    public Inventory inventory() {
        return inventory;
    }

    public void open(Player player) {
        player.openInventory(inventory);
    }

    protected void setItem(int slot, ItemStack itemStack) {
        inventory.setItem(slot, itemStack);
    }

    protected void fillBorders() {
        ItemStack filler = ItemFactory.item(Material.GRAY_STAINED_GLASS_PANE, "&7", java.util.List.of("&8StaffPanel"));
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            if (inventory.getItem(slot) == null) {
                inventory.setItem(slot, filler);
            }
        }
    }

    public abstract void handleClick(InventoryClickEvent event);

    public void handleClose(InventoryCloseEvent event) {
    }
}
