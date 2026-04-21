package me.ar1hurgit.staffpanel;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.module.StaffPanelBootstrap;
import org.bukkit.plugin.java.JavaPlugin;

public final class StaffPanelPlugin extends JavaPlugin {

    private StaffPanelBootstrap bootstrap;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        StaffPanelConfig configuration = new StaffPanelConfig(this);
        configuration.reload();

        bootstrap = new StaffPanelBootstrap(this, configuration);
        bootstrap.enable();
    }

    @Override
    public void onDisable() {
        if (bootstrap != null) {
            bootstrap.disable();
        }
    }
}
