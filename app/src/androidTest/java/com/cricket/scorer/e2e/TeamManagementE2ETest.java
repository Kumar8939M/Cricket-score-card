package com.cricket.scorer.e2e;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.database.PlayerDao;
import com.cricket.scorer.database.TeamDao;
import com.cricket.scorer.models.Player;
import com.cricket.scorer.models.Team;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

/**
 * E2E Instrumented test for team and player management flows:
 * Create Team → Add Players → Edit Team → Delete Players → Delete Team.
 */
@RunWith(AndroidJUnit4.class)
public class TeamManagementE2ETest {

    private CricketScorerDatabase database;
    private TeamDao teamDao;
    private PlayerDao playerDao;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        database = Room.inMemoryDatabaseBuilder(context, CricketScorerDatabase.class)
                .allowMainThreadQueries()
                .build();
        teamDao = database.teamDao();
        playerDao = database.playerDao();
    }

    @After
    public void tearDown() {
        database.close();
    }

    @Test
    public void e2e_createTeamWithPlayers() {
        // Create team
        Team team = new Team("Mumbai Indians", "mi.png", "Rohit Sharma", 0);
        team.shortName = "MI";
        team.color = "#004BA0";
        long teamId = teamDao.insertTeam(team);

        assertTrue(teamId > 0);
        assertEquals(1, teamDao.getTeamCount());

        // Add 5 players
        playerDao.insertPlayer(new Player((int) teamId, "Rohit Sharma", "Batsman", 45, "Right-hand bat"));
        playerDao.insertPlayer(new Player((int) teamId, "Jasprit Bumrah", "Bowler", 93, "Right-arm fast"));
        playerDao.insertPlayer(new Player((int) teamId, "Suryakumar Yadav", "Batsman", 63, "Right-hand bat"));
        playerDao.insertPlayer(new Player((int) teamId, "Ishan Kishan", "Wicket-Keeper", 32, "Left-hand bat"));
        playerDao.insertPlayer(new Player((int) teamId, "Hardik Pandya", "All-rounder", 33, "Right-hand bat"));

        assertEquals(5, playerDao.getPlayerCountByTeam((int) teamId));

        // Verify players by team
        List<Player> players = playerDao.getPlayersByTeam((int) teamId);
        assertEquals(5, players.size());

        // Verify by role
        List<Player> batsmen = playerDao.getPlayersByTeamAndRole((int) teamId, "Batsman");
        assertEquals(2, batsmen.size());

        List<Player> bowlers = playerDao.getPlayersByTeamAndRole((int) teamId, "Bowler");
        assertEquals(1, bowlers.size());
    }

    @Test
    public void e2e_editTeam_updatesCorrectly() {
        Team team = new Team("CSK", "", "Dhoni", 0);
        team.shortName = "CSK";
        long teamId = teamDao.insertTeam(team);

        Team retrieved = teamDao.getTeamById((int) teamId);
        retrieved.captainName = "Ruturaj Gaikwad";
        retrieved.wins = 5;
        retrieved.losses = 2;
        retrieved.totalMatches = 7;
        teamDao.updateTeam(retrieved);

        Team updated = teamDao.getTeamById((int) teamId);
        assertEquals("Ruturaj Gaikwad", updated.captainName);
        assertEquals(5, updated.wins);
        assertEquals(2, updated.losses);
        assertEquals(7, updated.totalMatches);
    }

    @Test
    public void e2e_deleteTeamAndPlayers() {
        Team team = new Team("Delete Team", "", "Captain", 0);
        long teamId = teamDao.insertTeam(team);

        playerDao.insertPlayer(new Player((int) teamId, "Player 1", "Bat", 1, "R"));
        playerDao.insertPlayer(new Player((int) teamId, "Player 2", "Bowl", 2, "R"));

        assertEquals(2, playerDao.getPlayerCountByTeam((int) teamId));

        // Delete players first
        List<Player> players = playerDao.getPlayersByTeam((int) teamId);
        for (Player p : players) {
            playerDao.deletePlayer(p);
        }
        assertEquals(0, playerDao.getPlayerCountByTeam((int) teamId));

        // Delete team
        Team toDelete = teamDao.getTeamById((int) teamId);
        teamDao.deleteTeam(toDelete);
        assertNull(teamDao.getTeamById((int) teamId));
    }

    @Test
    public void e2e_searchTeams_findsCorrectResults() {
        teamDao.insertTeam(new Team("Mumbai Indians", "", "Rohit", 0));
        teamDao.insertTeam(new Team("Chennai Super Kings", "", "Dhoni", 0));
        teamDao.insertTeam(new Team("Royal Challengers Bangalore", "", "Kohli", 0));
        teamDao.insertTeam(new Team("Kolkata Knight Riders", "", "Shreyas", 0));

        assertEquals(4, teamDao.getTeamCount());

        // Search for "Mumbai"
        List<Team> mumbaiResults = teamDao.searchTeams("%Mumbai%");
        assertEquals(1, mumbaiResults.size());
        assertEquals("Mumbai Indians", mumbaiResults.get(0).teamName);

        // Search for "Kings" (should match CSK)
        List<Team> kingsResults = teamDao.searchTeams("%Kings%");
        assertEquals(1, kingsResults.size());

        // Search for "ers" (should match Riders and Challengers)
        List<Team> ersResults = teamDao.searchTeams("%ers%");
        assertEquals(2, ersResults.size());

        // Search for non-existent
        List<Team> noResults = teamDao.searchTeams("%XYZ%");
        assertEquals(0, noResults.size());
    }

    @Test
    public void e2e_multipleTeams_playersStaySeparated() {
        long team1Id = teamDao.insertTeam(new Team("Team A", "", "Cap A", 0));
        long team2Id = teamDao.insertTeam(new Team("Team B", "", "Cap B", 0));

        playerDao.insertPlayer(new Player((int) team1Id, "A1", "Bat", 1, "R"));
        playerDao.insertPlayer(new Player((int) team1Id, "A2", "Bowl", 2, "R"));
        playerDao.insertPlayer(new Player((int) team2Id, "B1", "Bat", 1, "L"));

        assertEquals(2, playerDao.getPlayerCountByTeam((int) team1Id));
        assertEquals(1, playerDao.getPlayerCountByTeam((int) team2Id));

        List<Player> allPlayers = playerDao.getAllPlayers();
        assertEquals(3, allPlayers.size());
    }

    @Test
    public void e2e_updatePlayerStats_afterMatch() {
        long teamId = teamDao.insertTeam(new Team("Test Team", "", "Cap", 0));

        Player player = new Player((int) teamId, "Star Player", "Batsman", 7, "Right");
        long playerId = playerDao.insertPlayer(player);

        Player p = playerDao.getPlayerById((int) playerId);
        p.totalRuns = 1500;
        p.totalWickets = 0;
        p.battingAverage = 45.5;
        p.strikeRate = 135.8;
        p.totalMatches = 50;
        p.totalHundreds = 5;
        playerDao.updatePlayer(p);

        Player updated = playerDao.getPlayerById((int) playerId);
        assertEquals(1500, updated.totalRuns);
        assertEquals(45.5, updated.battingAverage, 0.01);
        assertEquals(135.8, updated.strikeRate, 0.01);
        assertEquals(50, updated.totalMatches);
        assertEquals(5, updated.totalHundreds);
    }
}

