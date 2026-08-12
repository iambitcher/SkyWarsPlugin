package ru.iambitcher.skywars.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import ru.iambitcher.skywars.Main;
import ru.iambitcher.skywars.model.Arena;
import ru.iambitcher.skywars.util.LocationUtil;

import java.util.ArrayList;
import java.util.List;

// Loads arena definitions from config and registers them with ArenaManager
public class MapManager {

    private final Main plugin;
    private final ArenaManager arenaManager;

    public MapManager(Main plugin, ArenaManager arenaManager) {
        this.plugin = plugin;
        this.arenaManager = arenaManager;
    }

    public void loadArenasFromConfig() {
        ConfigurationSection maps = plugin.getConfig().getConfigurationSection("maps");
        if (maps == null) {
            plugin.getLogger().warning("No 'maps' section found in config.yml");
            return;
        }

        for (String key : maps.getKeys(false)) {
            ConfigurationSection sec = maps.getConfigurationSection(key);
            if (sec == null) continue;

            String world = sec.getString("world");
            List<Location> spawns = new ArrayList<>();
            List<String> spawnsRaw = sec.getStringList("island-spawns");
            for (String s : spawnsRaw) {
                Location loc = LocationUtil.deserialize(s);
                if (loc != null) spawns.add(loc);
            }

            Location center = LocationUtil.deserialize(sec.getString("center-spawn", ""));

            if (world == null || spawns.isEmpty()) {
                plugin.getLogger().warning("Map " + key + " has incomplete data (world or spawns). Skipping.");
                continue;
            }

            Arena arena = new Arena(key, world, spawns, center);
            arenaManager.registerArena(arena);
            plugin.getLogger().info("Loaded arena: " + key + " (world=" + world + ", spawns=" + spawns.size() + ")");
        }
    }
}
