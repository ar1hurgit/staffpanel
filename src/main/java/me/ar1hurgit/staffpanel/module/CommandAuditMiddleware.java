package me.ar1hurgit.staffpanel.module;

import me.ar1hurgit.commandframework.framework.context.CommandContext;
import me.ar1hurgit.commandframework.framework.validation.CommandMiddleware;
import me.ar1hurgit.staffpanel.service.StaffLogService;
import org.bukkit.entity.Player;

public final class CommandAuditMiddleware implements CommandMiddleware {

    private final StaffLogService staffLogService;

    public CommandAuditMiddleware(StaffLogService staffLogService) {
        this.staffLogService = staffLogService;
    }

    @Override
    public void afterExecute(CommandContext context) {
        if (context.sender() instanceof Player player) {
            staffLogService.log(player, "COMMAND", player, "/" + context.definition().commandKey());
        } else {
            staffLogService.logSystem("COMMAND", context.sender().getName(), null, "/" + context.definition().commandKey());
        }
    }
}
