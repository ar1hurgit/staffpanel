package me.ar1hurgit.staffpanel.utils;

import java.time.Duration;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TimeParser {

    private static final Pattern TOKEN_PATTERN = Pattern.compile("(\\d+)([smhdw])", Pattern.CASE_INSENSITIVE);

    private TimeParser() {
    }

    public static Duration parseDuration(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("La durée ne peut pas être vide.");
        }

        String normalized = input.toLowerCase(Locale.ROOT).replace(" ", "");
        if (normalized.equals("perm") || normalized.equals("permanent") || normalized.equals("perma")) {
            return null;
        }

        Matcher matcher = TOKEN_PATTERN.matcher(normalized);
        long totalSeconds = 0L;
        int matchedCharacters = 0;

        while (matcher.find()) {
            matchedCharacters += matcher.group().length();
            long value = Long.parseLong(matcher.group(1));
            String unit = matcher.group(2);
            totalSeconds += switch (unit) {
                case "s" -> value;
                case "m" -> value * 60L;
                case "h" -> value * 3_600L;
                case "d" -> value * 86_400L;
                case "w" -> value * 604_800L;
                default -> 0L;
            };
        }

        if (matchedCharacters != normalized.length() || totalSeconds <= 0L) {
            throw new IllegalArgumentException("Format de durée invalide: " + input);
        }
        return Duration.ofSeconds(totalSeconds);
    }
}
