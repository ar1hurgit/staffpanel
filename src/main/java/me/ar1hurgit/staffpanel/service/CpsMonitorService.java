package me.ar1hurgit.staffpanel.service;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.model.CpsSnapshot;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class CpsMonitorService {

    private final JavaPlugin plugin;
    private final StaffPanelConfig configuration;
    private final AlertService alertService;
    private final StaffLogService staffLogService;
    private final Map<UUID, Deque<Long>> leftClicks = new ConcurrentHashMap<>();
    private final Map<UUID, Deque<Long>> rightClicks = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> leftPeaks = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> rightPeaks = new ConcurrentHashMap<>();
    private final Map<UUID, Set<UUID>> watchers = new ConcurrentHashMap<>();
    private BukkitTask monitorTask;

    public CpsMonitorService(
        JavaPlugin plugin,
        StaffPanelConfig configuration,
        AlertService alertService,
        StaffLogService staffLogService
    ) {
        this.plugin = plugin;
        this.configuration = configuration;
        this.alertService = alertService;
        this.staffLogService = staffLogService;
    }

    public void start() {
        monitorTask = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 20L, 20L);
    }

    public void shutdown() {
        if (monitorTask != null) {
            monitorTask.cancel();
        }
    }

    public void recordLeftClick(Player player) {
        record(player.getUniqueId(), leftClicks, leftPeaks);
    }

    public void recordRightClick(Player player) {
        record(player.getUniqueId(), rightClicks, rightPeaks);
    }

    public void watch(Player staff, Player target) {
        watchers.computeIfAbsent(target.getUniqueId(), ignored -> ConcurrentHashMap.newKeySet()).add(staff.getUniqueId());
    }

    public void clearPlayer(UUID playerId) {
        leftClicks.remove(playerId);
        rightClicks.remove(playerId);
        leftPeaks.remove(playerId);
        rightPeaks.remove(playerId);
        watchers.remove(playerId);
        watchers.values().forEach(set -> set.remove(playerId));
    }

    public CpsSnapshot snapshot(UUID playerId) {
        int currentLeft = countRecent(leftClicks.computeIfAbsent(playerId, ignored -> new ConcurrentLinkedDeque<>()));
        int currentRight = countRecent(rightClicks.computeIfAbsent(playerId, ignored -> new ConcurrentLinkedDeque<>()));
        return new CpsSnapshot(
            currentLeft,
            currentRight,
            leftPeaks.getOrDefault(playerId, 0),
            rightPeaks.getOrDefault(playerId, 0)
        );
    }

    private void tick() {
        List<UUID> staleTargets = new ArrayList<>();

        for (Map.Entry<UUID, Set<UUID>> entry : watchers.entrySet()) {
            Player target = plugin.getServer().getPlayer(entry.getKey());
            if (target == null) {
                staleTargets.add(entry.getKey());
                continue;
            }

            CpsSnapshot snapshot = snapshot(target.getUniqueId());
            if (snapshot.totalCurrent() >= configuration.cpsThreshold()) {
                alertService.notifyAutomod(target.getName() + " atteint " + snapshot.totalCurrent() + " CPS");
                staffLogService.logSystem("HIGH_CPS", target.getName(), target.getUniqueId(), "Pic CPS détecté: " + snapshot.totalCurrent());
            }

            entry.getValue().removeIf(watcherId -> {
                Player watcher = plugin.getServer().getPlayer(watcherId);
                if (watcher == null) {
                    return true;
                }
                watcher.sendActionBar(net.kyori.adventure.text.Component.text(
                    configuration.color("&6CPS &8» &f" + target.getName() + " &7L:" + snapshot.leftCurrent()
                        + " &7R:" + snapshot.rightCurrent() + " &8| &7Peak: " + snapshot.totalCurrent())
                ));
                return false;
            });
        }

        staleTargets.forEach(watchers::remove);
    }

    private void record(UUID playerId, Map<UUID, Deque<Long>> clickMap, Map<UUID, Integer> peaks) {
        Deque<Long> clicks = clickMap.computeIfAbsent(playerId, ignored -> new ConcurrentLinkedDeque<>());
        clicks.addLast(System.currentTimeMillis());
        int current = countRecent(clicks);
        peaks.put(playerId, Math.max(peaks.getOrDefault(playerId, 0), current));
    }

    private int countRecent(Deque<Long> clicks) {
        long cutoff = System.currentTimeMillis() - 1_000L;
        while (!clicks.isEmpty() && clicks.peekFirst() < cutoff) {
            clicks.pollFirst();
        }
        return clicks.size();
    }
}
