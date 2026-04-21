package me.ar1hurgit.staffpanel.service;

import java.util.Map;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.utils.Permissions;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class AlertService {

    private final JavaPlugin plugin;
    private final StaffPanelConfig configuration;

    public AlertService(JavaPlugin plugin, StaffPanelConfig configuration) {
        this.plugin = plugin;
        this.configuration = configuration;
    }

    public void notifyStaff(String permission, String messageKey, Map<String, String> placeholders, String soundKey) {
        plugin.getServer().getOnlinePlayers().stream()
            .filter(player -> player.hasPermission(permission))
            .forEach(player -> {
                configuration.send(player, messageKey, placeholders);
                if (soundKey != null) {
                    configuration.play(player, soundKey);
                }
            });
    }

    public void notifySuspectJoin(Player player, boolean firstJoin, boolean activePunishment) {
        if (!configuration.notifyFirstJoin() && !configuration.notifyActivePunishments()) {
            return;
        }
        notifyStaff(
            Permissions.ALERTS,
            "alerts.suspect-join",
            Map.of(
                "player", player.getName(),
                "firstJoin", firstJoin ? "Oui" : "Non",
                "activePunishment", activePunishment ? "Oui" : "Non"
            ),
            "alert"
        );
    }

    public void notifyAutomod(String details) {
        if (!configuration.broadcastAutomodLogs()) {
            return;
        }
        notifyStaff(Permissions.ALERTS, "alerts.automod", Map.of("details", details), "alert");
    }
}
