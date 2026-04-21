package me.ar1hurgit.staffpanel.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.model.ChatControlMode;
import me.ar1hurgit.staffpanel.utils.Permissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class ChatControlService {

    private final JavaPlugin plugin;
    private final StaffPanelConfig configuration;
    private final StaffProfileService profileService;
    private final StaffLogService staffLogService;
    private final Map<UUID, Instant> lastMessages = new ConcurrentHashMap<>();
    private volatile ChatControlMode mode = ChatControlMode.NORMAL;
    private volatile int slowModeSeconds = 5;

    public ChatControlService(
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

    public boolean toggleStaffChat(Player player) {
        boolean enabled = !profileService.isStaffChatEnabled(player.getUniqueId());
        profileService.setStaffChat(player.getUniqueId(), player.getName(), enabled);
        configuration.send(player, enabled ? "staffchat.enabled" : "staffchat.disabled");
        return enabled;
    }

    public String validateChat(Player player) {
        if (player.hasPermission(Permissions.CHAT_BYPASS)) {
            return null;
        }

        if (mode == ChatControlMode.LOCKED) {
            return configuration.message("generic.no-permission");
        }

        if (mode == ChatControlMode.SLOWMODE) {
            Instant last = lastMessages.get(player.getUniqueId());
            if (last != null) {
                Duration elapsed = Duration.between(last, Instant.now());
                long remaining = slowModeSeconds - elapsed.toSeconds();
                if (remaining > 0) {
                    return configuration.message("framework.cooldown", Map.of("seconds", String.valueOf(remaining), "command", "chat"));
                }
            }
        }
        lastMessages.put(player.getUniqueId(), Instant.now());
        return null;
    }

    public boolean isStaffChatEnabled(UUID playerId) {
        return profileService.isStaffChatEnabled(playerId);
    }

    public ChatControlMode mode() {
        return mode;
    }

    public int slowModeSeconds() {
        return slowModeSeconds;
    }

    public void setLocked(CommandSender actor, boolean locked) {
        mode = locked ? ChatControlMode.LOCKED : ChatControlMode.NORMAL;
        staffLogService.log(actor, locked ? "CHAT_LOCK" : "CHAT_UNLOCK", null, "Mode chat: " + mode);
    }

    public void setSlowMode(CommandSender actor, int seconds) {
        this.mode = ChatControlMode.SLOWMODE;
        this.slowModeSeconds = seconds;
        staffLogService.log(actor, "CHAT_SLOWMODE", null, "Slowmode: " + seconds + "s");
    }

    public void reset(CommandSender actor) {
        this.mode = ChatControlMode.NORMAL;
        staffLogService.log(actor, "CHAT_RESET", null, "Chat normal");
    }

    public void clearChat(CommandSender actor) {
        plugin.getServer().getOnlinePlayers().forEach(player -> {
            for (int index = 0; index < 80; index++) {
                player.sendMessage(" ");
            }
            player.sendMessage(configuration.message("generic.state-updated"));
        });
        staffLogService.log(actor, "CHAT_CLEAR", null, "Chat vidé");
    }
}
