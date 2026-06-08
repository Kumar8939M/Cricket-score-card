package com.cricket.scorer.models;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for BattingScorecard and BowlingScorecard models.
 */
public class ScorecardTest {

    // ==================== BattingScorecard Tests ====================

    @Test
    public void battingScorecard_defaultConstructor_createsEmpty() {
        BattingScorecard bs = new BattingScorecard();
        assertEquals(0, bs.id);
        assertNull(bs.playerName);
        assertEquals(0, bs.runs);
    }

    @Test
    public void battingScorecard_parameterizedConstructor_setsFields() {
        BattingScorecard bs = new BattingScorecard(1, 5, 10, "Virat Kohli");
        assertEquals(1, bs.inningId);
        assertEquals(5, bs.matchId);
        assertEquals(10, bs.playerId);
        assertEquals("Virat Kohli", bs.playerName);
        assertEquals(0, bs.runs);
        assertEquals(0, bs.ballsFaced);
        assertEquals(0, bs.fours);
        assertEquals(0, bs.sixes);
        assertEquals(0.0, bs.strikeRate, 0.01);
        assertFalse(bs.isOut);
    }

    @Test
    public void battingScorecard_updateInningsStats_reflectsCorrectly() {
        BattingScorecard bs = new BattingScorecard(1, 1, 1, "Rohit Sharma");
        bs.runs = 85;
        bs.ballsFaced = 60;
        bs.fours = 8;
        bs.sixes = 4;
        bs.strikeRate = (bs.runs * 100.0) / bs.ballsFaced;
        bs.isOut = true;
        bs.outType = "Caught";
        bs.bowledBy = "Pat Cummins";
        bs.caughtBy = "Steve Smith";

        assertEquals(85, bs.runs);
        assertEquals(60, bs.ballsFaced);
        assertEquals(8, bs.fours);
        assertEquals(4, bs.sixes);
        assertEquals(141.67, bs.strikeRate, 0.01);
        assertTrue(bs.isOut);
        assertEquals("Caught", bs.outType);
        assertEquals("Pat Cummins", bs.bowledBy);
        assertEquals("Steve Smith", bs.caughtBy);
    }

    @Test
    public void battingScorecard_notOutBatsman_isOutFalse() {
        BattingScorecard bs = new BattingScorecard(1, 1, 1, "Dhoni");
        bs.runs = 50;
        bs.ballsFaced = 30;
        bs.isOut = false;

        assertFalse(bs.isOut);
        assertNull(bs.outType);
    }

    // ==================== BowlingScorecard Tests ====================

    @Test
    public void bowlingScorecard_defaultConstructor_createsEmpty() {
        BowlingScorecard bs = new BowlingScorecard();
        assertEquals(0, bs.id);
        assertNull(bs.playerName);
        assertEquals(0, bs.wickets);
    }

    @Test
    public void bowlingScorecard_parameterizedConstructor_setsFields() {
        BowlingScorecard bs = new BowlingScorecard(1, 5, 20, "Jasprit Bumrah");
        assertEquals(1, bs.inningId);
        assertEquals(5, bs.matchId);
        assertEquals(20, bs.playerId);
        assertEquals("Jasprit Bumrah", bs.playerName);
        assertEquals(0, bs.overs);
        assertEquals(0, bs.maidens);
        assertEquals(0, bs.runsConceded);
        assertEquals(0, bs.wickets);
        assertEquals(0.0, bs.economy, 0.01);
        assertEquals(0, bs.balls);
        assertEquals(0, bs.wides);
        assertEquals(0, bs.noBalls);
    }

    @Test
    public void bowlingScorecard_updateBowlingFigures_reflectsCorrectly() {
        BowlingScorecard bs = new BowlingScorecard(1, 1, 1, "Mitchell Starc");
        bs.overs = 4;
        bs.balls = 24;
        bs.maidens = 1;
        bs.runsConceded = 28;
        bs.wickets = 3;
        bs.economy = (bs.runsConceded * 6.0) / bs.balls;
        bs.wides = 2;
        bs.noBalls = 1;

        assertEquals(4, bs.overs);
        assertEquals(24, bs.balls);
        assertEquals(1, bs.maidens);
        assertEquals(28, bs.runsConceded);
        assertEquals(3, bs.wickets);
        assertEquals(7.0, bs.economy, 0.01);
        assertEquals(2, bs.wides);
        assertEquals(1, bs.noBalls);
    }

    @Test
    public void bowlingScorecard_economyRate_calculatedCorrectly() {
        BowlingScorecard bs = new BowlingScorecard(1, 1, 1, "Bowler");
        bs.runsConceded = 36;
        bs.balls = 24; // 4 overs

        double economy = (bs.runsConceded * 6.0) / bs.balls;
        assertEquals(9.0, economy, 0.01);
    }
}

