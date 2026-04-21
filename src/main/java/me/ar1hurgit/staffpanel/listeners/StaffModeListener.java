package me.ar1hurgit.staffpanel.listeners;

import me.ar1hurgit.staffpanel.service.StaffModeService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerDropItemEvent;

public final class StaffModeListener implements Listener {

    private final StaffModeService staffModeService;

    public StaffModeListener(StaffModeService staffModeService) {
        this.staffModeService = staffModeService;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (staffModeService.isInStaffMode(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player && staffModeService.isInStaffMode(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }
}
