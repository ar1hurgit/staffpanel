package me.ar1hurgit.staffpanel.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public final class MenuHolder implements InventoryHolder {

    private final BaseMenu menu;

    public MenuHolder(BaseMenu menu) {
        this.menu = menu;
    }

    public BaseMenu menu() {
        return menu;
    }

    @Override
    public Inventory getInventory() {
        return menu.inventory();
    }
}
