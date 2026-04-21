package me.ar1hurgit.staffpanel.model;

import org.bukkit.Material;

public enum StaffToolType {
    TRACKER("tracker", Material.COMPASS, "&6Compass Tracker", "&7Pointe le joueur le plus proche."),
    FREEZE("freeze", Material.BLAZE_ROD, "&cFreeze Rod", "&7Clique un joueur pour le freeze."),
    INSPECT("inspect", Material.WRITABLE_BOOK, "&eInspect Book", "&7Ouvre les infos staff du joueur ciblé."),
    RANDOM_TP("random_tp", Material.FEATHER, "&bRandom TP", "&7Téléporte-toi sur un joueur aléatoire."),
    REPORTS("reports", Material.PAPER, "&aOpen Reports", "&7Ouvre la file de reports."),
    EXIT("exit", Material.BARRIER, "&cExit Staff Mode", "&7Restaure ton inventaire normal.");

    private final String key;
    private final Material material;
    private final String displayName;
    private final String description;

    StaffToolType(String key, Material material, String displayName, String description) {
        this.key = key;
        this.material = material;
        this.displayName = displayName;
        this.description = description;
    }

    public String key() {
        return key;
    }

    public Material material() {
        return material;
    }

    public String displayName() {
        return displayName;
    }

    public String description() {
        return description;
    }
}
