package me.ar1hurgit.staffpanel.utils;

import java.time.Duration;
import java.util.Map;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;

public final class Text {

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.legacyAmpersand();

    private Text() {
    }

    public static String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input == null ? "" : input);
    }

    public static Component component(String input) {
        return SERIALIZER.deserialize(input == null ? "" : input);
    }

    public static String replace(String template, Map<String, String> placeholders) {
        String result = template == null ? "" : template;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            result = result.replace("{" + entry.getKey() + "}", entry.getValue() == null ? "" : entry.getValue());
        }
        return result;
    }

    public static String prettyDuration(Duration duration) {
        if (duration == null) {
            return "Permanent";
        }
        long seconds = Math.max(1L, duration.toSeconds());
        long days = seconds / 86_400;
        long hours = (seconds % 86_400) / 3_600;
        long minutes = (seconds % 3_600) / 60;
        long remainingSeconds = seconds % 60;

        StringBuilder builder = new StringBuilder();
        append(builder, days, "j");
        append(builder, hours, "h");
        append(builder, minutes, "m");
        append(builder, remainingSeconds, "s");
        return builder.isEmpty() ? "0s" : builder.toString().trim();
    }

    private static void append(StringBuilder builder, long value, String suffix) {
        if (value > 0) {
            builder.append(value).append(suffix).append(' ');
        }
    }
}
