package ru.iambitcher.skywars.listener;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import ru.iambitcher.skywars.Main;
import ru.iambitcher.skywars.manager.GameManager;
import ru.iambitcher.skywars.game.Game;
import ru.iambitcher.skywars.model.PlayerProfile;

public class CombatListener implements Listener {

    private final Main plugin;
    private final GameManager gameManager;

    public CombatListener(Main plugin, GameManager gameManager) {
        this.plugin = plugin;
        this.gameManager = gameManager;
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        // Prevent PvP before the game is active, basic check
        Entity damager = event.getDamager();
        Entity victim = event.getEntity();
        if (!(victim instanceof Player)) return;
        Player v = (Player) victim;
        Game g = gameManager.getPlayerGame(v.getUniqueId());
        if (g == null) return;
        if (g.getState() != ru.iambitcher.skywars.game.GameState.ACTIVE) {
            // cancel damage if game not active
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player dead = event.getEntity();

        // Determine killer (may be null)
        Player killer = null;
        if (dead.getKiller() != null) killer = dead.getKiller();

        // Prevent drops and XP on death for now (configurable later)
        event.getDrops().clear();
        event.setDroppedExp(0);
        event.setKeepInventory(true);

        Game game = gameManager.getPlayerGame(dead.getUniqueId());
        if (game == null) return;

        // Register death in game
        game.handleDeath(dead, killer);

        // Update killer stats immediately (kills)
        if (killer != null) {
            try {
                PlayerProfile kp = plugin.getStorage().loadProfile(killer.getUniqueId());
                kp.incrementKills();
                plugin.getStorage().saveProfile(kp);
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to update killer profile: " + e.getMessage());
            }
        }

        // Broadcast simple death message
        String killerName = (killer == null) ? "environment" : killer.getName();
        Bukkit.getServer().broadcastMessage("[SkyWars] " + dead.getName() + " was killed by " + killerName + ".");
    }
}
