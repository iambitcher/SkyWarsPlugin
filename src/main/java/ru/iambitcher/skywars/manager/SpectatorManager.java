package ru.iambitcher.skywars.manager;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import ru.iambitcher.skywars.Main;

import java.util.HashSet;
import java.util.Set;

// Manages spectator mode state and utilities
public class SpectatorManager {

    private final Main plugin;
    private final Set<Player> spectators = new HashSet<>();

    public SpectatorManager(Main plugin) {
        this.plugin = plugin;
    }

    public void setSpectator(Player player) {
        if (player == null) return;
        spectators.add(player);
        // Set to spectator gamemode and basic protections
        player.setGameMode(GameMode.SPECTATOR);
        player.setAllowFlight(true);
        player.setFlying(true);
        player.setInvulnerable(true);
        // TODO: clear inventory, provide spectator items for navigation
    }

    public void removeSpectator(Player player) {
        if (player == null) return;
        spectators.remove(player);
        // Restore to survival when leaving spectator (server should handle teleport to hub)
        player.setAllowFlight(false);
        player.setInvulnerable(false);
        player.setFlying(false);
        player.setGameMode(GameMode.SURVIVAL);
        // TODO: restore inventory if stored
    }

    public boolean isSpectator(Player player) {
        return spectators.contains(player);
    }
}
