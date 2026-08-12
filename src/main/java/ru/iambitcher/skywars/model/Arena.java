package ru.iambitcher.skywars.model;

import org.bukkit.Location;
import java.util.List;

// Arena model with spawn locations
public class Arena {

    private final String name;
    private final String worldName;
    private final List<Location> islandSpawns;
    private final Location centerSpawn;

    public Arena(String name, String worldName, List<Location> islandSpawns, Location centerSpawn) {
        this.name = name;
        this.worldName = worldName;
        this.islandSpawns = islandSpawns;
        this.centerSpawn = centerSpawn;
    }

    public String getName() {
        return name;
    }

    public String getWorldName() {
        return worldName;
    }

    public List<Location> getIslandSpawns() {
        return islandSpawns;
    }

    public Location getCenterSpawn() {
        return centerSpawn;
    }
}
