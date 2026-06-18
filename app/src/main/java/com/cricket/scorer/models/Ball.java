package com.cricket.scorer.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "balls")
public class Ball {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int inningId;
    public int matchId;
    public int overNumber;
    public int ballNumber;
    public int batsmanId;
    public int bowlerId;
    public String batsmanName;
    public String bowlerName;
    public int runs; // 0, 1, 2, 3, 4, 6
    public String ballType; // Normal, Wide, No Ball, Bye, Leg Bye
    public String wicketType; // Bowled, Caught, LBW, Run out, Stumped, etc
    public int wicketPlayerId; // Player who got out
    public boolean isWicket;
    public long createdAt;

    public Ball() {
    }

    @Ignore
    public Ball(int inningId, int matchId, int overNumber, int ballNumber, int batsmanId, int bowlerId) {
        this.inningId = inningId;
        this.matchId = matchId;
        this.overNumber = overNumber;
        this.ballNumber = ballNumber;
        this.batsmanId = batsmanId;
        this.bowlerId = bowlerId;
        this.runs = 0;
        this.isWicket = false;
        this.createdAt = System.currentTimeMillis();
    }
}
