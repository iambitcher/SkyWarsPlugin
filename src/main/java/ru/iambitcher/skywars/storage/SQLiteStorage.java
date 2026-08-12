package ru.iambitcher.skywars.storage;

import ru.iambitcher.skywars.Main;
import ru.iambitcher.skywars.model.PlayerProfile;

import java.io.File;
import java.sql.*;
import java.util.UUID;

public class SQLiteStorage {

    private final Main plugin;
    private final String dbUrl;

    public SQLiteStorage(Main plugin) throws SQLException {
        this.plugin = plugin;
        String file = plugin.getConfig().getString("database.file", "plugins/SkyWarsPlugin/data.db");
        File f = new File(file);
        if (!f.getParentFile().exists()) {
            f.getParentFile().mkdirs();
        }
        this.dbUrl = "jdbc:sqlite:" + f.getAbsolutePath();

        try (Connection conn = getConnection()) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("CREATE TABLE IF NOT EXISTS players (uuid TEXT PRIMARY KEY, name TEXT, kills INTEGER, wins INTEGER, losses INTEGER)");
            }
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl);
    }

    public PlayerProfile loadProfile(UUID uuid) throws SQLException {
        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT name,kills,wins,losses FROM players WHERE uuid = ?")) {
                ps.setString(1, uuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String name = rs.getString("name");
                        int kills = rs.getInt("kills");
                        int wins = rs.getInt("wins");
                        int losses = rs.getInt("losses");
                        return new PlayerProfile(uuid, name, kills, wins, losses);
                    }
                }
            }
        }
        // If not found, return default profile
        return new PlayerProfile(uuid, "unknown", 0, 0, 0);
    }

    public void saveProfile(PlayerProfile profile) throws SQLException {
        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO players(uuid,name,kills,wins,losses) VALUES(?,?,?,?,?) ON CONFLICT(uuid) DO UPDATE SET name=excluded.name,kills=excluded.kills,wins=excluded.wins,losses=excluded.losses")) {
                ps.setString(1, profile.getUuid().toString());
                ps.setString(2, profile.getName());
                ps.setInt(3, profile.getKills());
                ps.setInt(4, profile.getWins());
                ps.setInt(5, profile.getLosses());
                ps.executeUpdate();
            }
        }
    }
}
