package com.cricket.scorer.models;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for Match model - tests constructors, default values, and field assignments.
 */
public class MatchTest {

    @Test
    public void constructor_default_createsEmptyMatch() {
        Match match = new Match();
        assertEquals(0, match.id);
        assertNull(match.team1Name);
        assertNull(match.team2Name);
        assertNull(match.matchType);
        assertNull(match.status);
        assertFalse(match.isLive);
        assertFalse(match.isCompleted);
    }

    @Test
    public void constructor_parameterized_setsFieldsCorrectly() {
        Match match = new Match(1, 2, "India", "Australia", "T20");
        assertEquals(1, match.team1Id);
        assertEquals(2, match.team2Id);
        assertEquals("India", match.team1Name);
        assertEquals("Australia", match.team2Name);
        assertEquals("T20", match.matchType);
        assertEquals("Not Started", match.status);
        assertTrue(match.createdAt > 0);
    }

    @Test
    public void match_setAllFields_fieldsArePersisted() {
        Match match = new Match();
        match.id = 10;
        match.team1Id = 1;
        match.team2Id = 2;
        match.team1Name = "CSK";
        match.team2Name = "MI";
        match.matchType = "T20";
        match.customOvers = 20;
        match.location = "Chennai";
        match.groundName = "Chepauk";
        match.matchDate = 1705276800000L;
        match.tossWinner = "CSK";
        match.battingFirst = "MI";
        match.isLive = true;
        match.isCompleted = false;
        match.winner = null;
        match.result = null;
        match.status = "Live";

        assertEquals(10, match.id);
        assertEquals("CSK", match.team1Name);
        assertEquals("MI", match.team2Name);
        assertEquals(20, match.customOvers);
        assertEquals("Chennai", match.location);
        assertEquals("Chepauk", match.groundName);
        assertEquals("CSK", match.tossWinner);
        assertEquals("MI", match.battingFirst);
        assertTrue(match.isLive);
        assertFalse(match.isCompleted);
        assertEquals("Live", match.status);
    }

    @Test
    public void match_completionState_setsCorrectly() {
        Match match = new Match(1, 2, "Team A", "Team B", "ODI");
        match.isLive = false;
        match.isCompleted = true;
        match.status = "Completed";
        match.result = "Team A won by 5 wickets";
        match.winner = "Team A";

        assertTrue(match.isCompleted);
        assertFalse(match.isLive);
        assertEquals("Completed", match.status);
        assertEquals("Team A won by 5 wickets", match.result);
        assertEquals("Team A", match.winner);
    }
}

