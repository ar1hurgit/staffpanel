package me.ar1hurgit.staffpanel.module;

import java.util.Map;

import me.ar1hurgit.commandframework.framework.core.MessageKey;
import me.ar1hurgit.commandframework.framework.core.MessageResolver;
import me.ar1hurgit.staffpanel.config.StaffPanelConfig;

public final class FrameworkMessageResolver implements MessageResolver {

    private final StaffPanelConfig configuration;

    public FrameworkMessageResolver(StaffPanelConfig configuration) {
        this.configuration = configuration;
    }

    @Override
    public String resolve(MessageKey key, Map<String, String> placeholders) {
        return switch (key) {
            case NO_PERMISSION -> configuration.message("framework.no-permission", placeholders);
            case INVALID_ARGUMENT_COUNT -> configuration.message("framework.invalid-usage", placeholders);
            case INVALID_ARGUMENT_TYPE -> configuration.message("framework.invalid-type", placeholders);
            case INVALID_SENDER -> configuration.message("framework.invalid-sender", placeholders);
            case PLAYER_NOT_FOUND -> configuration.message("framework.player-not-found", placeholders);
            case COOLDOWN_ACTIVE -> configuration.message("framework.cooldown", placeholders);
            case VALUE_OUT_OF_RANGE -> configuration.message("framework.out-of-range", placeholders);
            case UNKNOWN_SUBCOMMAND -> configuration.message("framework.unknown-subcommand", placeholders);
            case COMMAND_FAILED -> configuration.message("framework.command-failed", placeholders);
            case HELP_HEADER -> configuration.message("framework.help-header", placeholders);
            case HELP_ENTRY -> configuration.message("framework.help-entry", placeholders);
            case HELP_EMPTY -> configuration.message("framework.help-empty", placeholders);
        };
    }
}
