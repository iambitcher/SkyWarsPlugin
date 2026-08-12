package ru.iambitcher.skywars.manager;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import ru.iambitcher.skywars.Main;
import ru.iambitcher.skywars.kit.Kit;

import java.util.*;

// Simple KitManager: loads kits from config and can give kits or open selector GUI
public class KitManager {

    private final Main plugin;
    private final Map<String, Kit> kits = new HashMap<>();

    public KitManager(Main plugin) {
        this.plugin = plugin;
        loadKitsFromConfig();
    }

    public void loadKitsFromConfig() {
        kits.clear();
        if (!plugin.getConfig().isConfigurationSection("kits")) return;
        for (String key : plugin.getConfig().getConfigurationSection("kits").getKeys(false)) {
            List<String> items = plugin.getConfig().getStringList("kits." + key + ".items");
            List<ItemStack> is = new ArrayList<>();
            for (String line : items) {
                try {
                    String[] parts = line.split(":");
                    Material mat = Material.valueOf(parts[0].toUpperCase().trim());
                    int amount = 1;
                    if (parts.length >= 2) amount = Integer.parseInt(parts[1]);
                    is.add(new ItemStack(mat, Math.max(1, Math.min(amount, 64))));
                } catch (Exception ignored) {
                }
            }
            kits.put(key.toLowerCase(), new Kit(key, is));
            plugin.getLogger().info("Loaded kit: " + key);
        }
    }

    public Kit getKit(String name) {
        return kits.get(name.toLowerCase());
    }

    public Collection<Kit> getAllKits() {
        return kits.values();
    }

    public void giveKit(Player player, String kitName) {
        Kit k = getKit(kitName);
        if (k == null) return;
        player.getInventory().clear();
        for (ItemStack it : k.getItems()) player.getInventory().addItem(it.clone());
        player.sendMessage(ChatColor.GREEN + "You received kit: " + k.getName());
    }

    public void openKitSelector(Player player) {
        Collection<Kit> all = getAllKits();
        int size = 9;
        Inventory inv = Bukkit.createInventory(null, size, "Select a kit");
        int i = 0;
        for (Kit k : all) {
            ItemStack display = new ItemStack(Material.CHEST);
            ItemMeta meta = display.getItemMeta();
            meta.setDisplayName(ChatColor.YELLOW + k.getName());
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + "Click to select kit");
            meta.setLore(lore);
            display.setItemMeta(meta);
            inv.setItem(i, display);
            i++; if (i >= size) break;
        }
        player.openInventory(inv);
    }
}
