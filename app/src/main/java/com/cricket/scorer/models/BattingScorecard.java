package com.cricket.scorer.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "batting_scorecards")
public class BattingScorecard {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int inningId;
    public int matchId;
    public int playerId;
    public String playerName;
    public int runs;
    public int ballsFaced;
    public int fours;
    public int sixes;
    public double strikeRate;
    public boolean isOut;
    public String outType;
    public String bowledBy;
    public String caughtBy;

    public BattingScorecard() {
    }

    @Ignore
    public BattingScorecard(int inningId, int matchId, int playerId, String playerName) {
        this.inningId = inningId;
        this.matchId = matchId;
        this.playerId = playerId;
        this.playerName = playerName;
        this.runs = 0;
        this.ballsFaced = 0;
        this.fours = 0;
        this.sixes = 0;
        this.strikeRate = 0;
        this.isOut = false;
    }
}
