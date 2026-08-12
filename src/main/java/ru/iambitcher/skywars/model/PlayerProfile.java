package ru.iambitcher.skywars.model;

import java.util.UUID;

// Minimal player profile for stats persistence
public class PlayerProfile {

    private final UUID uuid;
    private String name;
    private int kills;
    private int wins;
    private int losses;

    public PlayerProfile(UUID uuid, String name, int kills, int wins, int losses) {
        this.uuid = uuid;
        this.name = name;
        this.kills = kills;
        this.wins = wins;
        this.losses = losses;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getKills() {
        return kills;
    }

    public int getWins() {
        return wins;
    }

    public int getLosses() {
        return losses;
    }

    public void incrementKills() {
        this.kills++;
    }

    public void incrementWins() {
        this.wins++;
    }

    public void incrementLosses() {
        this.losses++;
    }
}
