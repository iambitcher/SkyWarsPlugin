package ru.iambitcher.skywars.manager;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import ru.iambitcher.skywars.Main;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// Manages proxy (BungeeCord / Velocity) related actions such as sending players to other servers.
public class ProxyManager {

    private final Main plugin;
    private final boolean enableBungee;
    private final boolean enableVelocity; // placeholder - velocity support may require additional setup

    public ProxyManager(Main plugin) {
        this.plugin = plugin;
        this.enableBungee = plugin.getConfig().getBoolean("proxy.bungee.enabled", true);
        this.enableVelocity = plugin.getConfig().getBoolean("proxy.velocity.enabled", false);

        registerChannels();
    }

    public void registerChannels() {
        Plugin pl = plugin;
        if (enableBungee) {
            plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, "BungeeCord");
        }
        if (enableVelocity) {
            // Velocity uses different channel naming and may require server-side proxy plugin support.
            // We'll register a generic channel name but actual behavior depends on proxy configuration.
            plugin.getServer().getMessenger().registerOutgoingPluginChannel(plugin, "velocity:main");
        }
    }

    public void sendPlayerToServer(Player player, String server) {
        if (enableBungee) {
            try {
                ByteArrayDataOutput out = ByteStreams.newDataOutput();
                out.writeUTF("Connect");
                out.writeUTF(server);
                player.sendPluginMessage(plugin, "BungeeCord", out.toByteArray());
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to send player to BungeeCord server: " + e.getMessage());
            }
            return;
        }

        if (enableVelocity) {
            // Velocity forwarding requires the proxy to support the specific plugin channel.
            // Implementation depends on proxy-side configuration. Leaving as TODO.
            plugin.getLogger().warning("Velocity forwarding is enabled but not implemented in ProxyManager.sendPlayerToServer().");
            return;
        }

        plugin.getLogger().warning("No proxy support enabled in config. Can't forward player.");
    }
}
