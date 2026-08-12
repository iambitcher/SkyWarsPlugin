package ru.iambitcher.skywars.manager;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import ru.iambitcher.skywars.Main;
import ru.iambitcher.skywars.model.Arena;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// ChestManager: reads chest pools from config and fills chests in a world
public class ChestManager {

    private final Main plugin;
    private final Random random = new Random();

    public ChestManager(Main plugin) {
        this.plugin = plugin;
    }

    public void populateArenaChests(Arena arena) {
        World world = plugin.getServer().getWorld(arena.getWorldName());
        if (world == null) return;

        List<String> defaultPool = plugin.getConfig().getStringList("chest-pools.default.items");
        List<String> centerPool = plugin.getConfig().getStringList("chest-pools.center.items");
        int filled = 0;

        for (org.bukkit.Chunk chunk : world.getLoadedChunks()) {
            for (BlockState state : chunk.getTileEntities()) {
                if (state instanceof Chest) {
                    Chest chest = (Chest) state;
                    Inventory inv = chest.getBlockInventory();
                    inv.clear();

                    // decide if this chest is center based on proximity to center-spawn
                    boolean isCenter = false;
                    if (arena.getCenterSpawn() != null) {
                        double dist = chest.getLocation().distance(arena.getCenterSpawn());
                        if (dist < 10) isCenter = true;
                    }

                    List<String> pool = isCenter ? centerPool : defaultPool;
                    List<ItemStack> items = itemsFromPool(pool);
                    for (ItemStack it : items) {
                        inv.addItem(it);
                    }

                    filled++;
                }
            }
        }

        plugin.getLogger().info("ChestManager: filled " + filled + " chests in arena " + arena.getName());
    }

    private List<ItemStack> itemsFromPool(List<String> pool) {
        List<ItemStack> out = new ArrayList<>();
        for (String line : pool) {
            // format: MATERIAL:amount (example: STONE:16)
            try {
                String[] parts = line.split(":");
                Material mat = Material.valueOf(parts[0].toUpperCase().trim());
                int amount = 1;
                if (parts.length >= 2) amount = Integer.parseInt(parts[1]);
                int generated = Math.max(1, Math.min(amount, 64));
                out.add(new ItemStack(mat, generated));
            } catch (Exception ignored) {
            }
        }
        // shuffle and return subset
        java.util.Collections.shuffle(out, random);
        // return up to 5 items per chest
        return out.subList(0, Math.min(out.size(), 5));
    }
}
