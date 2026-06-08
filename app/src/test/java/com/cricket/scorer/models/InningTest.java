package com.cricket.scorer.models;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for Inning model.
 */
public class InningTest {

    @Test
    public void constructor_default_createsEmptyInning() {
        Inning inning = new Inning();
        assertEquals(0, inning.id);
        assertEquals(0, inning.matchId);
        assertNull(inning.teamName);
    }

    @Test
    public void constructor_parameterized_setsFieldsCorrectly() {
        Inning inning = new Inning(5, 1, "India");
        assertEquals(5, inning.matchId);
        assertEquals(1, inning.teamId);
        assertEquals("India", inning.teamName);
        assertEquals(0, inning.totalRuns);
        assertEquals(0, inning.totalWickets);
        assertEquals(0, inning.totalBalls);
        assertEquals(0, inning.totalOvers);
        assertEquals(0, inning.extras);
        assertFalse(inning.isCompleted);
        assertTrue(inning.createdAt > 0);
    }

    @Test
    public void inning_updateScoring_fieldsReflectChanges() {
        Inning inning = new Inning(1, 1, "CSK");
        inning.totalRuns = 185;
        inning.totalWickets = 6;
        inning.totalBalls = 120; // 20 overs
        inning.extras = 12;
        inning.isCompleted = true;

        assertEquals(185, inning.totalRuns);
        assertEquals(6, inning.totalWickets);
        assertEquals(120, inning.totalBalls);
        assertEquals(12, inning.extras);
        assertTrue(inning.isCompleted);
    }

    @Test
    public void inning_strikeRateCalculation_isCorrect() {
        Inning inning = new Inning(1, 1, "Team");
        inning.totalRuns = 150;
        inning.totalBalls = 100;
        if (inning.totalBalls > 0) {
            inning.strikeRate = (inning.totalRuns * 100.0) / inning.totalBalls;
        }
        assertEquals(150.0, inning.strikeRate, 0.01);
    }
}

