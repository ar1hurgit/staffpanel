package me.ar1hurgit.staffpanel.commands;

import me.ar1hurgit.commandframework.framework.annotation.Alias;
import me.ar1hurgit.commandframework.framework.annotation.Command;
import me.ar1hurgit.commandframework.framework.annotation.Cooldown;
import me.ar1hurgit.commandframework.framework.annotation.Description;
import me.ar1hurgit.commandframework.framework.annotation.Execute;
import me.ar1hurgit.commandframework.framework.annotation.Permission;
import me.ar1hurgit.commandframework.framework.annotation.Suggest;
import me.ar1hurgit.commandframework.framework.annotation.Usage;
import me.ar1hurgit.staffpanel.utils.Permissions;
import me.ar1hurgit.staffpanel.utils.TimeParser;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@Command("ban")
@Alias({"sban"})
@Permission(Permissions.BAN)
@Description("Ban un joueur définitivement.")
@Usage("/ban <player> <reason>")
final class BanCommand extends AbstractStaffCommand {

    @Execute
    public void execute(CommandSender sender, OfflinePlayer target, String reason) {
        runtime().sanctionService().ban(sender, target, reason);
    }
}

@Command("tempban")
@Permission(Permissions.TEMPBAN)
@Description("Ban temporairement un joueur.")
@Usage("/tempban <player> <time> <reason>")
final class TempBanCommand extends AbstractStaffCommand {

    @Execute
    public void execute(CommandSender sender, OfflinePlayer target, @Suggest({"30m", "1h", "1d", "7d"}) String duration, String reason) {
        runtime().sanctionService().tempBan(sender, target, TimeParser.parseDuration(duration), reason);
    }
}

@Command("mute")
@Permission(Permissions.MUTE)
@Description("Mute un joueur pendant une durée définie.")
@Usage("/mute <player> <time> <reason>")
final class MuteCommand extends AbstractStaffCommand {

    @Execute
    public void execute(CommandSender sender, OfflinePlayer target, @Suggest({"10m", "30m", "1h", "1d"}) String duration, String reason) {
        runtime().sanctionService().mute(sender, target, TimeParser.parseDuration(duration), reason);
    }
}

@Command("kick")
@Permission(Permissions.KICK)
@Description("Kick un joueur en ligne.")
@Usage("/kick <player> <reason>")
final class KickCommand extends AbstractStaffCommand {

    @Execute
    public void execute(CommandSender sender, Player target, String reason) {
        runtime().sanctionService().kick(sender, target, reason);
    }
}

@Command("warn")
@Permission(Permissions.WARN)
@Description("Ajoute un avertissement à un joueur.")
@Usage("/warn <player> <reason>")
final class WarnCommand extends AbstractStaffCommand {

    @Execute
    public void execute(CommandSender sender, OfflinePlayer target, String reason) {
        runtime().sanctionService().warn(sender, target, reason);
    }
}

@Command("unban")
@Permission(Permissions.UNBAN)
@Description("Retire les bans actifs d'un joueur.")
@Usage("/unban <player>")
final class UnbanCommand extends AbstractStaffCommand {

    @Execute
    public void execute(CommandSender sender, OfflinePlayer target) {
        boolean changed = runtime().sanctionService().unban(sender, target);
        if (changed) {
            configuration().send(sender, "sanctions.unban", java.util.Map.of("player", target.getName() == null ? "Unknown" : target.getName()));
        } else {
            configuration().send(sender, "generic.no-history", java.util.Map.of("player", target.getName() == null ? "Unknown" : target.getName()));
        }
    }
}

@Command("clearwarns")
@Alias({"cw"})
@Permission(Permissions.CLEAR_WARNS)
@Description("Nettoie les warns actifs d'un joueur.")
@Usage("/clearwarns <player>")
final class ClearWarnsCommand extends AbstractStaffCommand {

    @Execute
    public void execute(CommandSender sender, OfflinePlayer target) {
        int cleared = runtime().sanctionService().clearWarns(sender, target);
        if (cleared > 0) {
            configuration().send(sender, "sanctions.clearwarns", java.util.Map.of("player", target.getName() == null ? "Unknown" : target.getName()));
        } else {
            configuration().send(sender, "generic.no-history", java.util.Map.of("player", target.getName() == null ? "Unknown" : target.getName()));
        }
    }
}
