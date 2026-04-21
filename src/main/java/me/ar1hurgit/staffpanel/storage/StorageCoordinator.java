package me.ar1hurgit.staffpanel.storage;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.bukkit.plugin.java.JavaPlugin;

public final class StorageCoordinator {

    private final JavaPlugin plugin;
    private final StaffStorage storage;
    private final ExecutorService saveExecutor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "staffpanel-storage");
        thread.setDaemon(true);
        return thread;
    });

    public StorageCoordinator(JavaPlugin plugin, StaffStorage storage) {
        this.plugin = plugin;
        this.storage = storage;
    }

    public StorageSnapshot load() {
        return storage.load();
    }

    public void saveAsync(StorageSnapshot snapshot) {
        saveExecutor.execute(() -> saveSync(snapshot));
    }

    public void saveSync(StorageSnapshot snapshot) {
        try {
            storage.save(snapshot);
        } catch (RuntimeException exception) {
            plugin.getLogger().severe("Impossible de sauvegarder les données staff: " + exception.getMessage());
            exception.printStackTrace();
        }
    }

    public void shutdown(StorageSnapshot snapshot) {
        saveSync(snapshot);
        saveExecutor.shutdown();
        try {
            saveExecutor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
        storage.close();
    }
}
