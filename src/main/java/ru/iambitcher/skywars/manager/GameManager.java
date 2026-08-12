package ru.iambitcher.skywars.manager;

import org.bukkit.entity.Player;
import ru.iambitcher.skywars.Main;
import ru.iambitcher.skywars.game.Game;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// Responsible for game lifecycle: creating, starting, stopping matches
public class GameManager {

    private final Main plugin;
    private final ArenaManager arenaManager;
    private final PlayerManager playerManager;
    private final ProxyManager proxyManager;

    // in-memory list of games by id
    private final Map<String, Game> games = new HashMap<>();
    // mapping of player -> game id
    private final Map<UUID, String> playerGameMap = new HashMap<>();

    public GameManager(Main plugin, ArenaManager arenaManager, PlayerManager playerManager, ProxyManager proxyManager) {
        this.plugin = plugin;
        this.arenaManager = arenaManager;
        this.playerManager = playerManager;
        this.proxyManager = proxyManager;
    }

    public Game createGame(String arenaName) {
        String id = java.util.UUID.randomUUID().toString().substring(0, 8);
        Game game = new Game(plugin, id, arenaName);
        games.put(id, game);
        plugin.getLogger().info("Created game " + id + " for arena " + arenaName);
        return game;
    }

    public void startGame(String gameId) {
        Game g = games.get(gameId);
        if (g != null) {
            g.startLobbyCountdown();
        } else {
            plugin.getLogger().warning("Tried to start non-existing game: " + gameId);
        }
    }

    public void stopGame(String gameId) {
        Game g = games.get(gameId);
        if (g != null) {
            g.stopGame();
            games.remove(gameId);
        }
    }

    public Game getGame(String id) {
        return games.get(id);
    }

    public void addPlayerToGame(String gameId, Player player) {
        Game g = games.get(gameId);
        if (g != null) {
            g.addPlayer(player);
            playerManager.addPlayer(player);
            playerGameMap.put(player.getUniqueId(), gameId);
        }
    }

    public void removePlayerFromGame(String gameId, Player player) {
        Game g = games.get(gameId);
        if (g != null) {
            g.removePlayer(player);
            playerManager.removePlayer(player);
            playerGameMap.remove(player.getUniqueId());
        }
    }

    public Game getPlayerGame(UUID playerUuid) {
        String id = playerGameMap.get(playerUuid);
        if (id == null) return null;
        return games.get(id);
    }
}
