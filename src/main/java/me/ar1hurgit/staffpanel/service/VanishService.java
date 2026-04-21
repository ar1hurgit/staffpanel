package me.ar1hurgit.staffpanel.service;

import java.util.UUID;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.utils.Permissions;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class VanishService {

    private final JavaPlugin plugin;
    private final StaffPanelConfig configuration;
    private final StaffProfileService profileService;
    private final StaffLogService staffLogService;

    public VanishService(
        JavaPlugin plugin,
        StaffPanelConfig configuration,
        StaffProfileService profileService,
        StaffLogService staffLogService
    ) {
        this.plugin = plugin;
        this.configuration = configuration;
        this.profileService = profileService;
        this.staffLogService = staffLogService;
    }

    public boolean toggle(Player player) {
        boolean vanished = !profileService.isVanished(player.getUniqueId());
        setVanished(player, vanished, true);
        return vanished;
    }

    public void restoreOnJoin(Player player) {
        profileService.touch(player);
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            applyVisibilityFor(player);
            if (isVanished(player.getUniqueId())) {
                setVanished(player, true, false);
            }
        });
    }

    public void setVanished(Player player, boolean vanished, boolean announce) {
        profileService.setVanished(player.getUniqueId(), player.getName(), vanished);
        if (vanished) {
            plugin.getServer().getOnlinePlayers().forEach(online -> {
                if (!online.getUniqueId().equals(player.getUniqueId()) && !online.hasPermission(Permissions.SEE_VANISH)) {
                    online.hidePlayer(plugin, player);
                }
            });
            if (announce) {
                configuration.send(player, "panel.vanish-enabled");
                configuration.play(player, "toggle-on");
                staffLogService.log(player, "VANISH_ON", player, "Vanish activé");
            }
            return;
        }

        plugin.getServer().getOnlinePlayers().forEach(online -> online.showPlayer(plugin, player));
        applyVisibilityFor(player);
        if (announce) {
            configuration.send(player, "panel.vanish-disabled");
            configuration.play(player, "toggle-off");
            staffLogService.log(player, "VANISH_OFF", player, "Vanish désactivé");
        }
    }

    public void applyVisibilityFor(Player viewer) {
        plugin.getServer().getOnlinePlayers().forEach(online -> {
            if (online.getUniqueId().equals(viewer.getUniqueId())) {
                return;
            }
            if (isVanished(online.getUniqueId()) && !viewer.hasPermission(Permissions.SEE_VANISH)) {
                viewer.hidePlayer(plugin, online);
            } else {
                viewer.showPlayer(plugin, online);
            }
        });
    }

    public boolean isVanished(UUID playerId) {
        return profileService.isVanished(playerId);
    }
}
