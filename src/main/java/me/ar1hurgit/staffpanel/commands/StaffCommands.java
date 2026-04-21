package me.ar1hurgit.staffpanel.commands;

import java.util.Map;

import me.ar1hurgit.commandframework.framework.annotation.Alias;
import me.ar1hurgit.commandframework.framework.annotation.Command;
import me.ar1hurgit.commandframework.framework.annotation.Cooldown;
import me.ar1hurgit.commandframework.framework.annotation.Description;
import me.ar1hurgit.commandframework.framework.annotation.Execute;
import me.ar1hurgit.commandframework.framework.annotation.Permission;
import me.ar1hurgit.commandframework.framework.annotation.Usage;
import me.ar1hurgit.staffpanel.utils.Permissions;
import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@Command("staffpanel")
@Alias({"sp"})
@Permission(Permissions.STAFF_PANEL_USE)
@Description("Ouvre le panel staff principal.")
@Usage("/staffpanel")
@Cooldown(1)
final class StaffPanelCommand extends AbstractStaffCommand {

    @Execute
    public void execute(Player player) {
        runtime().guiManager().openStaffPanel(player);
    }
}

@Command("vanish")
@Alias({"v"})
@Permission(Permissions.VANISH)
@Description("Active ou désactive le vanish.")
@Usage("/vanish")
final class VanishCommand extends AbstractStaffCommand {

    @Execute
    public void execute(Player player) {
        runtime().vanishService().toggle(player);
    }
}

@Command("staffmode")
@Alias({"sm"})
@Permission(Permissions.STAFF_MODE)
@Description("Equipe le mode staff avec les outils dédiés.")
@Usage("/staffmode")
final class StaffModeCommand extends AbstractStaffCommand {

    @Execute
    public void execute(Player player) {
        runtime().staffModeService().toggle(player);
    }
}

@Command("freeze")
@Permission(Permissions.FREEZE)
@Description("Freeze un joueur.")
@Usage("/freeze <player>")
final class FreezeCommand extends AbstractStaffCommand {

    @Execute
    public void execute(CommandSender sender, Player target) {
        runtime().freezeService().freeze(target, sender, "Freeze via commande staff");
    }
}

@Command("unfreeze")
@Permission(Permissions.FREEZE)
@Description("Retire le freeze d'un joueur.")
@Usage("/unfreeze <player>")
final class UnfreezeCommand extends AbstractStaffCommand {

    @Execute
    public void execute(CommandSender sender, Player target) {
        runtime().freezeService().unfreeze(target, sender);
    }
}

@Command("invsee")
@Permission(Permissions.INVSEE)
@Description("Inspecte l'inventaire d'un joueur.")
@Usage("/invsee <player>")
final class InvseeCommand extends AbstractStaffCommand {

    @Execute
    public void execute(Player sender, Player target) {
        runtime().inspectionService().openInventory(sender, target);
    }
}

@Command("ecsee")
@Permission(Permissions.ECSEE)
@Description("Inspecte l'ender chest d'un joueur.")
@Usage("/ecsee <player>")
final class EcseeCommand extends AbstractStaffCommand {

    @Execute
    public void execute(Player sender, Player target) {
        runtime().inspectionService().openEnderChest(sender, target);
    }
}

@Command("staffchat")
@Alias({"sc"})
@Permission(Permissions.STAFF_CHAT)
@Description("Bascule le mode staff chat.")
@Usage("/staffchat")
final class StaffChatCommand extends AbstractStaffCommand {

    @Execute
    public void execute(Player sender) {
        runtime().chatControlService().toggleStaffChat(sender);
    }
}

@Command("tp")
@Permission(Permissions.TELEPORT)
@Description("Téléporte-toi sur un joueur.")
@Usage("/tp <player>")
final class TpCommand extends AbstractStaffCommand {

    @Execute
    public void execute(Player sender, Player target) {
        runtime().teleportService().teleport(sender, target);
    }
}

@Command("tphere")
@Permission(Permissions.TELEPORT_HERE)
@Description("Téléporte un joueur à toi.")
@Usage("/tphere <player>")
final class TpHereCommand extends AbstractStaffCommand {

    @Execute
    public void execute(Player sender, Player target) {
        runtime().teleportService().teleportHere(sender, target);
    }
}

@Command("randomtp")
@Alias({"rtpstaff"})
@Permission(Permissions.RANDOM_TP)
@Description("Téléporte le staff sur un joueur aléatoire.")
@Usage("/randomtp")
@Cooldown(3)
final class RandomTpCommand extends AbstractStaffCommand {

    @Execute
    public void execute(Player sender) {
        Player target = runtime().teleportService().randomTeleport(sender);
        if (target == null) {
            configuration().send(sender, "generic.not-enough-players");
        }
    }
}

@Command("gmsp")
@Permission(Permissions.GMSP)
@Description("Passe en spectator.")
@Usage("/gmsp")
final class GmspCommand extends AbstractStaffCommand {

    @Execute
    public void execute(Player sender) {
        sender.setGameMode(GameMode.SPECTATOR);
        configuration().send(sender, "generic.state-updated");
    }
}

@Command("gmc")
@Permission(Permissions.GMC)
@Description("Passe en creative.")
@Usage("/gmc")
final class GmcCommand extends AbstractStaffCommand {

    @Execute
    public void execute(Player sender) {
        sender.setGameMode(GameMode.CREATIVE);
        configuration().send(sender, "generic.state-updated");
    }
}

@Command("feed")
@Permission(Permissions.FEED)
@Description("Remplit ta faim.")
@Usage("/feed")
final class FeedCommand extends AbstractStaffCommand {

    @Execute
    public void execute(Player sender) {
        sender.setFoodLevel(20);
        sender.setSaturation(20.0f);
        configuration().send(sender, "generic.state-updated");
    }
}

@Command("heal")
@Permission(Permissions.HEAL)
@Description("Te soigne entièrement.")
@Usage("/heal")
final class HealCommand extends AbstractStaffCommand {

    @Execute
    public void execute(Player sender) {
        sender.setHealth(sender.getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue());
        sender.setFireTicks(0);
        configuration().send(sender, "generic.state-updated");
    }
}
