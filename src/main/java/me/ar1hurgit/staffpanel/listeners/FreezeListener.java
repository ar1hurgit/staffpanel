package me.ar1hurgit.staffpanel.listeners;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.service.FreezeService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public final class FreezeListener implements Listener {

    private final StaffPanelConfig configuration;
    private final FreezeService freezeService;

    public FreezeListener(StaffPanelConfig configuration, FreezeService freezeService) {
        this.configuration = configuration;
        this.freezeService = freezeService;
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (!freezeService.isFrozen(event.getPlayer().getUniqueId())) {
            return;
        }
        if (event.getTo() == null) {
            return;
        }
        if (event.getFrom().getBlockX() != event.getTo().getBlockX()
            || event.getFrom().getBlockY() != event.getTo().getBlockY()
            || event.getFrom().getBlockZ() != event.getTo().getBlockZ()) {
            event.setTo(event.getFrom());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        if (!freezeService.isFrozen(event.getPlayer().getUniqueId())) {
            return;
        }
        String command = event.getMessage().toLowerCase();
        if (freezeService.isAllowedCommand(command)) {
            return;
        }
        event.setCancelled(true);
        configuration.send(event.getPlayer(), "freeze.blocked-command");
    }
}
