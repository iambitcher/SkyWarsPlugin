package ru.iambitcher.skywars.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import ru.iambitcher.skywars.Main;
import ru.iambitcher.skywars.manager.GameManager;

public class GameListener implements Listener {

    private final Main plugin;
    private final GameManager gameManager;

    public GameListener(Main plugin, GameManager gameManager) {
        this.plugin = plugin;
        this.gameManager = gameManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        // TODO: handle player join (lobby logic)
        event.getPlayer().sendMessage("Welcome to SkyWars (skeleton).");
    }
}
