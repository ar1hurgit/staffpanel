package me.ar1hurgit.staffpanel.listeners;

import me.ar1hurgit.staffpanel.service.AlertService;
import me.ar1hurgit.staffpanel.service.FreezeService;
import me.ar1hurgit.staffpanel.service.SanctionService;
import me.ar1hurgit.staffpanel.service.StaffModeService;
import me.ar1hurgit.staffpanel.service.StaffProfileService;
import me.ar1hurgit.staffpanel.service.VanishService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerSessionListener implements Listener {

    private final VanishService vanishService;
    private final StaffModeService staffModeService;
    private final FreezeService freezeService;
    private final StaffProfileService profileService;
    private final SanctionService sanctionService;
    private final AlertService alertService;

    public PlayerSessionListener(
        VanishService vanishService,
        StaffModeService staffModeService,
        FreezeService freezeService,
        StaffProfileService profileService,
        SanctionService sanctionService,
        AlertService alertService
    ) {
        this.vanishService = vanishService;
        this.staffModeService = staffModeService;
        this.freezeService = freezeService;
        this.profileService = profileService;
        this.sanctionService = sanctionService;
        this.alertService = alertService;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        profileService.touch(player);
        vanishService.restoreOnJoin(player);
        if (vanishService.isVanished(player.getUniqueId())) {
            event.joinMessage(null);
        }

        boolean firstJoin = !player.hasPlayedBefore();
        boolean activePunishment = sanctionService.hasActivePunishment(player.getUniqueId());
        if (firstJoin || activePunishment) {
            alertService.notifySuspectJoin(player, firstJoin, activePunishment);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (vanishService.isVanished(player.getUniqueId())) {
            event.quitMessage(null);
        }
        if (staffModeService.isInStaffMode(player.getUniqueId())) {
            staffModeService.disable(player, true);
        }
        freezeService.handleQuit(player);
    }
}
