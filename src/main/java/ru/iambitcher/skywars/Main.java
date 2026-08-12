package ru.iambitcher.skywars;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import ru.iambitcher.skywars.command.SkyWarsCommand;
import ru.iambitcher.skywars.listener.CombatListener;
import ru.iambitcher.skywars.listener.GameListener;
import ru.iambitcher.skywars.manager.*;
import ru.iambitcher.skywars.storage.SQLiteStorage;

public final class Main extends JavaPlugin {

    private static Main instance;

    private GameManager gameManager;
    private ArenaManager arenaManager;
    private PlayerManager playerManager;
    private ProxyManager proxyManager;
    private MapManager mapManager;
    private SpectatorManager spectatorManager;
    private SQLiteStorage storage;
    private ChestManager chestManager;
    private KitManager kitManager;

    @Override
    public void onEnable() {
        instance = this;
        getLogger().info("SkyWarsPlugin enabling...");

        saveDefaultConfig();

        // Initialize managers
        this.arenaManager = new ArenaManager(this);
        this.playerManager = new PlayerManager(this);
        this.proxyManager = new ProxyManager(this);
        this.mapManager = new MapManager(this, arenaManager);
        this.mapManager.loadArenasFromConfig();
        this.spectatorManager = new SpectatorManager(this);

        this.chestManager = new ChestManager(this);
        this.kitManager = new KitManager(this);

        // Initialize storage
        try {
            this.storage = new SQLiteStorage(this);
        } catch (Exception e) {
            getLogger().warning("Failed to initialize SQLite storage: " + e.getMessage());
        }

        this.gameManager = new GameManager(this, arenaManager, playerManager, proxyManager);

        // Register command
        if (this.getCommand("skywars") != null) {
            this.getCommand("skywars").setExecutor(new SkyWarsCommand(this, gameManager, arenaManager, chestManager, kitManager));
        }

        // Register listeners
        Bukkit.getPluginManager().registerEvents(new GameListener(this, gameManager), this);
        Bukkit.getPluginManager().registerEvents(new CombatListener(this, gameManager), this);

        getLogger().info("SkyWarsPlugin enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("SkyWarsPlugin disabling...");
        // TODO: save state, stop games gracefully
    }

    public static Main getInstance() {
        return instance;
    }

    public GameManager getGameManager() {
        return gameManager;
    }

    public ArenaManager getArenaManager() {
        return arenaManager;
    }

    public PlayerManager getPlayerManager() {
        return playerManager;
    }

    public ProxyManager getProxyManager() {
        return proxyManager;
    }

    public SpectatorManager getSpectatorManager() {
        return spectatorManager;
    }

    public SQLiteStorage getStorage() {
        return storage;
    }

    public ChestManager getChestManager() {
        return chestManager;
    }

    public KitManager getKitManager() {
        return kitManager;
    }
}
