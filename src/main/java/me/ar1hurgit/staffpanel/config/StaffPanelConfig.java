package me.ar1hurgit.staffpanel.config;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import me.ar1hurgit.staffpanel.model.SanctionType;
import me.ar1hurgit.staffpanel.model.StorageMode;
import me.ar1hurgit.staffpanel.utils.Text;
import me.ar1hurgit.staffpanel.utils.TimeParser;
import net.kyori.adventure.text.Component;
import org.bukkit.SoundCategory;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class StaffPanelConfig {

    private final JavaPlugin plugin;
    private FileConfiguration config;

    public StaffPanelConfig(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        plugin.reloadConfig();
        config = plugin.getConfig();
    }

    public FileConfiguration raw() {
        return config;
    }

    public StorageMode storageMode() {
        return StorageMode.valueOf(config.getString("database.mode", "YAML").toUpperCase(Locale.ROOT));
    }

    public String sqliteFileName() {
        return config.getString("database.sqlite-file", "staffpanel.db");
    }

    public String guiTitle(String key, Map<String, String> placeholders) {
        return color(resolve("gui." + key, placeholders));
    }

    public String message(String key) {
        return message(key, Map.of());
    }

    public String message(String key, Map<String, String> placeholders) {
        return color(resolve("messages." + key, placeholders));
    }

    public Component component(String key, Map<String, String> placeholders) {
        return Text.component(resolve("messages." + key, placeholders));
    }

    public void send(CommandSender sender, String key) {
        send(sender, key, Map.of());
    }

    public void send(CommandSender sender, String key, Map<String, String> placeholders) {
        sender.sendMessage(message(key, placeholders));
    }

    public void actionBar(Player player, String key, Map<String, String> placeholders) {
        player.sendActionBar(component(key, placeholders));
    }

    public void play(Player player, String soundKey) {
        org.bukkit.Sound bukkitSound = org.bukkit.Sound.valueOf(config.getString("sounds." + soundKey, "ENTITY_PLAYER_LEVELUP"));
        player.playSound(player.getLocation(), bukkitSound, SoundCategory.MASTER, 1.0f, 1.0f);
    }

    public int freezeReminderIntervalSeconds() {
        return Math.max(1, config.getInt("freeze.reminder-interval-seconds", 3));
    }

    public List<String> freezeAllowedCommands() {
        return config.getStringList("freeze.allowed-commands");
    }

    public boolean autoFreezeSanctionEnabled() {
        return config.getBoolean("freeze.auto-sanction.enabled", true);
    }

    public SanctionType autoFreezeSanctionType() {
        return SanctionType.valueOf(config.getString("freeze.auto-sanction.type", "TEMPBAN").toUpperCase(Locale.ROOT));
    }

    public Duration autoFreezeSanctionDuration() {
        return TimeParser.parseDuration(config.getString("freeze.auto-sanction.duration", "7d"));
    }

    public String autoFreezeSanctionReason() {
        return config.getString("freeze.auto-sanction.reason", "Déconnexion pendant un freeze staff");
    }

    public String quickMuteDuration() {
        return config.getString("sanctions.quick-mute-duration", "30m");
    }

    public String quickTempbanDuration() {
        return config.getString("sanctions.quick-tempban-duration", "1d");
    }

    public int maxStaffLogs() {
        return Math.max(50, config.getInt("sanctions.max-staff-logs", 500));
    }

    public String banScreen(String reason, String duration) {
        return color(resolve("sanctions.ban-screen", Map.of("reason", reason, "duration", duration)));
    }

    public String muteMessage(String reason, String duration) {
        return message("sanctions.mute-message", Map.of("reason", reason, "duration", duration));
    }

    public boolean notifyFirstJoin() {
        return config.getBoolean("alerts.notify-first-join", true);
    }

    public boolean notifyActivePunishments() {
        return config.getBoolean("alerts.notify-active-punishments", true);
    }

    public int cpsThreshold() {
        return Math.max(1, config.getInt("alerts.cps-threshold", 18));
    }

    public boolean broadcastAutomodLogs() {
        return config.getBoolean("alerts.broadcast-automod-logs", true);
    }

    public String color(String input) {
        return Text.color(input);
    }

    private String resolve(String path, Map<String, String> placeholders) {
        Map<String, String> resolvedPlaceholders = new HashMap<>(placeholders);
        resolvedPlaceholders.putIfAbsent("prefix", config.getString("messages.prefix", ""));
        String template = config.getString(path, "&cMissing config path: " + path);
        return Text.replace(template, resolvedPlaceholders);
    }
}
