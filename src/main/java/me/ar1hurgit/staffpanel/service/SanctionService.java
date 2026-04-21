package me.ar1hurgit.staffpanel.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.manager.RuntimeState;
import me.ar1hurgit.staffpanel.model.SanctionRecord;
import me.ar1hurgit.staffpanel.model.SanctionType;
import me.ar1hurgit.staffpanel.storage.StorageCoordinator;
import me.ar1hurgit.staffpanel.utils.Text;
import net.kyori.adventure.text.Component;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class SanctionService {

    private final JavaPlugin plugin;
    private final RuntimeState state;
    private final StorageCoordinator storageCoordinator;
    private final StaffPanelConfig configuration;
    private final StaffLogService staffLogService;
    private final AlertService alertService;

    public SanctionService(
        JavaPlugin plugin,
        RuntimeState state,
        StorageCoordinator storageCoordinator,
        StaffPanelConfig configuration,
        StaffLogService staffLogService,
        AlertService alertService
    ) {
        this.plugin = plugin;
        this.state = state;
        this.storageCoordinator = storageCoordinator;
        this.configuration = configuration;
        this.staffLogService = staffLogService;
        this.alertService = alertService;
    }

    public SanctionRecord ban(CommandSender actor, OfflinePlayer target, String reason) {
        return createSanction(actor, target, SanctionType.BAN, null, reason);
    }

    public SanctionRecord tempBan(CommandSender actor, OfflinePlayer target, Duration duration, String reason) {
        return createSanction(actor, target, SanctionType.TEMPBAN, duration, reason);
    }

    public SanctionRecord mute(CommandSender actor, OfflinePlayer target, Duration duration, String reason) {
        return createSanction(actor, target, SanctionType.MUTE, duration, reason);
    }

    public SanctionRecord warn(CommandSender actor, OfflinePlayer target, String reason) {
        return createSanction(actor, target, SanctionType.WARN, null, reason);
    }

    public SanctionRecord kick(CommandSender actor, Player target, String reason) {
        SanctionRecord record = createSanction(actor, target, SanctionType.KICK, null, reason);
        target.kick(Component.text(configuration.message("sanctions.kick", Map.of("player", target.getName(), "reason", reason))));
        return record;
    }

    public boolean unban(CommandSender actor, OfflinePlayer target) {
        boolean changed = false;
        for (SanctionRecord record : state.sanctions().values()) {
            if (record.targetId() != null && record.targetId().equals(target.getUniqueId())
                && (record.type() == SanctionType.BAN || record.type() == SanctionType.TEMPBAN)
                && record.isCurrentlyActive()) {
                state.sanctions().put(record.id(), record.deactivate(actor.getName()));
                changed = true;
            }
        }
        if (changed) {
            if (target.getName() != null) {
                Bukkit.getBanList(BanList.Type.NAME).pardon(target.getName());
            }
            storageCoordinator.saveAsync(state.snapshot());
            staffLogService.log(actor, "UNBAN", target, "Unban manuel");
        }
        return changed;
    }

    public int clearWarns(CommandSender actor, OfflinePlayer target) {
        int cleared = 0;
        for (SanctionRecord record : state.sanctions().values()) {
            if (record.targetId() != null && record.targetId().equals(target.getUniqueId())
                && record.type() == SanctionType.WARN
                && record.isCurrentlyActive()) {
                state.sanctions().put(record.id(), record.deactivate(actor.getName()));
                cleared++;
            }
        }
        if (cleared > 0) {
            storageCoordinator.saveAsync(state.snapshot());
            staffLogService.log(actor, "CLEAR_WARNS", target, "Warns actifs nettoyés: " + cleared);
        }
        return cleared;
    }

    public List<SanctionRecord> history(UUID targetId) {
        expirePunishments();
        return state.sanctions().values().stream()
            .filter(record -> targetId.equals(record.targetId()))
            .sorted(Comparator.comparing(SanctionRecord::createdAt).reversed())
            .toList();
    }

    public Optional<SanctionRecord> activeBan(UUID targetId) {
        expirePunishments();
        return state.sanctions().values().stream()
            .filter(record -> targetId.equals(record.targetId()))
            .filter(record -> record.type() == SanctionType.BAN || record.type() == SanctionType.TEMPBAN)
            .filter(SanctionRecord::isCurrentlyActive)
            .max(Comparator.comparing(SanctionRecord::createdAt));
    }

    public Optional<SanctionRecord> activeMute(UUID targetId) {
        expirePunishments();
        return state.sanctions().values().stream()
            .filter(record -> targetId.equals(record.targetId()))
            .filter(record -> record.type() == SanctionType.MUTE)
            .filter(SanctionRecord::isCurrentlyActive)
            .max(Comparator.comparing(SanctionRecord::createdAt));
    }

    public long warnCount(UUID targetId) {
        expirePunishments();
        return state.sanctions().values().stream()
            .filter(record -> targetId.equals(record.targetId()))
            .filter(record -> record.type() == SanctionType.WARN)
            .filter(SanctionRecord::isCurrentlyActive)
            .count();
    }

    public boolean hasActivePunishment(UUID targetId) {
        return activeBan(targetId).isPresent() || activeMute(targetId).isPresent();
    }

    private SanctionRecord createSanction(CommandSender actor, OfflinePlayer target, SanctionType type, Duration duration, String reason) {
        Instant now = Instant.now();
        Instant expiry = duration == null ? null : now.plus(duration);
        SanctionRecord record = new SanctionRecord(
            UUID.randomUUID().toString(),
            target.getUniqueId(),
            target.getName() == null ? "Unknown" : target.getName(),
            actor instanceof Player player ? player.getUniqueId() : null,
            actor.getName(),
            type,
            reason,
            now,
            expiry,
            true,
            null,
            null
        );

        state.sanctions().put(record.id(), record);
        storageCoordinator.saveAsync(state.snapshot());
        staffLogService.log(actor, type.name(), target, reason);

        Map<String, String> placeholders = Map.of(
            "player", record.targetName(),
            "reason", reason,
            "duration", Text.prettyDuration(duration)
        );

        switch (type) {
            case BAN -> {
                configuration.send(actor, "sanctions.ban", placeholders);
                applyBan(record);
            }
            case TEMPBAN -> {
                configuration.send(actor, "sanctions.tempban", placeholders);
                applyBan(record);
            }
            case MUTE -> configuration.send(actor, "sanctions.mute", placeholders);
            case KICK -> configuration.send(actor, "sanctions.kick", placeholders);
            case WARN -> configuration.send(actor, "sanctions.warn", placeholders);
        }
        return record;
    }

    private void applyBan(SanctionRecord record) {
        if (record.targetName() != null) {
            Bukkit.getBanList(BanList.Type.NAME).addBan(
                record.targetName(),
                configuration.banScreen(record.reason(), Text.prettyDuration(record.remainingDuration())),
                record.expiresAt() == null ? null : java.util.Date.from(record.expiresAt()),
                record.actorName()
            );
        }

        Player onlineTarget = plugin.getServer().getPlayer(record.targetId());
        if (onlineTarget != null) {
            onlineTarget.kick(Component.text(configuration.banScreen(record.reason(), Text.prettyDuration(record.remainingDuration()))));
        }
    }

    private void expirePunishments() {
        boolean changed = false;
        for (SanctionRecord record : state.sanctions().values()) {
            if (record.active() && record.isExpired()) {
                state.sanctions().put(record.id(), record.deactivate("System"));
                changed = true;
            }
        }
        if (changed) {
            storageCoordinator.saveAsync(state.snapshot());
            alertService.notifyAutomod("Expiration automatique de sanctions détectée.");
        }
    }
}
