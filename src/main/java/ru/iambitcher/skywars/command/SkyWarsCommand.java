package ru.iambitcher.skywars.command;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import ru.iambitcher.skywars.Main;
import ru.iambitcher.skywars.manager.ArenaManager;
import ru.iambitcher.skywars.manager.ChestManager;
import ru.iambitcher.skywars.manager.GameManager;
import ru.iambitcher.skywars.manager.KitManager;

public class SkyWarsCommand implements CommandExecutor {

    private final Main plugin;
    private final GameManager gameManager;
    private final ArenaManager arenaManager;
    private final ChestManager chestManager;
    private final KitManager kitManager;

    public SkyWarsCommand(Main plugin, GameManager gameManager, ArenaManager arenaManager, ChestManager chestManager, KitManager kitManager) {
        this.plugin = plugin;
        this.gameManager = gameManager;
        this.arenaManager = arenaManager;
        this.chestManager = chestManager;
        this.kitManager = kitManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.GREEN + "SkyWarsPlugin v" + plugin.getDescription().getVersion());
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "create":
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /skywars create <arenaName>");
                    return true;
                }
                String arena = args[1];
                arenaManager.registerArena(new ru.iambitcher.skywars.model.Arena(arena));
                sender.sendMessage(ChatColor.YELLOW + "Registered arena: " + arena);
                return true;
            case "start":
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /skywars start <arenaName>");
                    return true;
                }
                GameManager gm = gameManager;
                // create and start game for arena
                ru.iambitcher.skywars.game.Game g = gm.createGame(args[1]);
                gm.startGame(g.getId());
                sender.sendMessage(ChatColor.GREEN + "Game created and starting: " + g.getId());
                return true;
            case "fillchests":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(ChatColor.RED + "Only players can run this command.");
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /skywars fillchests <arenaName>");
                    return true;
                }
                ru.iambitcher.skywars.model.Arena a = arenaManager.getArena(args[1]);
                if (a == null) {
                    sender.sendMessage(ChatColor.RED + "Arena not found: " + args[1]);
                    return true;
                }
                chestManager.populateArenaChests(a);
                sender.sendMessage(ChatColor.GREEN + "Chests populated for arena: " + a.getName());
                return true;
            case "kit":
                if (args.length == 1) {
                    if (!(sender instanceof Player)) {
                        sender.sendMessage(ChatColor.RED + "Only players can open kit selector.");
                        return true;
                    }
                    Player p = (Player) sender;
                    kitManager.openKitSelector(p);
                    return true;
                }
                if (args.length >= 2) {
                    String sub = args[1].toLowerCase();
                    if (sub.equals("list")) {
                        sender.sendMessage(ChatColor.YELLOW + "Available kits:");
                        for (var k : kitManager.getAllKits()) {
                            sender.sendMessage(ChatColor.AQUA + " - " + k.getName());
                        }
                        return true;
                    }
                    if (sub.equals("give") && args.length >= 3) {
                        String kit = args[2];
                        if (args.length == 4) {
                            // give to another player
                            Player target = Bukkit.getPlayer(args[3]);
                            if (target == null) {
                                sender.sendMessage(ChatColor.RED + "Target player not found.");
                                return true;
                            }
                            kitManager.giveKit(target, kit);
                            sender.sendMessage(ChatColor.GREEN + "Gave kit " + kit + " to " + target.getName());
                            return true;
                        } else {
                            if (!(sender instanceof Player)) {
                                sender.sendMessage(ChatColor.RED + "Only players can give kit to themselves.");
                                return true;
                            }
                            kitManager.giveKit((Player) sender, kit);
                            return true;
                        }
                    }
                }
                sender.sendMessage(ChatColor.RED + "Kit usage: /skywars kit [list|give <kit> [player]] or /skywars kit to open selector");
                return true;
            case "reload":
                plugin.reloadConfig();
                sender.sendMessage(ChatColor.GREEN + "Config reloaded.");
                return true;
            default:
                sender.sendMessage(ChatColor.RED + "Unknown subcommand.");
                return true;
        }
    }
}
