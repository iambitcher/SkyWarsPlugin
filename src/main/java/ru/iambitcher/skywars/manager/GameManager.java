package ru.iambitcher.skywars.manager;

import ru.iambitcher.skywars.Main;

import java.util.HashMap;
import java.util.Map;

// Responsible for game lifecycle: creating, starting, stopping matches
public class GameManager {

    private final Main plugin;
    private final ArenaManager arenaManager;
    private final PlayerManager playerManager;

    // simple in-memory list of games by id
    private final Map<String, Object> games = new HashMap<>(); // TODO: replace Object with Game class

    public GameManager(Main plugin, ArenaManager arenaManager, PlayerManager playerManager) {
        this.plugin = plugin;
        this.arenaManager = arenaManager;
        this.playerManager = playerManager;
    }

    public void createGame(String arenaName) {
        // TODO: implement game creation
        plugin.getLogger().info("Creating game for arena: " + arenaName);
    }

    public void startGame(String gameId) {
        // TODO: implement start logic
        plugin.getLogger().info("Starting game: " + gameId);
    }

    public void stopGame(String gameId) {
        // TODO: implement stop logic
        plugin.getLogger().info("Stopping game: " + gameId);
    }
}
