package me.ar1hurgit.staffpanel.service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.manager.StaffItemManager;
import me.ar1hurgit.staffpanel.model.PlayerInventorySnapshot;
import me.ar1hurgit.staffpanel.model.StaffToolType;
import org.bukkit.entity.Player;

public final class StaffModeService {

    private final StaffPanelConfig configuration;
    private final StaffProfileService profileService;
    private final VanishService vanishService;
    private final StaffLogService staffLogService;
    private final StaffItemManager itemManager;
    private final Map<UUID, PlayerInventorySnapshot> inventorySnapshots = new ConcurrentHashMap<>();
    private final Map<UUID, Boolean> previousVanishStates = new ConcurrentHashMap<>();

    public StaffModeService(
        StaffPanelConfig configuration,
        StaffProfileService profileService,
        VanishService vanishService,
        StaffLogService staffLogService,
        StaffItemManager itemManager
    ) {
        this.configuration = configuration;
        this.profileService = profileService;
        this.vanishService = vanishService;
        this.staffLogService = staffLogService;
        this.itemManager = itemManager;
    }

    public boolean toggle(Player player) {
        if (isInStaffMode(player.getUniqueId())) {
            disable(player, true);
            return false;
        }
        enable(player);
        return true;
    }

    public void enable(Player player) {
        inventorySnapshots.put(player.getUniqueId(), PlayerInventorySnapshot.capture(player));
        previousVanishStates.put(player.getUniqueId(), vanishService.isVanished(player.getUniqueId()));
        profileService.setStaffMode(player.getUniqueId(), player.getName(), true);
        player.getInventory().clear();
        player.getInventory().setItem(0, itemManager.createTool(StaffToolType.TRACKER));
        player.getInventory().setItem(1, itemManager.createTool(StaffToolType.FREEZE));
        player.getInventory().setItem(2, itemManager.createTool(StaffToolType.INSPECT));
        player.getInventory().setItem(3, itemManager.createTool(StaffToolType.RANDOM_TP));
        player.getInventory().setItem(4, itemManager.createTool(StaffToolType.REPORTS));
        player.getInventory().setItem(8, itemManager.createTool(StaffToolType.EXIT));
        player.updateInventory();
        vanishService.setVanished(player, true, false);
        configuration.send(player, "panel.staffmode-enabled");
        configuration.play(player, "toggle-on");
        staffLogService.log(player, "STAFFMODE_ON", player, "Staff mode activé");
    }

    public void disable(Player player, boolean restoreInventory) {
        profileService.setStaffMode(player.getUniqueId(), player.getName(), false);
        if (restoreInventory) {
            PlayerInventorySnapshot snapshot = inventorySnapshots.remove(player.getUniqueId());
            if (snapshot != null) {
                snapshot.restore(player);
            }
        } else {
            inventorySnapshots.remove(player.getUniqueId());
        }

        boolean previousVanish = previousVanishStates.getOrDefault(player.getUniqueId(), false);
        previousVanishStates.remove(player.getUniqueId());
        vanishService.setVanished(player, previousVanish, false);
        configuration.send(player, "panel.staffmode-disabled");
        configuration.play(player, "toggle-off");
        staffLogService.log(player, "STAFFMODE_OFF", player, "Staff mode désactivé");
    }

    public boolean isInStaffMode(UUID playerId) {
        return profileService.isStaffMode(playerId);
    }
}
