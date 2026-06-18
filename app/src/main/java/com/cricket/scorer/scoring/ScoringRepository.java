package com.cricket.scorer.scoring;

import android.content.Context;

import com.cricket.scorer.database.BallDao;
import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.database.InningDao;
import com.cricket.scorer.database.MatchDao;
import com.cricket.scorer.models.Ball;
import com.cricket.scorer.models.Inning;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.network.FirestoreSyncManager;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Handles all database + Firestore persistence for scoring.
 * Extracted from ScoringActivity to follow Single Responsibility Principle.
 * Uses ExecutorService instead of raw Thread creation.
 */
public class ScoringRepository {

    private final MatchDao matchDao;
    private final InningDao inningDao;
    private final BallDao ballDao;
    private final FirestoreSyncManager firestoreSync;
    private final ExecutorService executor = Executors.newFixedThreadPool(3);

    private volatile int currentInningId = -1;
    private volatile CountDownLatch inningReadyLatch = new CountDownLatch(1);

    public ScoringRepository(Context context) {
        CricketScorerDatabase database = CricketScorerDatabase.getDatabase(context);
        this.matchDao = database.matchDao();
        this.inningDao = database.inningDao();
        this.ballDao = database.ballDao();
        this.firestoreSync = FirestoreSyncManager.getInstance();
    }

    public int getCurrentInningId() {
        return currentInningId;
    }

    // ==================== MATCH STATUS ====================

    public void updateMatchToLive(int matchId) {
        executor.execute(() -> {
            try {
                Match match = matchDao.getMatchById(matchId);
                if (match != null && !"Live".equals(match.status)) {
                    match.isLive = true;
                    match.status = "Live";
                    matchDao.updateMatch(match);
                    firestoreSync.syncMatchToCloud(match);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // ==================== INNING ====================

    /**
     * Create inning with known teamId.
     */
    public void createInning(int matchId, int teamId, String teamName) {
        inningReadyLatch = new CountDownLatch(1);
        executor.execute(() -> {
            try {
                Inning inning = new Inning(matchId, teamId, teamName);
                currentInningId = (int) inningDao.insertInning(inning);
                inning.id = currentInningId;
                firestoreSync.syncInningToCloud(inning);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                inningReadyLatch.countDown();
            }
        });
    }

    /**
     * Create inning — resolves teamId from match on background thread (safe from main thread).
     */
    public void createInningByTeamName(int matchId, String teamName) {
        inningReadyLatch = new CountDownLatch(1);
        executor.execute(() -> {
            try {
                int teamId = getTeamId(matchId, teamName);
                Inning inning = new Inning(matchId, teamId, teamName);
                currentInningId = (int) inningDao.insertInning(inning);
                inning.id = currentInningId;
                firestoreSync.syncInningToCloud(inning);
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                inningReadyLatch.countDown();
            }
        });
    }

    public void updateInning(int totalRuns, int totalWickets, int totalBalls, int extras, boolean isCompleted) {
        executor.execute(() -> {
            try {
                inningReadyLatch.await();
                if (currentInningId > 0) {
                    Inning inning = inningDao.getInningById(currentInningId);
                    if (inning != null) {
                        inning.totalRuns = totalRuns;
                        inning.totalWickets = totalWickets;
                        inning.totalBalls = totalBalls;
                        inning.extras = extras;
                        inning.isCompleted = isCompleted;
                        if (totalBalls > 0) {
                            inning.strikeRate = (totalRuns * 100.0) / totalBalls;
                        }
                        inningDao.updateInning(inning);
                        firestoreSync.syncInningToCloud(inning);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // ==================== BALL ====================

    public void persistBall(int matchId, String type, int runs, boolean isWicket,
                            int totalBalls, String batsmanName, String bowlerName) {
        executor.execute(() -> {
            try {
                inningReadyLatch.await();

                int overNumber = (totalBalls > 0) ? ((totalBalls - 1) / 6) + 1 : 1;
                int ballInOver = (totalBalls > 0) ? ((totalBalls - 1) % 6) + 1 : 0;
                if (type.equals("Wide") || type.equals("No Ball")) {
                    overNumber = (totalBalls / 6) + 1;
                    ballInOver = 0;
                }
                Ball ball = new Ball(currentInningId, matchId, overNumber, ballInOver, 0, 0);
                ball.runs = runs;
                ball.ballType = type;
                ball.isWicket = isWicket;
                ball.batsmanName = batsmanName;
                ball.bowlerName = bowlerName;
                ball.createdAt = System.currentTimeMillis();
                long ballId = ballDao.insertBall(ball);
                ball.id = (int) ballId;
                firestoreSync.syncBallToCloud(ball);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public void undoLastBall() {
        executor.execute(() -> {
            try {
                inningReadyLatch.await();
                if (currentInningId > 0) {
                    Ball lastDbBall = ballDao.getLastBall(currentInningId);
                    if (lastDbBall != null) {
                        int deletedBallId = lastDbBall.id;
                        ballDao.undoLastBall(deletedBallId);
                        firestoreSync.deleteBallFromCloud(deletedBallId);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * Persist a wicket ball with the dismissal type recorded.
     */
    public void persistWicketBall(int matchId, String wicketType, int totalBalls,
                                   String batsmanName, String bowlerName) {
        executor.execute(() -> {
            try {
                inningReadyLatch.await();

                int overNumber = (totalBalls > 0) ? ((totalBalls - 1) / 6) + 1 : 1;
                int ballInOver = (totalBalls > 0) ? ((totalBalls - 1) % 6) + 1 : 0;
                Ball ball = new Ball(currentInningId, matchId, overNumber, ballInOver, 0, 0);
                ball.runs = 0;
                ball.ballType = "Normal";
                ball.isWicket = true;
                ball.wicketType = wicketType;
                ball.batsmanName = batsmanName;
                ball.bowlerName = bowlerName;
                ball.createdAt = System.currentTimeMillis();
                long ballId = ballDao.insertBall(ball);
                ball.id = (int) ballId;
                firestoreSync.syncBallToCloud(ball);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // ==================== MATCH COMPLETE ====================

    public void persistMatchCompleted(int matchId, int totalRuns, int totalWickets,
                                       int totalBalls, int extras, String result) {
        // Mark inning completed
        updateInning(totalRuns, totalWickets, totalBalls, extras, true);

        // Update match status
        executor.execute(() -> {
            try {
                if (matchId > 0) {
                    Match match = matchDao.getMatchById(matchId);
                    if (match != null) {
                        match.isLive = false;
                        match.isCompleted = true;
                        match.status = "Completed";
                        match.result = result;
                        match.winner = result.contains("Tied") ? "Tie" : result.split(" won")[0];
                        matchDao.updateMatch(match);
                        firestoreSync.syncMatchToCloud(match);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // ==================== HELPERS ====================

    /**
     * Get team ID synchronously — MUST be called from a background thread.
     * For main-thread callers, use createInning() which handles threading internally.
     */
    public int getTeamId(int matchId, String teamName) {
        try {
            Match match = matchDao.getMatchById(matchId);
            if (match != null) {
                if (teamName.equals(match.team1Name)) return match.team1Id;
                if (teamName.equals(match.team2Name)) return match.team2Id;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void shutdown() {
        executor.shutdown();
    }
}

