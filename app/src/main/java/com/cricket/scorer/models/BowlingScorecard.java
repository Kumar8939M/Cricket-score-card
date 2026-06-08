package com.cricket.scorer.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "bowling_scorecards")
public class BowlingScorecard {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int inningId;
    public int matchId;
    public int playerId;
    public String playerName;
    public int overs;
    public int maidens;
    public int runsConceded;
    public int wickets;
    public double economy;
    public int balls;
    public int wides;
    public int noBalls;

    public BowlingScorecard() {
    }

    @Ignore
    public BowlingScorecard(int inningId, int matchId, int playerId, String playerName) {
        this.inningId = inningId;
        this.matchId = matchId;
        this.playerId = playerId;
        this.playerName = playerName;
        this.overs = 0;
        this.maidens = 0;
        this.runsConceded = 0;
        this.wickets = 0;
        this.economy = 0;
        this.balls = 0;
        this.wides = 0;
        this.noBalls = 0;
    }
}
