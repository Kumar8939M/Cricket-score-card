package com.cricket.scorer.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "players")
public class Player {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int teamId;
    public String playerName;
    public String role; // Batsman, Bowler, Wicket-Keeper, All-rounder
    public int jerseyNumber;
    public String playingStyle; // Right-hand bat, Left-hand bat, Right-arm fast, Left-arm spin, etc
    public String image;
    public int totalRuns;
    public int totalWickets;
    public double battingAverage;
    public double strikeRate;
    public double bowlingAverage;
    public double economy;

    // New fields for Cricket Fever UI
    public String country;       // e.g., "IND", "ENG", "AUS"
    public String countryFlag;   // emoji flag e.g., "🇮🇳"
    public int rankingPoints;    // e.g., 720
    public int rankChange;       // positive = up, negative = down, 0 = no change
    public int ranking;          // e.g., 1, 2, 3...
    public int totalMatches;     // total matches played
    public int totalHundreds;    // total centuries

    public Player() {
    }

    @Ignore
    public Player(int teamId, String playerName, String role, int jerseyNumber, String playingStyle) {
        this.teamId = teamId;
        this.playerName = playerName;
        this.role = role;
        this.jerseyNumber = jerseyNumber;
        this.playingStyle = playingStyle;
        this.totalRuns = 0;
        this.totalWickets = 0;
        this.country = "";
        this.countryFlag = "";
        this.rankingPoints = 0;
        this.rankChange = 0;
        this.ranking = 0;
        this.totalMatches = 0;
        this.totalHundreds = 0;
    }
}
