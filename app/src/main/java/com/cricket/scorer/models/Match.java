package com.cricket.scorer.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "matches")
public class Match {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int team1Id;
    public int team2Id;
    public String team1Name;
    public String team2Name;
    public String matchType; // T20, ODI, Test, Custom
    public int customOvers;
    public String location;
    public String groundName;
    public long matchDate;
    public String tossWinner; // Team name
    public String battingFirst; // Team name
    public boolean isLive;
    public boolean isCompleted;
    public String winner;
    public String result; // Wickets, Runs, Tie, etc
    public long createdAt;
    public String status; // Not Started, Live, Completed
    public String userId; // UID of user who created the match

    public Match() {
    }

    @Ignore
    public Match(int team1Id, int team2Id, String team1Name, String team2Name, String matchType) {
        this.team1Id = team1Id;
        this.team2Id = team2Id;
        this.team1Name = team1Name;
        this.team2Name = team2Name;
        this.matchType = matchType;
        this.createdAt = System.currentTimeMillis();
        this.status = "Not Started";
    }
}
