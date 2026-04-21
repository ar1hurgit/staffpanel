package me.ar1hurgit.staffpanel.commands;

import me.ar1hurgit.staffpanel.config.StaffPanelConfig;
import me.ar1hurgit.staffpanel.module.RuntimeProvider;
import me.ar1hurgit.staffpanel.module.StaffPanelRuntime;

public abstract class AbstractStaffCommand {

    protected StaffPanelRuntime runtime() {
        return RuntimeProvider.get();
    }

    protected StaffPanelConfig configuration() {
        return runtime().configuration();
    }
}
