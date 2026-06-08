package com.cricket.scorer.models;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for Tournament and TournamentTeam models.
 */
public class TournamentTest {

    @Test
    public void tournament_defaultConstructor_createsEmpty() {
        Tournament tournament = new Tournament();
        assertEquals(0, tournament.id);
        assertNull(tournament.name);
        assertNull(tournament.status);
    }

    @Test
    public void tournament_parameterizedConstructor_setsFields() {
        Tournament tournament = new Tournament("IPL 2024", "Indian Premier League Season 17");
        assertEquals("IPL 2024", tournament.name);
        assertEquals("Indian Premier League Season 17", tournament.description);
        assertEquals("Upcoming", tournament.status);
        assertTrue(tournament.createdAt > 0);
    }

    @Test
    public void tournament_setAllFields_fieldsArePersisted() {
        Tournament t = new Tournament("World Cup", "ICC Cricket World Cup");
        t.id = 1;
        t.image = "worldcup.png";
        t.startDate = 1705276800000L;
        t.endDate = 1707955200000L;
        t.totalTeams = 10;
        t.format = "Knockout";
        t.status = "Ongoing";

        assertEquals(1, t.id);
        assertEquals("worldcup.png", t.image);
        assertEquals(10, t.totalTeams);
        assertEquals("Knockout", t.format);
        assertEquals("Ongoing", t.status);
    }

    @Test
    public void tournamentTeam_defaultConstructor_createsEmpty() {
        TournamentTeam tt = new TournamentTeam();
        assertEquals(0, tt.id);
        assertNull(tt.teamName);
    }

    @Test
    public void tournamentTeam_parameterizedConstructor_setsFields() {
        TournamentTeam tt = new TournamentTeam(1, 5, "India");
        assertEquals(1, tt.tournamentId);
        assertEquals(5, tt.teamId);
        assertEquals("India", tt.teamName);
        assertEquals(0, tt.matchesPlayed);
        assertEquals(0, tt.wins);
        assertEquals(0, tt.losses);
        assertEquals(0, tt.points);
        assertEquals(0.0, tt.netRunRate, 0.01);
    }

    @Test
    public void tournamentTeam_updatePointsTable_reflectsCorrectly() {
        TournamentTeam tt = new TournamentTeam(1, 1, "CSK");
        tt.matchesPlayed = 7;
        tt.wins = 5;
        tt.losses = 2;
        tt.points = 10;
        tt.netRunRate = 1.256;
        tt.position = 1;

        assertEquals(7, tt.matchesPlayed);
        assertEquals(5, tt.wins);
        assertEquals(2, tt.losses);
        assertEquals(10, tt.points);
        assertEquals(1.256, tt.netRunRate, 0.001);
        assertEquals(1, tt.position);
    }
}

