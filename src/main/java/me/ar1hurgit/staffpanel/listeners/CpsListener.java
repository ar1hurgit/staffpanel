package me.ar1hurgit.staffpanel.listeners;

import me.ar1hurgit.staffpanel.service.CpsMonitorService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class CpsListener implements Listener {

    private final CpsMonitorService cpsMonitorService;

    public CpsListener(CpsMonitorService cpsMonitorService) {
        this.cpsMonitorService = cpsMonitorService;
    }

    @EventHandler(ignoreCancelled = true)
    public void onAnimation(PlayerAnimationEvent event) {
        cpsMonitorService.recordLeftClick(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            cpsMonitorService.recordRightClick(event.getPlayer());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        cpsMonitorService.clearPlayer(event.getPlayer().getUniqueId());
    }
}
