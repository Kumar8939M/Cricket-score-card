package com.cricket.scorer.e2e;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.cricket.scorer.database.BallDao;
import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.database.InningDao;
import com.cricket.scorer.database.MatchDao;
import com.cricket.scorer.database.TeamDao;
import com.cricket.scorer.models.Ball;
import com.cricket.scorer.models.Inning;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.models.Team;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

/**
 * E2E Instrumented test simulating the complete match scoring flow:
 * Create Teams → Create Match → First Innings Scoring → Second Innings → Match Completion.
 * Validates database state at every step.
 */
@RunWith(AndroidJUnit4.class)
public class MatchScoringE2ETest {

    private CricketScorerDatabase database;
    private MatchDao matchDao;
    private InningDao inningDao;
    private BallDao ballDao;
    private TeamDao teamDao;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        database = Room.inMemoryDatabaseBuilder(context, CricketScorerDatabase.class)
                .allowMainThreadQueries()
                .build();
        matchDao = database.matchDao();
        inningDao = database.inningDao();
        ballDao = database.ballDao();
        teamDao = database.teamDao();
    }

    @After
    public void tearDown() {
        database.close();
    }

    @Test
    public void e2e_completeT20Match_IndiaVsAustralia() {
        // ===== STEP 1: Create Teams =====
        Team india = new Team("India", "", "Rohit Sharma", 0);
        india.shortName = "IND";
        long indiaId = teamDao.insertTeam(india);

        Team australia = new Team("Australia", "", "Pat Cummins", 0);
        australia.shortName = "AUS";
        long ausId = teamDao.insertTeam(australia);

        assertEquals(2, teamDao.getTeamCount());

        // ===== STEP 2: Create Match =====
        Match match = new Match((int) indiaId, (int) ausId, "India", "Australia", "T20");
        match.customOvers = 20;
        match.location = "Melbourne";
        match.groundName = "MCG";
        match.tossWinner = "India";
        match.battingFirst = "India";
        match.isLive = true;
        match.status = "Live";
        match.matchDate = System.currentTimeMillis();
        long matchId = matchDao.insertMatch(match);

        assertTrue(matchId > 0);
        assertEquals(1, matchDao.getLiveMatchCount());
        assertEquals(0, matchDao.getCompletedMatches().size());

        // ===== STEP 3: First Innings - India Bats =====
        Inning inning1 = new Inning((int) matchId, (int) indiaId, "India");
        long inning1Id = inningDao.insertInning(inning1);

        // Simulate 2 overs of scoring
        int inn1Runs = 0;
        int inn1Wickets = 0;
        int inn1Balls = 0;

        // Over 1: 4, 0, 1, W, 6, 2 = 13 runs, 1 wicket
        int[] over1Runs = {4, 0, 1, 0, 6, 2};
        boolean[] over1Wickets = {false, false, false, true, false, false};

        for (int i = 0; i < 6; i++) {
            Ball ball = new Ball((int) inning1Id, (int) matchId, 1, i + 1, 0, 0);
            ball.runs = over1Runs[i];
            ball.ballType = "Normal";
            ball.isWicket = over1Wickets[i];
            ball.batsmanName = "Batsman " + (i % 2 + 1);
            ball.bowlerName = "Starc";
            ball.createdAt = System.currentTimeMillis();
            ballDao.insertBall(ball);
            inn1Runs += over1Runs[i];
            if (over1Wickets[i]) inn1Wickets++;
            inn1Balls++;
        }

        assertEquals(13, inn1Runs);
        assertEquals(1, inn1Wickets);
        assertEquals(6, inn1Balls);

        // Over 2: Wide, 1, 4, 0, NoBall, 0, 6, 0 = 12 runs
        // (Wide and NoBall are not legal deliveries, so we need 6 legal + extras)
        Ball wideBall = new Ball((int) inning1Id, (int) matchId, 2, 0, 0, 0);
        wideBall.runs = 1;
        wideBall.ballType = "Wide";
        wideBall.batsmanName = "Batsman 1";
        wideBall.bowlerName = "Cummins";
        ballDao.insertBall(wideBall);
        inn1Runs += 1; // Extra

        int[] over2Runs = {1, 4, 0, 0, 6, 0};
        for (int i = 0; i < 6; i++) {
            Ball ball = new Ball((int) inning1Id, (int) matchId, 2, i + 1, 0, 0);
            ball.runs = over2Runs[i];
            ball.ballType = "Normal";
            ball.batsmanName = "Batsman " + (i % 2 + 1);
            ball.bowlerName = "Cummins";
            ballDao.insertBall(ball);
            inn1Runs += over2Runs[i];
            inn1Balls++;
        }

        Ball noBall = new Ball((int) inning1Id, (int) matchId, 2, 0, 0, 0);
        noBall.runs = 1;
        noBall.ballType = "No Ball";
        noBall.batsmanName = "Batsman 1";
        noBall.bowlerName = "Cummins";
        ballDao.insertBall(noBall);
        inn1Runs += 1;

        assertEquals(26, inn1Runs); // 13 + 1(wide) + 11 + 1(nb)
        assertEquals(12, inn1Balls);

        // Complete first innings
        Inning inn1Retrieved = inningDao.getInningById((int) inning1Id);
        inn1Retrieved.totalRuns = inn1Runs;
        inn1Retrieved.totalWickets = inn1Wickets;
        inn1Retrieved.totalBalls = inn1Balls;
        inn1Retrieved.extras = 2; // 1 wide + 1 no ball
        inn1Retrieved.isCompleted = true;
        inningDao.updateInning(inn1Retrieved);

        Inning completedInn1 = inningDao.getInningById((int) inning1Id);
        assertTrue(completedInn1.isCompleted);
        assertEquals(26, completedInn1.totalRuns);

        // ===== STEP 4: Second Innings - Australia Chases =====
        Inning inning2 = new Inning((int) matchId, (int) ausId, "Australia");
        long inning2Id = inningDao.insertInning(inning2);

        // Simulate Australia scoring 27 (chasing 27) - they win!
        int inn2Runs = 0;
        int inn2Wickets = 0;

        // Over 1: 6, 4, 4, 6, 4, 4 = 28 runs
        int[] chaseRuns = {6, 4, 4, 6, 4, 4};
        for (int i = 0; i < 6; i++) {
            Ball ball = new Ball((int) inning2Id, (int) matchId, 1, i + 1, 0, 0);
            ball.runs = chaseRuns[i];
            ball.ballType = "Normal";
            ball.batsmanName = "Warner";
            ball.bowlerName = "Bumrah";
            ballDao.insertBall(ball);
            inn2Runs += chaseRuns[i];
        }

        assertEquals(28, inn2Runs);
        assertTrue(inn2Runs > inn1Runs); // Target chased!

        // Complete second innings
        Inning inn2Retrieved = inningDao.getInningById((int) inning2Id);
        inn2Retrieved.totalRuns = inn2Runs;
        inn2Retrieved.totalWickets = inn2Wickets;
        inn2Retrieved.totalBalls = 6;
        inn2Retrieved.isCompleted = true;
        inningDao.updateInning(inn2Retrieved);

        // ===== STEP 5: Complete Match =====
        String result = "Australia won by 10 wickets";

        Match liveMatch = matchDao.getMatchById((int) matchId);
        liveMatch.isLive = false;
        liveMatch.isCompleted = true;
        liveMatch.status = "Completed";
        liveMatch.result = result;
        liveMatch.winner = "Australia";
        matchDao.updateMatch(liveMatch);

        // ===== STEP 6: Verify Final State =====
        Match finalMatch = matchDao.getMatchById((int) matchId);
        assertFalse(finalMatch.isLive);
        assertTrue(finalMatch.isCompleted);
        assertEquals("Completed", finalMatch.status);
        assertEquals("Australia won by 10 wickets", finalMatch.result);
        assertEquals("Australia", finalMatch.winner);

        // Verify innings
        List<Inning> matchInnings = inningDao.getInningsByMatch((int) matchId);
        assertEquals(2, matchInnings.size());

        // Verify all balls are recorded
        List<Ball> inn1Balls_list = ballDao.getBallsByInning((int) inning1Id);
        assertTrue(inn1Balls_list.size() > 0);

        List<Ball> inn2Balls_list = ballDao.getBallsByInning((int) inning2Id);
        assertEquals(6, inn2Balls_list.size());

        // Verify no live matches remain
        assertEquals(0, matchDao.getLiveMatchCount());
        assertEquals(1, matchDao.getCompletedMatches().size());
    }

    @Test
    public void e2e_matchTied_scenario() {
        // Create match
        Match match = new Match(1, 2, "Team A", "Team B", "T20");
        match.customOvers = 5;
        match.status = "Live";
        match.isLive = true;
        match.battingFirst = "Team A";
        long matchId = matchDao.insertMatch(match);

        // First innings: 50 runs
        Inning inn1 = new Inning((int) matchId, 1, "Team A");
        long inn1Id = inningDao.insertInning(inn1);

        Inning inn1Updated = inningDao.getInningById((int) inn1Id);
        inn1Updated.totalRuns = 50;
        inn1Updated.totalWickets = 3;
        inn1Updated.totalBalls = 30;
        inn1Updated.isCompleted = true;
        inningDao.updateInning(inn1Updated);

        // Second innings: also 50 runs (tied)
        Inning inn2 = new Inning((int) matchId, 2, "Team B");
        long inn2Id = inningDao.insertInning(inn2);

        Inning inn2Updated = inningDao.getInningById((int) inn2Id);
        inn2Updated.totalRuns = 50;
        inn2Updated.totalWickets = 8;
        inn2Updated.totalBalls = 30;
        inn2Updated.isCompleted = true;
        inningDao.updateInning(inn2Updated);

        // Complete match as tied
        Match m = matchDao.getMatchById((int) matchId);
        m.isLive = false;
        m.isCompleted = true;
        m.status = "Completed";
        m.result = "Match Tied!";
        m.winner = "Tie";
        matchDao.updateMatch(m);

        Match finalMatch = matchDao.getMatchById((int) matchId);
        assertEquals("Match Tied!", finalMatch.result);
        assertEquals("Tie", finalMatch.winner);
    }

    @Test
    public void e2e_allOutScenario_battingTeamLoses() {
        Match match = new Match(1, 2, "Weak Team", "Strong Team", "T20");
        match.customOvers = 20;
        match.status = "Live";
        match.isLive = true;
        match.battingFirst = "Strong Team";
        long matchId = matchDao.insertMatch(match);

        // First innings: Strong Team scores 200
        Inning inn1 = new Inning((int) matchId, 2, "Strong Team");
        long inn1Id = inningDao.insertInning(inn1);
        Inning inn1U = inningDao.getInningById((int) inn1Id);
        inn1U.totalRuns = 200;
        inn1U.totalWickets = 5;
        inn1U.totalBalls = 120;
        inn1U.isCompleted = true;
        inningDao.updateInning(inn1U);

        // Second innings: Weak Team all out for 80
        Inning inn2 = new Inning((int) matchId, 1, "Weak Team");
        long inn2Id = inningDao.insertInning(inn2);

        // Record 10 wickets
        for (int i = 0; i < 10; i++) {
            Ball ball = new Ball((int) inn2Id, (int) matchId, i + 1, 1, 0, 0);
            ball.runs = 0;
            ball.isWicket = true;
            ball.wicketType = "Bowled";
            ball.ballType = "Normal";
            ball.batsmanName = "Batsman " + (i + 1);
            ball.bowlerName = "Bowler";
            ballDao.insertBall(ball);
        }

        assertEquals(10, ballDao.getWicketCount((int) inn2Id));

        Inning inn2U = inningDao.getInningById((int) inn2Id);
        inn2U.totalRuns = 80;
        inn2U.totalWickets = 10;
        inn2U.totalBalls = 60;
        inn2U.isCompleted = true;
        inningDao.updateInning(inn2U);

        // Complete match
        Match m = matchDao.getMatchById((int) matchId);
        m.isLive = false;
        m.isCompleted = true;
        m.status = "Completed";
        m.result = "Strong Team won by 120 runs";
        m.winner = "Strong Team";
        matchDao.updateMatch(m);

        Match finalMatch = matchDao.getMatchById((int) matchId);
        assertEquals("Strong Team won by 120 runs", finalMatch.result);
    }

    @Test
    public void e2e_undoBall_databaseReflectsRemoval() {
        Match match = new Match(1, 2, "A", "B", "T20");
        match.status = "Live";
        long matchId = matchDao.insertMatch(match);

        Inning inning = new Inning((int) matchId, 1, "A");
        long inningId = inningDao.insertInning(inning);

        // Add 3 balls
        for (int i = 1; i <= 3; i++) {
            Ball ball = new Ball((int) inningId, (int) matchId, 1, i, 0, 0);
            ball.runs = i;
            ball.ballType = "Normal";
            ballDao.insertBall(ball);
        }

        List<Ball> balls = ballDao.getBallsByInning((int) inningId);
        assertEquals(3, balls.size());

        // Undo last ball
        Ball lastBall = ballDao.getLastBall((int) inningId);
        assertNotNull(lastBall);
        assertEquals(3, lastBall.runs);

        ballDao.undoLastBall(lastBall.id);

        List<Ball> afterUndo = ballDao.getBallsByInning((int) inningId);
        assertEquals(2, afterUndo.size());

        Ball newLast = ballDao.getLastBall((int) inningId);
        assertEquals(2, newLast.runs);
    }
}

