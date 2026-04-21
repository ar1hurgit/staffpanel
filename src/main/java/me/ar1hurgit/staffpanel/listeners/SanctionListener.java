package me.ar1hurgit.staffpanel.listeners;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.service.SanctionService;
import me.ar1hurgit.staffpanel.utils.Text;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

public final class SanctionListener implements Listener {

    private final StaffPanelConfig configuration;
    private final SanctionService sanctionService;

    public SanctionListener(StaffPanelConfig configuration, SanctionService sanctionService) {
        this.configuration = configuration;
        this.sanctionService = sanctionService;
    }

    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        sanctionService.activeBan(event.getUniqueId()).ifPresent(record ->
            event.disallow(
                AsyncPlayerPreLoginEvent.Result.KICK_BANNED,
                configuration.banScreen(record.reason(), Text.prettyDuration(record.remainingDuration()))
            )
        );
    }
}
