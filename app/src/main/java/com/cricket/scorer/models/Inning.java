package com.cricket.scorer.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "innings")
public class Inning {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int matchId;
    public int teamId;
    public String teamName;
    public int totalRuns;
    public int totalWickets;
    public int totalBalls;
    public int totalOvers;
    public double strikeRate;
    public int extras; // Wide, No ball, Bye, Leg bye
    public boolean isCompleted;
    public long createdAt;

    public Inning() {
    }

    @Ignore
    public Inning(int matchId, int teamId, String teamName) {
        this.matchId = matchId;
        this.teamId = teamId;
        this.teamName = teamName;
        this.totalRuns = 0;
        this.totalWickets = 0;
        this.totalBalls = 0;
        this.totalOvers = 0;
        this.strikeRate = 0;
        this.extras = 0;
        this.isCompleted = false;
        this.createdAt = System.currentTimeMillis();
    }
}
