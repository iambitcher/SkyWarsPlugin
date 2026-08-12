package ru.iambitcher.skywars.manager;

import org.bukkit.entity.Player;
import ru.iambitcher.skywars.Main;

import java.util.HashMap;
import java.util.Map;

// Tracks player-related state for games
public class PlayerManager {

    private final Main plugin;
    private final Map<Player, Object> players = new HashMap<>(); // TODO: replace Object with PlayerProfile

    public PlayerManager(Main plugin) {
        this.plugin = plugin;
    }

    public void addPlayer(Player player) {
        players.put(player, new Object());
    }

    public void removePlayer(Player player) {
        players.remove(player);
    }
}
