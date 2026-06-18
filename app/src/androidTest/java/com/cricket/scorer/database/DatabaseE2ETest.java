package com.cricket.scorer.database;

import android.content.Context;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.cricket.scorer.models.Ball;
import com.cricket.scorer.models.Inning;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.models.Player;
import com.cricket.scorer.models.Team;
import com.cricket.scorer.models.User;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Instrumented E2E tests for the Room database layer.
 * Tests all CRUD operations across all DAOs.
 */
@RunWith(AndroidJUnit4.class)
public class DatabaseE2ETest {

    private CricketScorerDatabase database;
    private UserDao userDao;
    private TeamDao teamDao;
    private PlayerDao playerDao;
    private MatchDao matchDao;
    private InningDao inningDao;
    private BallDao ballDao;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        database = Room.inMemoryDatabaseBuilder(context, CricketScorerDatabase.class)
                .allowMainThreadQueries()
                .build();
        userDao = database.userDao();
        teamDao = database.teamDao();
        playerDao = database.playerDao();
        matchDao = database.matchDao();
        inningDao = database.inningDao();
        ballDao = database.ballDao();
    }

    @After
    public void tearDown() {
        database.close();
    }

    // ==================== User CRUD ====================

    @Test
    public void insertUser_andRetrieveById() {
        User user = new User("test@example.com", "9876543210", "Test User");
        user.password = "password123";
        user.loginMethod = "email";
        long id = userDao.insertUser(user);

        User retrieved = userDao.getUserById((int) id);
        assertNotNull(retrieved);
        assertEquals("test@example.com", retrieved.email);
        assertEquals("Test User", retrieved.name);
        assertEquals("password123", retrieved.password);
    }

    @Test
    public void getUserByEmail_returnsCorrectUser() {
        User user = new User("find@test.com", "1234567890", "Find Me");
        user.password = "pass123";
        userDao.insertUser(user);

        User found = userDao.getUserByEmail("find@test.com");
        assertNotNull(found);
        assertEquals("Find Me", found.name);
    }

    @Test
    public void getUserByEmail_nonExistent_returnsNull() {
        User found = userDao.getUserByEmail("nonexistent@test.com");
        assertNull(found);
    }

    @Test
    public void updateUser_changesArePersisted() {
        User user = new User("update@test.com", "1111111111", "Original");
        user.password = "pass";
        long id = userDao.insertUser(user);

        User retrieved = userDao.getUserById((int) id);
        retrieved.name = "Updated Name";
        retrieved.lastLogin = System.currentTimeMillis();
        userDao.updateUser(retrieved);

        User updated = userDao.getUserById((int) id);
        assertEquals("Updated Name", updated.name);
        assertTrue(updated.lastLogin > 0);
    }

    @Test
    public void deleteUser_removesFromDatabase() {
        User user = new User("delete@test.com", "2222222222", "Delete Me");
        user.password = "pass";
        long id = userDao.insertUser(user);

        User retrieved = userDao.getUserById((int) id);
        userDao.deleteUser(retrieved);

        User deleted = userDao.getUserById((int) id);
        assertNull(deleted);
    }

    @Test
    public void getAllUsers_returnsAllInserted() {
        userDao.insertUser(createUser("a@test.com", "User A"));
        userDao.insertUser(createUser("b@test.com", "User B"));
        userDao.insertUser(createUser("c@test.com", "User C"));

        List<User> users = userDao.getAllUsers();
        assertEquals(3, users.size());
    }

    // ==================== Team CRUD ====================

    @Test
    public void insertTeam_andRetrieveById() {
        Team team = new Team("Mumbai Indians", "mi.png", "Rohit Sharma", 45);
        team.shortName = "MI";
        long id = teamDao.insertTeam(team);

        Team retrieved = teamDao.getTeamById((int) id);
        assertNotNull(retrieved);
        assertEquals("Mumbai Indians", retrieved.teamName);
        assertEquals("Rohit Sharma", retrieved.captainName);
        assertEquals("MI", retrieved.shortName);
    }

    @Test
    public void getAllTeams_returnsAll() {
        teamDao.insertTeam(new Team("CSK", "", "Dhoni", 7));
        teamDao.insertTeam(new Team("MI", "", "Rohit", 45));

        List<Team> teams = teamDao.getAllTeams();
        assertEquals(2, teams.size());
    }

    @Test
    public void searchTeams_returnsMatchingTeams() {
        teamDao.insertTeam(new Team("Mumbai Indians", "", "Rohit", 45));
        teamDao.insertTeam(new Team("Chennai Super Kings", "", "Dhoni", 7));

        List<Team> results = teamDao.searchTeams("%Mumbai%");
        assertEquals(1, results.size());
        assertEquals("Mumbai Indians", results.get(0).teamName);
    }

    @Test
    public void deleteTeam_removesFromDatabase() {
        Team team = new Team("Delete Team", "", "Captain", 0);
        long id = teamDao.insertTeam(team);

        Team retrieved = teamDao.getTeamById((int) id);
        teamDao.deleteTeam(retrieved);

        Team deleted = teamDao.getTeamById((int) id);
        assertNull(deleted);
    }

    @Test
    public void getTeamCount_returnsCorrectCount() {
        assertEquals(0, teamDao.getTeamCount());
        teamDao.insertTeam(new Team("Team1", "", "Cap1", 0));
        teamDao.insertTeam(new Team("Team2", "", "Cap2", 0));
        assertEquals(2, teamDao.getTeamCount());
    }

    // ==================== Player CRUD ====================

    @Test
    public void insertPlayer_andRetrieveById() {
        Player player = new Player(1, "Virat Kohli", "Batsman", 18, "Right-hand bat");
        long id = playerDao.insertPlayer(player);

        Player retrieved = playerDao.getPlayerById((int) id);
        assertNotNull(retrieved);
        assertEquals("Virat Kohli", retrieved.playerName);
        assertEquals("Batsman", retrieved.role);
    }

    @Test
    public void getPlayersByTeam_returnsOnlyTeamPlayers() {
        playerDao.insertPlayer(new Player(1, "Player A", "Batsman", 1, "Right"));
        playerDao.insertPlayer(new Player(1, "Player B", "Bowler", 2, "Right"));
        playerDao.insertPlayer(new Player(2, "Player C", "All-rounder", 3, "Left"));

        List<Player> team1Players = playerDao.getPlayersByTeam(1);
        assertEquals(2, team1Players.size());

        List<Player> team2Players = playerDao.getPlayersByTeam(2);
        assertEquals(1, team2Players.size());
    }

    @Test
    public void getPlayersByTeamAndRole_filters() {
        playerDao.insertPlayer(new Player(1, "Bat1", "Batsman", 1, "Right"));
        playerDao.insertPlayer(new Player(1, "Bowl1", "Bowler", 11, "Right"));
        playerDao.insertPlayer(new Player(1, "Bat2", "Batsman", 2, "Left"));

        List<Player> batsmen = playerDao.getPlayersByTeamAndRole(1, "Batsman");
        assertEquals(2, batsmen.size());

        List<Player> bowlers = playerDao.getPlayersByTeamAndRole(1, "Bowler");
        assertEquals(1, bowlers.size());
    }

    @Test
    public void getPlayerCountByTeam_returnsCorrectCount() {
        playerDao.insertPlayer(new Player(5, "P1", "Bat", 1, "R"));
        playerDao.insertPlayer(new Player(5, "P2", "Bowl", 2, "R"));
        assertEquals(2, playerDao.getPlayerCountByTeam(5));
        assertEquals(0, playerDao.getPlayerCountByTeam(99));
    }

    // ==================== Match CRUD ====================

    @Test
    public void insertMatch_andRetrieveById() {
        Match match = new Match(1, 2, "India", "Australia", "T20");
        match.customOvers = 20;
        match.location = "Mumbai";
        match.status = "Live";
        match.isLive = true;
        long id = matchDao.insertMatch(match);

        Match retrieved = matchDao.getMatchById((int) id);
        assertNotNull(retrieved);
        assertEquals("India", retrieved.team1Name);
        assertEquals("Australia", retrieved.team2Name);
        assertEquals("T20", retrieved.matchType);
        assertEquals(20, retrieved.customOvers);
        assertEquals("Live", retrieved.status);
    }

    @Test
    public void getLiveMatches_returnsOnlyLive() {
        Match live1 = new Match(1, 2, "A", "B", "T20");
        live1.status = "Live";
        live1.isLive = true;
        matchDao.insertMatch(live1);

        Match completed = new Match(3, 4, "C", "D", "ODI");
        completed.status = "Completed";
        completed.isCompleted = true;
        matchDao.insertMatch(completed);

        List<Match> liveMatches = matchDao.getLiveMatches();
        assertEquals(1, liveMatches.size());
        assertEquals("A", liveMatches.get(0).team1Name);
    }

    @Test
    public void getCompletedMatches_returnsOnlyCompleted() {
        Match live = new Match(1, 2, "A", "B", "T20");
        live.status = "Live";
        matchDao.insertMatch(live);

        Match comp = new Match(3, 4, "C", "D", "ODI");
        comp.status = "Completed";
        matchDao.insertMatch(comp);

        List<Match> completed = matchDao.getCompletedMatches();
        assertEquals(1, completed.size());
        assertEquals("C", completed.get(0).team1Name);
    }

    @Test
    public void getMatchesByTeam_returnsCorrectMatches() {
        Match m1 = new Match(1, 2, "A", "B", "T20");
        m1.team1Id = 1;
        m1.team2Id = 2;
        matchDao.insertMatch(m1);

        Match m2 = new Match(3, 1, "C", "A", "ODI");
        m2.team1Id = 3;
        m2.team2Id = 1;
        matchDao.insertMatch(m2);

        List<Match> team1Matches = matchDao.getMatchesByTeam(1);
        assertEquals(2, team1Matches.size());
    }

    @Test
    public void getLiveMatchCount_returnsCorrect() {
        Match m1 = new Match(1, 2, "A", "B", "T20");
        m1.status = "Live";
        matchDao.insertMatch(m1);

        Match m2 = new Match(3, 4, "C", "D", "ODI");
        m2.status = "Live";
        matchDao.insertMatch(m2);

        assertEquals(2, matchDao.getLiveMatchCount());
    }

    @Test
    public void updateMatch_completesMatch() {
        Match match = new Match(1, 2, "India", "Aus", "T20");
        match.status = "Live";
        match.isLive = true;
        long id = matchDao.insertMatch(match);

        Match retrieved = matchDao.getMatchById((int) id);
        retrieved.isLive = false;
        retrieved.isCompleted = true;
        retrieved.status = "Completed";
        retrieved.result = "India won by 5 wickets";
        retrieved.winner = "India";
        matchDao.updateMatch(retrieved);

        Match updated = matchDao.getMatchById((int) id);
        assertFalse(updated.isLive);
        assertTrue(updated.isCompleted);
        assertEquals("Completed", updated.status);
        assertEquals("India won by 5 wickets", updated.result);
    }

    @Test
    public void deleteMatch_removesFromDatabase() {
        Match match = new Match(1, 2, "Del", "Match", "T20");
        long id = matchDao.insertMatch(match);

        Match retrieved = matchDao.getMatchById((int) id);
        matchDao.deleteMatch(retrieved);

        Match deleted = matchDao.getMatchById((int) id);
        assertNull(deleted);
    }

    // ==================== Inning CRUD ====================

    @Test
    public void insertInning_andRetrieveById() {
        Inning inning = new Inning(1, 1, "India");
        long id = inningDao.insertInning(inning);

        Inning retrieved = inningDao.getInningById((int) id);
        assertNotNull(retrieved);
        assertEquals("India", retrieved.teamName);
        assertEquals(0, retrieved.totalRuns);
    }

    @Test
    public void getInningsByMatch_returnsCorrect() {
        inningDao.insertInning(new Inning(5, 1, "Team A"));
        inningDao.insertInning(new Inning(5, 2, "Team B"));
        inningDao.insertInning(new Inning(6, 3, "Team C"));

        List<Inning> innings = inningDao.getInningsByMatch(5);
        assertEquals(2, innings.size());
    }

    @Test
    public void updateInning_scoringProgress() {
        Inning inning = new Inning(1, 1, "India");
        long id = inningDao.insertInning(inning);

        Inning retrieved = inningDao.getInningById((int) id);
        retrieved.totalRuns = 185;
        retrieved.totalWickets = 6;
        retrieved.totalBalls = 120;
        retrieved.extras = 15;
        retrieved.isCompleted = true;
        inningDao.updateInning(retrieved);

        Inning updated = inningDao.getInningById((int) id);
        assertEquals(185, updated.totalRuns);
        assertEquals(6, updated.totalWickets);
        assertEquals(120, updated.totalBalls);
        assertEquals(15, updated.extras);
        assertTrue(updated.isCompleted);
    }

    @Test
    public void getOngoingInnings_returnsOnlyIncomplete() {
        Inning ongoing = new Inning(1, 1, "Team A");
        inningDao.insertInning(ongoing);

        Inning completed = new Inning(1, 2, "Team B");
        completed.isCompleted = true;
        inningDao.insertInning(completed);

        List<Inning> ongoingList = inningDao.getOngoingInnings();
        assertEquals(1, ongoingList.size());
        assertEquals("Team A", ongoingList.get(0).teamName);
    }

    // ==================== Ball CRUD ====================

    @Test
    public void insertBall_andRetrieveByInning() {
        Ball ball = new Ball(1, 1, 1, 1, 0, 0);
        ball.runs = 4;
        ball.ballType = "Normal";
        ball.batsmanName = "Virat";
        ball.bowlerName = "Starc";
        ballDao.insertBall(ball);

        List<Ball> balls = ballDao.getBallsByInning(1);
        assertEquals(1, balls.size());
        assertEquals(4, balls.get(0).runs);
        assertEquals("Normal", balls.get(0).ballType);
    }

    @Test
    public void getBallsByOver_returnsCorrectBalls() {
        ballDao.insertBall(createBall(1, 1, 1));
        ballDao.insertBall(createBall(1, 1, 2));
        ballDao.insertBall(createBall(1, 2, 1));

        List<Ball> over1Balls = ballDao.getBallsByOver(1, 1);
        assertEquals(2, over1Balls.size());

        List<Ball> over2Balls = ballDao.getBallsByOver(1, 2);
        assertEquals(1, over2Balls.size());
    }

    @Test
    public void getLastBall_returnsLastInserted() {
        Ball b1 = createBall(1, 1, 1);
        b1.runs = 1;
        ballDao.insertBall(b1);

        Ball b2 = createBall(1, 1, 2);
        b2.runs = 4;
        ballDao.insertBall(b2);

        Ball last = ballDao.getLastBall(1);
        assertNotNull(last);
        assertEquals(4, last.runs);
    }

    @Test
    public void getWicketCount_returnsCorrect() {
        Ball wicket1 = createBall(1, 1, 1);
        wicket1.isWicket = true;
        ballDao.insertBall(wicket1);

        Ball normal = createBall(1, 1, 2);
        normal.isWicket = false;
        ballDao.insertBall(normal);

        Ball wicket2 = createBall(1, 1, 3);
        wicket2.isWicket = true;
        ballDao.insertBall(wicket2);

        assertEquals(2, ballDao.getWicketCount(1));
    }

    @Test
    public void undoLastBall_removesBall() {
        Ball ball = createBall(1, 1, 1);
        long id = ballDao.insertBall(ball);

        ballDao.undoLastBall((int) id);

        Ball deleted = ballDao.getBallById((int) id);
        assertNull(deleted);
    }

    // ==================== E2E: Full Match Flow in Database ====================

    @Test
    public void fullMatchFlow_createMatchScoreAndComplete() {
        // 1. Create teams
        long team1Id = teamDao.insertTeam(new Team("India", "", "Rohit", 45));
        long team2Id = teamDao.insertTeam(new Team("Australia", "", "Cummins", 30));

        // 2. Create match
        Match match = new Match((int) team1Id, (int) team2Id, "India", "Australia", "T20");
        match.customOvers = 20;
        match.status = "Live";
        match.isLive = true;
        match.battingFirst = "India";
        long matchId = matchDao.insertMatch(match);

        assertTrue(matchId > 0);
        assertEquals(1, matchDao.getLiveMatchCount());

        // 3. Create first innings
        Inning inning1 = new Inning((int) matchId, (int) team1Id, "India");
        long inning1Id = inningDao.insertInning(inning1);

        // 4. Record some balls
        for (int i = 1; i <= 6; i++) {
            Ball ball = new Ball((int) inning1Id, (int) matchId, 1, i, 0, 0);
            ball.runs = (i % 2 == 0) ? 4 : 1;
            ball.ballType = "Normal";
            ball.batsmanName = "Batsman " + ((i % 2) + 1);
            ball.bowlerName = "Bowler 1";
            ballDao.insertBall(ball);
        }

        List<Ball> over1 = ballDao.getBallsByOver((int) inning1Id, 1);
        assertEquals(6, over1.size());

        // 5. Update inning scores
        Inning inn1 = inningDao.getInningById((int) inning1Id);
        inn1.totalRuns = 15; // 3*1 + 3*4
        inn1.totalBalls = 6;
        inn1.totalWickets = 0;
        inn1.isCompleted = true;
        inningDao.updateInning(inn1);

        Inning updatedInn1 = inningDao.getInningById((int) inning1Id);
        assertTrue(updatedInn1.isCompleted);
        assertEquals(15, updatedInn1.totalRuns);

        // 6. Create second innings
        Inning inning2 = new Inning((int) matchId, (int) team2Id, "Australia");
        long inning2Id = inningDao.insertInning(inning2);

        // 7. Record second innings balls
        Ball wicketBall = new Ball((int) inning2Id, (int) matchId, 1, 1, 0, 0);
        wicketBall.runs = 0;
        wicketBall.isWicket = true;
        wicketBall.wicketType = "Bowled";
        wicketBall.ballType = "Normal";
        ballDao.insertBall(wicketBall);

        assertEquals(1, ballDao.getWicketCount((int) inning2Id));

        // 8. Complete match
        Match liveMatch = matchDao.getMatchById((int) matchId);
        liveMatch.isLive = false;
        liveMatch.isCompleted = true;
        liveMatch.status = "Completed";
        liveMatch.result = "India won by 15 runs";
        liveMatch.winner = "India";
        matchDao.updateMatch(liveMatch);

        Match completedMatch = matchDao.getMatchById((int) matchId);
        assertTrue(completedMatch.isCompleted);
        assertEquals("Completed", completedMatch.status);
        assertEquals("India won by 15 runs", completedMatch.result);

        // 9. Verify it moved from live to completed
        assertEquals(0, matchDao.getLiveMatchCount());
        List<Match> completedMatches = matchDao.getCompletedMatches();
        assertEquals(1, completedMatches.size());

        // 10. Verify innings are associated
        List<Inning> matchInnings = inningDao.getInningsByMatch((int) matchId);
        assertEquals(2, matchInnings.size());
    }

    // ==================== E2E: Auth Flow in Database ====================

    @Test
    public void authFlow_registerAndLogin() {
        // Register
        User existingUser = userDao.getUserByEmail("new@user.com");
        assertNull(existingUser);

        User newUser = new User("new@user.com", "9999999999", "New User");
        newUser.password = "securePass";
        newUser.loginMethod = "email";
        long userId = userDao.insertUser(newUser);
        assertTrue(userId > 0);

        // Login
        User loginUser = userDao.getUserByEmail("new@user.com");
        assertNotNull(loginUser);
        assertEquals("securePass", loginUser.password);

        // Update last login
        loginUser.lastLogin = System.currentTimeMillis();
        userDao.updateUser(loginUser);

        User updatedUser = userDao.getUserById((int) userId);
        assertTrue(updatedUser.lastLogin > 0);
    }

    @Test
    public void authFlow_duplicateEmail_detectsExisting() {
        userDao.insertUser(createUser("dup@test.com", "User 1"));

        User existing = userDao.getUserByEmail("dup@test.com");
        assertNotNull(existing);
        assertEquals("User 1", existing.name);
    }

    // ==================== Helpers ====================

    private User createUser(String email, String name) {
        User user = new User(email, "1234567890", name);
        user.password = "pass123";
        user.loginMethod = "email";
        return user;
    }

    private Ball createBall(int inningId, int overNumber, int ballNumber) {
        Ball ball = new Ball(inningId, 1, overNumber, ballNumber, 0, 0);
        ball.ballType = "Normal";
        ball.runs = 0;
        ball.createdAt = System.currentTimeMillis();
        return ball;
    }
}

