package me.ar1hurgit.staffpanel.service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.model.FrozenSession;
import me.ar1hurgit.staffpanel.model.SanctionType;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class FreezeService {

    private final JavaPlugin plugin;
    private final StaffPanelConfig configuration;
    private final SanctionService sanctionService;
    private final StaffLogService staffLogService;
    private final Map<UUID, FrozenSession> frozenPlayers = new ConcurrentHashMap<>();
    private BukkitTask reminderTask;

    public FreezeService(
        JavaPlugin plugin,
        StaffPanelConfig configuration,
        SanctionService sanctionService,
        StaffLogService staffLogService
    ) {
        this.plugin = plugin;
        this.configuration = configuration;
        this.sanctionService = sanctionService;
        this.staffLogService = staffLogService;
    }

    public void start() {
        reminderTask = plugin.getServer().getScheduler().runTaskTimer(
            plugin,
            () -> frozenPlayers.keySet().forEach(uuid -> {
                Player player = plugin.getServer().getPlayer(uuid);
                if (player == null) {
                    return;
                }
                configuration.send(player, "freeze.reminder");
                configuration.play(player, "freeze");
            }),
            20L,
            configuration.freezeReminderIntervalSeconds() * 20L
        );
    }

    public void shutdown() {
        if (reminderTask != null) {
            reminderTask.cancel();
        }
    }

    public boolean freeze(Player target, CommandSender actor, String reason) {
        if (isFrozen(target.getUniqueId())) {
            return false;
        }
        frozenPlayers.put(target.getUniqueId(), new FrozenSession(
            target.getUniqueId(),
            target.getName(),
            actor instanceof Player player ? player.getUniqueId() : null,
            actor.getName(),
            reason,
            Instant.now()
        ));
        configuration.send(actor, "freeze.applied", Map.of("player", target.getName()));
        configuration.play(target, "freeze");
        staffLogService.log(actor, "FREEZE", target, reason);
        return true;
    }

    public boolean unfreeze(OfflinePlayer target, CommandSender actor) {
        FrozenSession removed = frozenPlayers.remove(target.getUniqueId());
        if (removed == null) {
            return false;
        }
        configuration.send(actor, "freeze.removed", Map.of("player", removed.targetName()));
        staffLogService.log(actor, "UNFREEZE", target, "Freeze retiré");
        return true;
    }

    public boolean isFrozen(UUID targetId) {
        return frozenPlayers.containsKey(targetId);
    }

    public boolean isAllowedCommand(String command) {
        return configuration.freezeAllowedCommands().stream().anyMatch(command::startsWith);
    }

    public void handleQuit(Player player) {
        FrozenSession session = frozenPlayers.remove(player.getUniqueId());
        if (session == null || !configuration.autoFreezeSanctionEnabled()) {
            return;
        }

        if (configuration.autoFreezeSanctionType() == SanctionType.TEMPBAN) {
            sanctionService.tempBan(
                plugin.getServer().getConsoleSender(),
                player,
                configuration.autoFreezeSanctionDuration(),
                configuration.autoFreezeSanctionReason()
            );
        } else if (configuration.autoFreezeSanctionType() == SanctionType.BAN) {
            sanctionService.ban(plugin.getServer().getConsoleSender(), player, configuration.autoFreezeSanctionReason());
        } else if (configuration.autoFreezeSanctionType() == SanctionType.KICK) {
            Player online = plugin.getServer().getPlayer(player.getUniqueId());
            if (online != null) {
                sanctionService.kick(plugin.getServer().getConsoleSender(), online, configuration.autoFreezeSanctionReason());
            }
        }

        staffLogService.logSystem("FREEZE_LEAVE", player.getName(), player.getUniqueId(), "Déconnexion pendant freeze");
    }
}
