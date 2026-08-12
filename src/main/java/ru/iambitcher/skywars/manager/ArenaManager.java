package ru.iambitcher.skywars.manager;

import ru.iambitcher.skywars.Main;
import ru.iambitcher.skywars.model.Arena;

import java.util.HashMap;
import java.util.Map;

// Loads and stores arena definitions
public class ArenaManager {

    private final Main plugin;
    private final Map<String, Arena> arenas = new HashMap<>();

    public ArenaManager(Main plugin) {
        this.plugin = plugin;
        // TODO: load arenas from mapsPath / worlds
    }

    public Arena getArena(String name) {
        return arenas.get(name);
    }

    public void registerArena(Arena arena) {
        arenas.put(arena.getName(), arena);
    }
}
