package ru.iambitcher.skywars.game;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import ru.iambitcher.skywars.Main;
import ru.iambitcher.skywars.model.Arena;
import ru.iambitcher.skywars.util.ChestPopulator;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class Game {

    private final Main plugin;
    private final String id;
    private final String arenaName;
    private final Set<UUID> players = new HashSet<>();
    private GameState state = GameState.WAITING;

    private int countdownTaskId = -1;
    private int countdownSeconds = 30; // default, will be overridden by config when starting lobby

    public Game(Main plugin, String id, String arenaName) {
        this.plugin = plugin;
        this.id = id;
        this.arenaName = arenaName;
    }

    public String getId() {
        return id;
    }

    public String getArenaName() {
        return arenaName;
    }

    public GameState getState() {
        return state;
    }

    public void addPlayer(Player player) {
        players.add(player.getUniqueId());
        // teleport to arena lobby, give lobby items, etc. (TODO)
    }

    public void removePlayer(Player player) {
        players.remove(player.getUniqueId());
        // handle leaving during lobby/game
    }

    public int playerCount() {
        return players.size();
    }

    public void startLobbyCountdown() {
        if (state != GameState.WAITING) return;
        this.countdownSeconds = plugin.getConfig().getInt("startTimer", 30);
        state = GameState.STARTING;

        // Cancel existing task if any
        if (countdownTaskId != -1) {
            Bukkit.getScheduler().cancelTask(countdownTaskId);
            countdownTaskId = -1;
        }

        countdownTaskId = new BukkitRunnable() {
            int seconds = countdownSeconds;

            @Override
            public void run() {
                if (seconds <= 0) {
                    cancel();
                    startGame();
                    return;
                }

                // broadcast every 5 seconds and last 5 seconds
                if (seconds % 5 == 0 || seconds <= 5) {
                    Bukkit.getServer().broadcastMessage("[SkyWars] Game " + id + " starting in " + seconds + "s");
                }

                // if not enough players, stop countdown
                int minPlayers = plugin.getConfig().getInt("minPlayers", 2);
                if (playerCount() < minPlayers) {
                    Bukkit.getServer().broadcastMessage("[SkyWars] Not enough players to start the game. Waiting for more players...");
                    state = GameState.WAITING;
                    cancel();
                    countdownTaskId = -1;
                    return;
                }

                seconds--;
            }
        }.runTaskTimer(plugin, 0L, 20L).getTaskId();
    }

    public void startGame() {
        if (state == GameState.ACTIVE) return;
        state = GameState.ACTIVE;
        Bukkit.getServer().broadcastMessage("[SkyWars] Game " + id + " is starting now!");

        Arena arena = plugin.getArenaManager().getArena(arenaName);
        if (arena == null) {
            plugin.getLogger().warning("Cannot start game: arena not found: " + arenaName);
            stopGame();
            return;
        }

        World world = Bukkit.getWorld(arena.getWorldName());
        if (world == null) {
            plugin.getLogger().warning("Cannot start game: world not loaded: " + arena.getWorldName());
            stopGame();
            return;
        }

        List<Location> spawns = arena.getIslandSpawns();
        if (spawns.isEmpty()) {
            plugin.getLogger().warning("Arena " + arenaName + " has no island spawns configured.");
            stopGame();
            return;
        }

        // Teleport players to islands
        int i = 0;
        for (UUID uuid : players) {
            Player p = Bukkit.getPlayer(uuid);
            if (p == null) continue;
            Location spawn = spawns.get(i % spawns.size());
            if (spawn != null) {
                p.teleport(spawn);
            }
            i++;
        }

        // Populate chests in arena world (skeleton)
        ChestPopulator populator = new ChestPopulator(plugin);
        populator.populateChests(world);

        // TODO: enable PVP, start in-game timers, handle center chest, etc.
    }

    public void stopGame() {
        state = GameState.ENDED;
        if (countdownTaskId != -1) {
            Bukkit.getScheduler().cancelTask(countdownTaskId);
            countdownTaskId = -1;
        }
        Bukkit.getServer().broadcastMessage("[SkyWars] Game " + id + " has ended.");

        // TODO: cleanup, return players to hub, save stats
    }
}
