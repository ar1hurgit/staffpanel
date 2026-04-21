package me.ar1hurgit.staffpanel.module;

public final class RuntimeProvider {

    private static volatile StaffPanelRuntime runtime;

    private RuntimeProvider() {
    }

    public static void initialize(StaffPanelRuntime value) {
        runtime = value;
    }

    public static StaffPanelRuntime get() {
        if (runtime == null) {
            throw new IllegalStateException("StaffPanelRuntime non initialisé.");
        }
        return runtime;
    }

    public static void clear() {
        runtime = null;
    }
}
