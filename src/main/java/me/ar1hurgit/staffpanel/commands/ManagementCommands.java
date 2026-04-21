package me.ar1hurgit.staffpanel.commands;

import me.ar1hurgit.commandframework.framework.annotation.Command;
import me.ar1hurgit.commandframework.framework.annotation.Cooldown;
import me.ar1hurgit.commandframework.framework.annotation.Description;
import me.ar1hurgit.commandframework.framework.annotation.Execute;
import me.ar1hurgit.commandframework.framework.annotation.Optional;
import me.ar1hurgit.commandframework.framework.annotation.Permission;
import me.ar1hurgit.commandframework.framework.annotation.Range;
import me.ar1hurgit.commandframework.framework.annotation.Usage;
import me.ar1hurgit.staffpanel.utils.Permissions;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@Command("reports")
@Permission(Permissions.REPORTS)
@Description("Ouvre la file de reports.")
@Usage("/reports")
final class ReportsCommand extends AbstractStaffCommand {

    @Execute
    public void execute(CommandSender sender) {
        if (sender instanceof Player player) {
            runtime().guiManager().openReports(player);
            return;
        }
        sender.sendMessage("Open reports: " + runtime().reportService().openReports().size());
    }
}

@Command("report")
@Permission(Permissions.REPORT)
@Description("Reporte un joueur en ligne.")
@Usage("/report <player> <reason>")
@Cooldown(20)
final class ReportCommand extends AbstractStaffCommand {

    @Execute
    public void execute(Player sender, Player target, String reason) {
        if (sender.getUniqueId().equals(target.getUniqueId())) {
            configuration().send(sender, "generic.target-self");
            return;
        }
        runtime().reportService().create(sender, target, reason);
        configuration().send(sender, "reports.created", java.util.Map.of("player", target.getName()));
    }
}

@Command("history")
@Permission(Permissions.HISTORY)
@Description("Affiche l'historique d'un joueur.")
@Usage("/history <player>")
final class HistoryCommand extends AbstractStaffCommand {

    @Execute
    public void execute(CommandSender sender, OfflinePlayer target) {
        runtime().historyService().renderHistory(target).forEach(sender::sendMessage);
    }
}

@Command("notes")
@Permission(Permissions.NOTES)
@Description("Affiche ou ajoute une note sur un joueur.")
@Usage("/notes <player> [note]")
final class NotesCommand extends AbstractStaffCommand {

    @Execute
    public void execute(CommandSender sender, OfflinePlayer target, @Optional String note) {
        if (note != null && !note.isBlank()) {
            runtime().noteService().addNote(sender, target, note);
            configuration().send(sender, "generic.state-updated");
            return;
        }

        var notes = runtime().noteService().notes(target.getUniqueId());
        if (notes.isEmpty()) {
            configuration().send(sender, "generic.no-notes", java.util.Map.of("player", target.getName() == null ? "Unknown" : target.getName()));
            return;
        }

        notes.stream().limit(10).forEach(entry ->
            sender.sendMessage(configuration().color("&8- &f" + entry.authorName() + " &7• " + entry.note()))
        );
    }
}

@Command("stafflogs")
@Permission(Permissions.LOGS)
@Description("Affiche les derniers logs staff.")
@Usage("/stafflogs [amount]")
final class StaffLogsCommand extends AbstractStaffCommand {

    @Execute
    public void execute(CommandSender sender, @Optional @Range(min = 1, max = 50) Integer amount) {
        int limit = amount == null ? 15 : amount;
        runtime().staffLogService().recent(limit).forEach(entry ->
            sender.sendMessage(configuration().color(
                "&8- &f" + entry.actorName() + " &7» &6" + entry.action() + " &8| &7" + entry.details()
            ))
        );
    }
}
