package me.ar1hurgit.staffpanel.gui;

import org.bukkit.entity.Player;

@FunctionalInterface
public interface PlayerSelectionAction {

    void accept(Player viewer, Player target);
}
