package com.cricket.scorer.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "teams")
public class Team {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String teamName;
    public String logo;
    public String captainName;
    public int captainId;
    public String shortName;
    public String color;
    public long createdAt;
    public int totalMatches;
    public int wins;
    public int losses;

    public Team() {
    }

    @Ignore
    public Team(String teamName, String logo, String captainName, int captainId) {
        this.teamName = teamName;
        this.logo = logo;
        this.captainName = captainName;
        this.captainId = captainId;
        this.createdAt = System.currentTimeMillis();
        this.totalMatches = 0;
        this.wins = 0;
        this.losses = 0;
    }
}
