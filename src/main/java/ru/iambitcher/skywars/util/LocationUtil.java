package ru.iambitcher.skywars.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;

// Utility for serializing/deserializing locations to simple string format: world,x,y,z,yaw,pitch
public class LocationUtil {

    public static String serialize(Location loc) {
        if (loc == null) return "";
        return String.format("%s,%.3f,%.3f,%.3f,%.3f,%.3f",
                loc.getWorld().getName(), loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
    }

    public static Location deserialize(String s) {
        if (s == null || s.isEmpty()) return null;
        String[] parts = s.split(",");
        if (parts.length < 4) return null;
        try {
            String world = parts[0];
            double x = Double.parseDouble(parts[1]);
            double y = Double.parseDouble(parts[2]);
            double z = Double.parseDouble(parts[3]);
            float yaw = 0f;
            float pitch = 0f;
            if (parts.length >= 6) {
                yaw = Float.parseFloat(parts[4]);
                pitch = Float.parseFloat(parts[5]);
            }
            if (Bukkit.getWorld(world) == null) return null;
            return new Location(Bukkit.getWorld(world), x, y, z, yaw, pitch);
        } catch (Exception e) {
            return null;
        }
    }
}
