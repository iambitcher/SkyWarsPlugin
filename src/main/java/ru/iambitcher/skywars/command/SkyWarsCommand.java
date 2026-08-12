package ru.iambitcher.skywars.command;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import ru.iambitcher.skywars.Main;
import ru.iambitcher.skywars.manager.ArenaManager;
import ru.iambitcher.skywars.manager.GameManager;

public class SkyWarsCommand implements CommandExecutor {

    private final Main plugin;
    private final GameManager gameManager;
    private final ArenaManager arenaManager;

    public SkyWarsCommand(Main plugin, GameManager gameManager, ArenaManager arenaManager) {
        this.plugin = plugin;
        this.gameManager = gameManager;
        this.arenaManager = arenaManager;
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
                // TODO: start a game
                sender.sendMessage(ChatColor.YELLOW + "Start command not implemented yet.");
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
