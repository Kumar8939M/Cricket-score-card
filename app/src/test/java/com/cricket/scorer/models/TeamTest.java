package com.cricket.scorer.models;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for Team model.
 */
public class TeamTest {

    @Test
    public void constructor_default_createsEmptyTeam() {
        Team team = new Team();
        assertEquals(0, team.id);
        assertNull(team.teamName);
        assertNull(team.captainName);
    }

    @Test
    public void constructor_parameterized_setsFieldsCorrectly() {
        Team team = new Team("Mumbai Indians", "mi_logo.png", "Rohit Sharma", 45);
        assertEquals("Mumbai Indians", team.teamName);
        assertEquals("mi_logo.png", team.logo);
        assertEquals("Rohit Sharma", team.captainName);
        assertEquals(45, team.captainId);
        assertEquals(0, team.totalMatches);
        assertEquals(0, team.wins);
        assertEquals(0, team.losses);
        assertTrue(team.createdAt > 0);
    }

    @Test
    public void team_updateStats_reflectsCorrectly() {
        Team team = new Team("CSK", "", "MS Dhoni", 7);
        team.totalMatches = 100;
        team.wins = 60;
        team.losses = 40;
        team.shortName = "CSK";
        team.color = "#FFC107";

        assertEquals(100, team.totalMatches);
        assertEquals(60, team.wins);
        assertEquals(40, team.losses);
        assertEquals("CSK", team.shortName);
        assertEquals("#FFC107", team.color);
    }
}

