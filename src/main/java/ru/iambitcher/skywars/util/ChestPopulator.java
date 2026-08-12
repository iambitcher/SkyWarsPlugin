package ru.iambitcher.skywars.util;

import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import ru.iambitcher.skywars.Main;

// Simple chest populator that scans loaded chunks in a world and fills chests with placeholder items.
// NOTE: This is a skeleton implementation. For production use, implement randomized content pools and
// proper chunk scanning (including unloaded chunks via schematics or datapacks).
public class ChestPopulator {

    private final Main plugin;

    public ChestPopulator(Main plugin) {
        this.plugin = plugin;
    }

    public void populateChests(World world) {
        if (world == null) return;

        int filled = 0;
        for (Chunk chunk : world.getLoadedChunks()) {
            for (BlockState state : chunk.getTileEntities()) {
                if (state instanceof Chest) {
                    Chest chest = (Chest) state;
                    Inventory inv = chest.getBlockInventory();
                    inv.clear();
                    // Placeholder: give each chest 1 stone and 1 apple for now
                    inv.addItem(new ItemStack(Material.STONE, 16));
                    inv.addItem(new ItemStack(Material.APPLE, 2));
                    filled++;
                }
            }
        }

        plugin.getLogger().info("ChestPopulator: filled " + filled + " chests in world " + world.getName());
    }
}
