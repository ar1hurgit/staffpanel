package me.ar1hurgit.staffpanel.module;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;

import org.bukkit.command.Command;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.plugin.java.JavaPlugin;

public final class CommandConflictResolver {

    private final JavaPlugin plugin;

    public CommandConflictResolver(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @SuppressWarnings("unchecked")
    public void unregister(Set<String> labels) {
        try {
            SimpleCommandMap commandMap = resolveCommandMap();
            Field field = SimpleCommandMap.class.getDeclaredField("knownCommands");
            field.setAccessible(true);
            Map<String, Command> knownCommands = (Map<String, Command>) field.get(commandMap);

            for (String label : labels) {
                Command removed = knownCommands.remove(label.toLowerCase());
                if (removed != null) {
                    removed.unregister(commandMap);
                }
            }
        } catch (ReflectiveOperationException exception) {
            plugin.getLogger().warning("Impossible de résoudre les conflits de commandes: " + exception.getMessage());
        }
    }

    private SimpleCommandMap resolveCommandMap() throws ReflectiveOperationException {
        Method method = plugin.getServer().getClass().getMethod("getCommandMap");
        method.setAccessible(true);
        return (SimpleCommandMap) method.invoke(plugin.getServer());
    }
}
