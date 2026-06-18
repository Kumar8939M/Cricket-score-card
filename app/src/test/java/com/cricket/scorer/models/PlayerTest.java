package com.cricket.scorer.models;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for Player model.
 */
public class PlayerTest {

    @Test
    public void constructor_default_createsEmptyPlayer() {
        Player player = new Player();
        assertEquals(0, player.id);
        assertNull(player.playerName);
        assertNull(player.role);
    }

    @Test
    public void constructor_parameterized_setsFieldsCorrectly() {
        Player player = new Player(1, "Virat Kohli", "Batsman", 18, "Right-hand bat");
        assertEquals(1, player.teamId);
        assertEquals("Virat Kohli", player.playerName);
        assertEquals("Batsman", player.role);
        assertEquals(18, player.jerseyNumber);
        assertEquals("Right-hand bat", player.playingStyle);
        assertEquals(0, player.totalRuns);
        assertEquals(0, player.totalWickets);
        assertEquals("", player.country);
        assertEquals("", player.countryFlag);
        assertEquals(0, player.rankingPoints);
        assertEquals(0, player.rankChange);
        assertEquals(0, player.ranking);
        assertEquals(0, player.totalMatches);
        assertEquals(0, player.totalHundreds);
    }

    @Test
    public void player_setAllFields_fieldsArePersisted() {
        Player player = new Player(1, "MS Dhoni", "Wicket-Keeper", 7, "Right-hand bat");
        player.totalRuns = 10773;
        player.totalWickets = 0;
        player.battingAverage = 50.57;
        player.strikeRate = 87.56;
        player.country = "IND";
        player.countryFlag = "\uD83C\uDDEE\uD83C\uDDF3";
        player.rankingPoints = 750;
        player.rankChange = 5;
        player.ranking = 1;
        player.totalMatches = 350;
        player.totalHundreds = 10;

        assertEquals(10773, player.totalRuns);
        assertEquals(50.57, player.battingAverage, 0.01);
        assertEquals(87.56, player.strikeRate, 0.01);
        assertEquals("IND", player.country);
        assertEquals(750, player.rankingPoints);
        assertEquals(5, player.rankChange);
        assertEquals(1, player.ranking);
        assertEquals(350, player.totalMatches);
        assertEquals(10, player.totalHundreds);
    }

    @Test
    public void player_bowlerFields_setCorrectly() {
        Player player = new Player(2, "Jasprit Bumrah", "Bowler", 93, "Right-arm fast");
        player.totalWickets = 300;
        player.bowlingAverage = 22.5;
        player.economy = 4.5;

        assertEquals(300, player.totalWickets);
        assertEquals(22.5, player.bowlingAverage, 0.01);
        assertEquals(4.5, player.economy, 0.01);
    }
}

