package me.ar1hurgit.staffpanel.manager;

import java.util.List;

import me.ar1hurgit.staffpanel.model.StaffToolType;
import me.ar1hurgit.staffpanel.utils.ItemFactory;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class StaffItemManager {

    private final NamespacedKey toolKey;

    public StaffItemManager(JavaPlugin plugin) {
        this.toolKey = new NamespacedKey(plugin, "staff_tool");
    }

    public ItemStack createTool(StaffToolType type) {
        ItemStack item = ItemFactory.item(type.material(), type.displayName(), List.of(type.description()));
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(toolKey, PersistentDataType.STRING, type.key());
        item.setItemMeta(meta);
        return item;
    }

    public StaffToolType identify(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        String key = item.getItemMeta().getPersistentDataContainer().get(toolKey, PersistentDataType.STRING);
        if (key == null) {
            return null;
        }
        for (StaffToolType value : StaffToolType.values()) {
            if (value.key().equalsIgnoreCase(key)) {
                return value;
            }
        }
        return null;
    }
}
