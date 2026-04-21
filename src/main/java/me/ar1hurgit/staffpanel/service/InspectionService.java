package me.ar1hurgit.staffpanel.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import org.bukkit.OfflinePlayer;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

public final class InspectionService {

    private final StaffPanelConfig configuration;
    private final SanctionService sanctionService;
    private final ReportService reportService;
    private final NoteService noteService;
    private final FreezeService freezeService;
    private final CpsMonitorService cpsMonitorService;

    public InspectionService(
        StaffPanelConfig configuration,
        SanctionService sanctionService,
        ReportService reportService,
        NoteService noteService,
        FreezeService freezeService,
        CpsMonitorService cpsMonitorService
    ) {
        this.configuration = configuration;
        this.sanctionService = sanctionService;
        this.reportService = reportService;
        this.noteService = noteService;
        this.freezeService = freezeService;
        this.cpsMonitorService = cpsMonitorService;
    }

    public void openInventory(Player viewer, Player target) {
        viewer.openInventory(target.getInventory());
        configuration.send(viewer, "inspect.invsee", Map.of("player", target.getName()));
    }

    public void openEnderChest(Player viewer, Player target) {
        viewer.openInventory(target.getEnderChest());
        configuration.send(viewer, "inspect.ecsee", Map.of("player", target.getName()));
    }

    public List<String> playerInfo(Player target) {
        List<String> info = new ArrayList<>();
        info.add("&7Joueur: &f" + target.getName());
        info.add("&7Monde: &f" + target.getWorld().getName());
        info.add("&7Coords: &f" + target.getLocation().getBlockX() + ", " + target.getLocation().getBlockY() + ", " + target.getLocation().getBlockZ());
        info.add("&7Ping: &f" + target.getPing() + "ms");
        info.add("&7Vie: &f" + target.getHealth() + "/" + target.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue());
        info.add("&7Food: &f" + target.getFoodLevel());
        info.add("&7Gamemode: &f" + target.getGameMode().name());
        info.add("&7Freeze: &f" + (freezeService.isFrozen(target.getUniqueId()) ? "Oui" : "Non"));
        info.add("&7Warns actifs: &f" + sanctionService.warnCount(target.getUniqueId()));
        info.add("&7Reports: &f" + reportService.history(target.getUniqueId()).size());
        info.add("&7Notes: &f" + noteService.notes(target.getUniqueId()).size());
        info.add("&7CPS actuel: &f" + cpsMonitorService.snapshot(target.getUniqueId()).totalCurrent());
        return info;
    }

    public List<String> historySummary(OfflinePlayer target) {
        return List.of(
            "&7Warns actifs: &f" + sanctionService.warnCount(target.getUniqueId()),
            "&7Reports: &f" + reportService.history(target.getUniqueId()).size(),
            "&7Notes: &f" + noteService.notes(target.getUniqueId()).size()
        );
    }
}
