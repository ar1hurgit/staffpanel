package me.ar1hurgit.staffpanel.listeners;

import me.ar1hurgit.staffpanel.gui.GuiManager;
import me.ar1hurgit.staffpanel.manager.StaffItemManager;
import me.ar1hurgit.staffpanel.model.StaffToolType;
import me.ar1hurgit.staffpanel.service.CpsMonitorService;
import me.ar1hurgit.staffpanel.service.FreezeService;
import me.ar1hurgit.staffpanel.service.InspectionService;
import me.ar1hurgit.staffpanel.service.StaffModeService;
import me.ar1hurgit.staffpanel.service.TeleportService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public final class StaffToolListener implements Listener {

    private final GuiManager guiManager;
    private final InspectionService inspectionService;
    private final StaffItemManager itemManager;
    private final FreezeService freezeService;
    private final TeleportService teleportService;
    private final CpsMonitorService cpsMonitorService;
    private final StaffModeService staffModeService;

    public StaffToolListener(
        GuiManager guiManager,
        InspectionService inspectionService,
        StaffItemManager itemManager,
        FreezeService freezeService,
        TeleportService teleportService,
        CpsMonitorService cpsMonitorService,
        StaffModeService staffModeService
    ) {
        this.guiManager = guiManager;
        this.inspectionService = inspectionService;
        this.itemManager = itemManager;
        this.freezeService = freezeService;
        this.teleportService = teleportService;
        this.cpsMonitorService = cpsMonitorService;
        this.staffModeService = staffModeService;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getItem() == null) {
            return;
        }

        StaffToolType type = itemManager.identify(event.getItem());
        if (type == null) {
            return;
        }

        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        event.setCancelled(true);

        switch (type) {
            case TRACKER -> {
                Player target = teleportService.randomTarget(player);
                if (target != null) {
                    player.setCompassTarget(target.getLocation());
                }
            }
            case RANDOM_TP -> teleportService.randomTeleport(player);
            case REPORTS -> guiManager.openReports(player);
            case EXIT -> staffModeService.disable(player, true);
            default -> {
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteractEntity(PlayerInteractAtEntityEvent event) {
        if (!(event.getRightClicked() instanceof Player target)) {
            return;
        }
        if (event.getPlayer().getInventory().getItemInMainHand() == null) {
            return;
        }

        StaffToolType type = itemManager.identify(event.getPlayer().getInventory().getItemInMainHand());
        if (type == null) {
            return;
        }

        event.setCancelled(true);

        switch (type) {
            case FREEZE -> {
                if (freezeService.isFrozen(target.getUniqueId())) {
                    freezeService.unfreeze(target, event.getPlayer());
                } else {
                    freezeService.freeze(target, event.getPlayer(), "Freeze via outil staff");
                }
            }
            case INSPECT -> guiManager.openPlayerInfo(event.getPlayer(), target);
            case TRACKER -> event.getPlayer().setCompassTarget(target.getLocation());
            default -> {
            }
        }
    }
}
