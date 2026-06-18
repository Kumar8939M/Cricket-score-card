package com.cricket.scorer.e2e;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.cricket.scorer.database.BattingScorecardDao;
import com.cricket.scorer.database.BowlingScorecardDao;
import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.database.TournamentDao;
import com.cricket.scorer.database.TournamentTeamDao;
import com.cricket.scorer.models.BattingScorecard;
import com.cricket.scorer.models.BowlingScorecard;
import com.cricket.scorer.models.Tournament;
import com.cricket.scorer.models.TournamentTeam;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

/**
 * E2E Instrumented tests for Tournament management and Scorecard operations.
 */
@RunWith(AndroidJUnit4.class)
public class TournamentAndScorecardE2ETest {

    private CricketScorerDatabase database;
    private TournamentDao tournamentDao;
    private TournamentTeamDao tournamentTeamDao;
    private BattingScorecardDao battingScorecardDao;
    private BowlingScorecardDao bowlingScorecardDao;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        database = Room.inMemoryDatabaseBuilder(context, CricketScorerDatabase.class)
                .allowMainThreadQueries()
                .build();
        tournamentDao = database.tournamentDao();
        tournamentTeamDao = database.tournamentTeamDao();
        battingScorecardDao = database.battingScorecardDao();
        bowlingScorecardDao = database.bowlingScorecardDao();
    }

    @After
    public void tearDown() {
        database.close();
    }

    // ==================== Tournament CRUD ====================

    @Test
    public void createTournament_andRetrieveById() {
        Tournament tournament = new Tournament("IPL 2024", "Indian Premier League");
        tournament.format = "League";
        tournament.totalTeams = 10;
        long id = tournamentDao.insertTournament(tournament);

        Tournament retrieved = tournamentDao.getTournamentById((int) id);
        assertNotNull(retrieved);
        assertEquals("IPL 2024", retrieved.name);
        assertEquals("Upcoming", retrieved.status);
        assertEquals("League", retrieved.format);
    }

    @Test
    public void getTournamentsByStatus() {
        Tournament t1 = new Tournament("T1", "Desc");
        t1.status = "Upcoming";
        tournamentDao.insertTournament(t1);

        Tournament t2 = new Tournament("T2", "Desc");
        t2.status = "Ongoing";
        tournamentDao.insertTournament(t2);

        Tournament t3 = new Tournament("T3", "Desc");
        t3.status = "Completed";
        tournamentDao.insertTournament(t3);

        assertEquals(1, tournamentDao.getUpcomingTournaments().size());
        assertEquals(1, tournamentDao.getOngoingTournaments().size());
        assertEquals(1, tournamentDao.getCompletedTournaments().size());
        assertEquals(3, tournamentDao.getAllTournaments().size());
    }

    @Test
    public void updateTournament_statusChange() {
        Tournament t = new Tournament("World Cup", "ICC");
        t.status = "Upcoming";
        long id = tournamentDao.insertTournament(t);

        Tournament retrieved = tournamentDao.getTournamentById((int) id);
        retrieved.status = "Ongoing";
        retrieved.startDate = System.currentTimeMillis();
        tournamentDao.updateTournament(retrieved);

        Tournament updated = tournamentDao.getTournamentById((int) id);
        assertEquals("Ongoing", updated.status);
        assertTrue(updated.startDate > 0);
    }

    @Test
    public void deleteTournament_removesFromDatabase() {
        Tournament t = new Tournament("Delete Me", "Desc");
        long id = tournamentDao.insertTournament(t);

        Tournament retrieved = tournamentDao.getTournamentById((int) id);
        tournamentDao.deleteTournament(retrieved);

        assertNull(tournamentDao.getTournamentById((int) id));
    }

    // ==================== Tournament Teams / Points Table ====================

    @Test
    public void e2e_tournamentPointsTable() {
        // Create tournament
        Tournament tournament = new Tournament("Test League", "League format");
        tournament.format = "League";
        tournament.totalTeams = 4;
        tournament.status = "Ongoing";
        long tournamentId = tournamentDao.insertTournament(tournament);

        // Add 4 teams
        tournamentTeamDao.insertTournamentTeam(new TournamentTeam((int) tournamentId, 1, "India"));
        tournamentTeamDao.insertTournamentTeam(new TournamentTeam((int) tournamentId, 2, "Australia"));
        tournamentTeamDao.insertTournamentTeam(new TournamentTeam((int) tournamentId, 3, "England"));
        tournamentTeamDao.insertTournamentTeam(new TournamentTeam((int) tournamentId, 4, "South Africa"));

        assertEquals(4, tournamentTeamDao.getTournamentTeamCount((int) tournamentId));

        // Update points table
        TournamentTeam india = tournamentTeamDao.getTournamentTeam((int) tournamentId, 1);
        india.matchesPlayed = 3;
        india.wins = 3;
        india.losses = 0;
        india.points = 6;
        india.netRunRate = 1.5;
        india.position = 1;
        tournamentTeamDao.updateTournamentTeam(india);

        TournamentTeam aus = tournamentTeamDao.getTournamentTeam((int) tournamentId, 2);
        aus.matchesPlayed = 3;
        aus.wins = 2;
        aus.losses = 1;
        aus.points = 4;
        aus.netRunRate = 0.8;
        aus.position = 2;
        tournamentTeamDao.updateTournamentTeam(aus);

        // Get points table (sorted by points DESC, NRR DESC)
        List<TournamentTeam> pointsTable = tournamentTeamDao.getTournamentPointsTable((int) tournamentId);
        assertEquals(4, pointsTable.size());
        assertEquals("India", pointsTable.get(0).teamName);
        assertEquals(6, pointsTable.get(0).points);
        assertEquals("Australia", pointsTable.get(1).teamName);
    }

    // ==================== Batting Scorecard ====================

    @Test
    public void battingScorecard_insertAndRetrieve() {
        BattingScorecard bs = new BattingScorecard(1, 1, 10, "Virat Kohli");
        bs.runs = 71;
        bs.ballsFaced = 50;
        bs.fours = 6;
        bs.sixes = 3;
        bs.strikeRate = (71.0 * 100) / 50;
        bs.isOut = true;
        bs.outType = "Caught";
        bs.bowledBy = "Starc";
        bs.caughtBy = "Smith";
        battingScorecardDao.insertBattingScorecard(bs);

        List<BattingScorecard> scorecard = battingScorecardDao.getBattingScorecardByInning(1);
        assertEquals(1, scorecard.size());
        assertEquals("Virat Kohli", scorecard.get(0).playerName);
        assertEquals(71, scorecard.get(0).runs);
        assertTrue(scorecard.get(0).isOut);
    }

    @Test
    public void battingScorecard_multiplePlayersInInning() {
        battingScorecardDao.insertBattingScorecard(createBattingEntry(1, 1, "Rohit", 45));
        battingScorecardDao.insertBattingScorecard(createBattingEntry(1, 2, "Kohli", 82));
        battingScorecardDao.insertBattingScorecard(createBattingEntry(1, 3, "Rahul", 30));

        List<BattingScorecard> scorecard = battingScorecardDao.getBattingScorecardByInning(1);
        assertEquals(3, scorecard.size());
        // Sorted by runs DESC
        assertEquals("Kohli", scorecard.get(0).playerName);
        assertEquals("Rohit", scorecard.get(1).playerName);
        assertEquals("Rahul", scorecard.get(2).playerName);
    }

    @Test
    public void battingScorecard_playerStats_acrossMatches() {
        // Player 10 plays in match 1 and match 2
        BattingScorecard match1 = new BattingScorecard(1, 1, 10, "Player X");
        match1.runs = 50;
        battingScorecardDao.insertBattingScorecard(match1);

        BattingScorecard match2 = new BattingScorecard(3, 2, 10, "Player X");
        match2.runs = 75;
        battingScorecardDao.insertBattingScorecard(match2);

        List<BattingScorecard> stats = battingScorecardDao.getPlayerBattingStats(10);
        assertEquals(2, stats.size());
    }

    // ==================== Bowling Scorecard ====================

    @Test
    public void bowlingScorecard_insertAndRetrieve() {
        BowlingScorecard bs = new BowlingScorecard(1, 1, 20, "Bumrah");
        bs.overs = 4;
        bs.balls = 24;
        bs.maidens = 2;
        bs.runsConceded = 18;
        bs.wickets = 3;
        bs.economy = 4.5;
        bs.wides = 1;
        bs.noBalls = 0;
        bowlingScorecardDao.insertBowlingScorecard(bs);

        List<BowlingScorecard> scorecard = bowlingScorecardDao.getBowlingScorecardByInning(1);
        assertEquals(1, scorecard.size());
        assertEquals("Bumrah", scorecard.get(0).playerName);
        assertEquals(3, scorecard.get(0).wickets);
    }

    @Test
    public void bowlingScorecard_multipleBowlersInInning() {
        bowlingScorecardDao.insertBowlingScorecard(createBowlingEntry(1, 1, "Bumrah", 3));
        bowlingScorecardDao.insertBowlingScorecard(createBowlingEntry(1, 2, "Shami", 2));
        bowlingScorecardDao.insertBowlingScorecard(createBowlingEntry(1, 3, "Siraj", 1));

        List<BowlingScorecard> scorecard = bowlingScorecardDao.getBowlingScorecardByInning(1);
        assertEquals(3, scorecard.size());
        // Sorted by wickets DESC
        assertEquals("Bumrah", scorecard.get(0).playerName);
    }

    @Test
    public void bowlingScorecard_playerStats_acrossMatches() {
        BowlingScorecard m1 = new BowlingScorecard(1, 1, 20, "Bowler Y");
        m1.wickets = 3;
        bowlingScorecardDao.insertBowlingScorecard(m1);

        BowlingScorecard m2 = new BowlingScorecard(3, 2, 20, "Bowler Y");
        m2.wickets = 2;
        bowlingScorecardDao.insertBowlingScorecard(m2);

        List<BowlingScorecard> stats = bowlingScorecardDao.getPlayerBowlingStats(20);
        assertEquals(2, stats.size());
    }

    // ==================== E2E: Full Scorecard for a Match ====================

    @Test
    public void e2e_fullScorecardForMatch() {
        // Create batting scorecard for inning 1
        battingScorecardDao.insertBattingScorecard(createBattingEntry(1, 1, "Opener 1", 65));
        battingScorecardDao.insertBattingScorecard(createBattingEntry(1, 2, "Opener 2", 35));
        battingScorecardDao.insertBattingScorecard(createBattingEntry(1, 3, "Middle Order", 42));

        // Create bowling scorecard for inning 1
        bowlingScorecardDao.insertBowlingScorecard(createBowlingEntry(1, 10, "Fast Bowler", 2));
        bowlingScorecardDao.insertBowlingScorecard(createBowlingEntry(1, 11, "Spinner", 3));

        // Verify inning 1 scorecard
        List<BattingScorecard> batting = battingScorecardDao.getBattingScorecardByInning(1);
        assertEquals(3, batting.size());

        List<BowlingScorecard> bowling = bowlingScorecardDao.getBowlingScorecardByInning(1);
        assertEquals(2, bowling.size());

        // Match-level scorecard
        List<BattingScorecard> matchBatting = battingScorecardDao.getBattingScorecardByMatch(1);
        assertEquals(3, matchBatting.size());

        List<BowlingScorecard> matchBowling = bowlingScorecardDao.getBowlingScorecardByMatch(1);
        assertEquals(2, matchBowling.size());
    }

    // ==================== Helpers ====================

    private BattingScorecard createBattingEntry(int inningId, int playerId, String name, int runs) {
        BattingScorecard bs = new BattingScorecard(inningId, 1, playerId, name);
        bs.runs = runs;
        bs.ballsFaced = runs + 10;
        return bs;
    }

    private BowlingScorecard createBowlingEntry(int inningId, int playerId, String name, int wickets) {
        BowlingScorecard bs = new BowlingScorecard(inningId, 1, playerId, name);
        bs.wickets = wickets;
        bs.overs = 4;
        bs.balls = 24;
        bs.runsConceded = 30;
        return bs;
    }
}

