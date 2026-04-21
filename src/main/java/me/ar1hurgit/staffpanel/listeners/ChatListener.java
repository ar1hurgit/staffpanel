package me.ar1hurgit.staffpanel.listeners;

import io.papermc.paper.event.player.AsyncChatEvent;
import java.util.Map;
import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.service.ChatControlService;
import me.ar1hurgit.staffpanel.service.SanctionService;
import me.ar1hurgit.staffpanel.utils.Permissions;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class ChatListener implements Listener {

    private final JavaPlugin plugin;
    private final StaffPanelConfig configuration;
    private final SanctionService sanctionService;
    private final ChatControlService chatControlService;

    public ChatListener(
        JavaPlugin plugin,
        StaffPanelConfig configuration,
        SanctionService sanctionService,
        ChatControlService chatControlService
    ) {
        this.plugin = plugin;
        this.configuration = configuration;
        this.sanctionService = sanctionService;
        this.chatControlService = chatControlService;
    }

    @EventHandler(ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();

        var mute = sanctionService.activeMute(player.getUniqueId());
        if (mute.isPresent()) {
            event.setCancelled(true);
            plugin.getServer().getScheduler().runTask(plugin, () ->
                player.sendMessage(configuration.muteMessage(mute.get().reason(), me.ar1hurgit.staffpanel.utils.Text.prettyDuration(mute.get().remainingDuration())))
            );
            return;
        }

        String plainMessage = PlainTextComponentSerializer.plainText().serialize(event.originalMessage());

        if (chatControlService.isStaffChatEnabled(player.getUniqueId())) {
            event.setCancelled(true);
            plugin.getServer().getScheduler().runTask(plugin, () ->
                plugin.getServer().getOnlinePlayers().stream()
                    .filter(online -> online.hasPermission(Permissions.STAFF_CHAT))
                    .forEach(online -> online.sendMessage(configuration.message("staffchat.format", Map.of(
                        "player", player.getName(),
                        "message", plainMessage
                    ))))
            );
            return;
        }

        String denial = chatControlService.validateChat(player);
        if (denial != null) {
            event.setCancelled(true);
            plugin.getServer().getScheduler().runTask(plugin, () -> player.sendMessage(denial));
        }
    }
}
