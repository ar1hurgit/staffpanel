package me.ar1hurgit.staffpanel.service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import org.bukkit.entity.Player;

public final class TeleportService {

    private final StaffPanelConfig configuration;

    public TeleportService(StaffPanelConfig configuration) {
        this.configuration = configuration;
    }

    public void teleport(Player actor, Player target) {
        actor.teleport(target.getLocation());
        configuration.play(actor, "success");
    }

    public void teleportHere(Player actor, Player target) {
        target.teleport(actor.getLocation());
        configuration.play(actor, "success");
    }

    public Player randomTarget(Player actor) {
        List<Player> candidates = actor.getServer().getOnlinePlayers().stream()
            .filter(player -> !player.getUniqueId().equals(actor.getUniqueId()))
            .map(Player.class::cast)
            .toList();
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
    }

    public Player randomTeleport(Player actor) {
        Player target = randomTarget(actor);
        if (target != null) {
            teleport(actor, target);
        }
        return target;
    }
}
