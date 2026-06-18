package com.cricket.scorer.scoring;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure scoring logic engine — no Android/UI/DB dependencies.
 * Manages match state: runs, wickets, overs, batsman, bowler tracking.
 * Extracted from ScoringActivity to follow Single Responsibility Principle.
 */
public class ScoringEngine {

    // Match info
    private String team1Name, team2Name, battingFirst;
    private int totalOvers;

    // Current inning state
    private int currentInning = 1;
    private int totalRuns = 0;
    private int totalWickets = 0;
    private int totalBalls = 0;
    private int extras = 0;

    // 1st innings data (saved when innings ends)
    private int innings1Runs = 0;
    private int innings1Wickets = 0;
    private int innings1Balls = 0;

    // Batsman tracking
    private int strikerRuns = 0, strikerBalls = 0;
    private int nonStrikerRuns = 0, nonStrikerBalls = 0;
    private String strikerName = "Batsman 1";
    private String nonStrikerName = "Batsman 2";
    private int batsmanIndex = 3;

    // Bowler tracking
    private int bowlerRuns = 0, bowlerWickets = 0, bowlerBalls = 0;
    private String bowlerName = "Bowler 1";
    private int bowlerIndex = 2;

    // Ball history for undo and display
    private final List<String> currentOverBalls = new ArrayList<>();
    private final List<String> ballHistory = new ArrayList<>();

    // Callback for events the Activity needs to handle
    public interface ScoringCallback {
        void onOverCompleted(int overNumber);
        void onInningsEnded(int inningsNumber);
        void onMatchCompleted(String result);
        void onWicketFallen(int totalWickets);
        void onDisplayUpdate();
    }

    private ScoringCallback callback;

    public void init(String team1Name, String team2Name, String battingFirst, int totalOvers) {
        this.team1Name = team1Name;
        this.team2Name = team2Name;
        this.battingFirst = battingFirst;
        this.totalOvers = totalOvers;
    }

    public void setCallback(ScoringCallback callback) {
        this.callback = callback;
    }

    // ==================== RECORD BALL ====================

    public BallResult recordBall(String type, int runs, boolean isWicket) {
        boolean isLegalDelivery = !type.equals("Wide") && !type.equals("No Ball");

        totalRuns += runs;

        if (!type.equals("Normal")) {
            extras += runs;
        }

        // Batsman runs & balls faced (only for Normal deliveries)
        if (type.equals("Normal")) {
            strikerRuns += runs;
            strikerBalls++;
        }

        // Bye/Leg Bye: ball IS faced by batsman (legal delivery, no runs to batsman)
        if (type.equals("Bye") || type.equals("Leg Bye")) {
            strikerBalls++;
        }

        if (isLegalDelivery) {
            bowlerBalls++;
            totalBalls++;
        }

        if (type.equals("Normal") || type.equals("Wide") || type.equals("No Ball")) {
            bowlerRuns += runs;
        }

        if (isWicket) {
            totalWickets++;
            bowlerWickets++;
        }

        // Ball display label
        String ballDisplay = getBallDisplayLabel(type, runs, isWicket);
        currentOverBalls.add(ballDisplay);
        ballHistory.add(type + ":" + runs + ":" + (isWicket ? "W" : "N"));

        // Rotate strike on odd runs for Normal, Bye, and Leg Bye
        if ((type.equals("Normal") || type.equals("Bye") || type.equals("Leg Bye"))
                && runs % 2 != 0) {
            rotateStrike();
        }

        // Check innings completion BEFORE over-completion to avoid "Next bowler?" on last over
        boolean inningsEnding = totalBalls >= totalOvers * 6 || totalWickets >= 10;

        // Check over completion (skip if innings is ending)
        boolean overCompleted = false;
        if (!inningsEnding && totalBalls % 6 == 0 && totalBalls > 0 && isLegalDelivery) {
            rotateStrike();
            currentOverBalls.clear();
            overCompleted = true;
            if (callback != null) callback.onOverCompleted(totalBalls / 6);
        }

        // Handle innings end
        if (inningsEnding) {
            int preBallTotal = totalBalls; // Capture BEFORE endInnings resets
            endInnings();
            return new BallResult(ballDisplay, isLegalDelivery, true, false, true, preBallTotal);
        }

        // Check target chased (2nd innings)
        if (currentInning == 2 && totalRuns > innings1Runs) {
            String result = computeMatchResult();
            if (callback != null) callback.onMatchCompleted(result);
            return new BallResult(ballDisplay, isLegalDelivery, false, true, false, totalBalls);
        }

        // Wicket prompt
        if (isWicket && totalWickets < 10) {
            if (callback != null) callback.onWicketFallen(totalWickets);
        }

        if (callback != null) callback.onDisplayUpdate();
        return new BallResult(ballDisplay, isLegalDelivery, overCompleted, false, false, totalBalls);
    }

    // ==================== UNDO ====================

    public UndoResult undoLastBall() {
        if (ballHistory.isEmpty()) return null;

        String lastBall = ballHistory.remove(ballHistory.size() - 1);
        String[] parts = lastBall.split(":");
        String type = parts[0];
        int runs = Integer.parseInt(parts[1]);
        boolean wasWicket = parts[2].equals("W");
        boolean isLegalDelivery = !type.equals("Wide") && !type.equals("No Ball");

        totalRuns -= runs;
        if (!type.equals("Normal")) extras -= runs;

        if (type.equals("Normal")) {
            strikerRuns -= runs;
            strikerBalls--;
            if (runs % 2 != 0) rotateStrike();
        }

        // Bye/Leg Bye: reverse batsman balls and strike rotation
        if (type.equals("Bye") || type.equals("Leg Bye")) {
            strikerBalls--;
            if (runs % 2 != 0) rotateStrike();
        }

        if (isLegalDelivery) { bowlerBalls--; totalBalls--; }
        if (type.equals("Normal") || type.equals("Wide") || type.equals("No Ball")) bowlerRuns -= runs;
        if (wasWicket) { totalWickets--; bowlerWickets--; }

        if (!currentOverBalls.isEmpty()) currentOverBalls.remove(currentOverBalls.size() - 1);

        if (callback != null) callback.onDisplayUpdate();
        return new UndoResult(type, runs, wasWicket);
    }

    // ==================== INNINGS ====================

    public void endInnings() {
        if (currentInning == 1) {
            innings1Runs = totalRuns;
            innings1Wickets = totalWickets;
            innings1Balls = totalBalls;

            if (callback != null) callback.onInningsEnded(1);

            // Reset for 2nd innings
            currentInning = 2;
            totalRuns = 0; totalWickets = 0; totalBalls = 0; extras = 0;
            strikerRuns = 0; strikerBalls = 0;
            nonStrikerRuns = 0; nonStrikerBalls = 0;
            strikerName = "Batsman 1"; nonStrikerName = "Batsman 2"; batsmanIndex = 3;
            bowlerName = "Bowler 1"; bowlerRuns = 0; bowlerWickets = 0; bowlerBalls = 0; bowlerIndex = 2;
            currentOverBalls.clear(); ballHistory.clear();
        } else {
            String result = computeMatchResult();
            if (callback != null) callback.onMatchCompleted(result);
        }
    }

    // ==================== NEW BATSMAN / BOWLER ====================

    public void setNewBatsman(String name) {
        if (name == null || name.isEmpty()) name = "Batsman " + batsmanIndex;
        strikerName = name;
        strikerRuns = 0;
        strikerBalls = 0;
        batsmanIndex++;
    }

    public void setNewBowler(String name) {
        if (name == null || name.isEmpty()) name = "Bowler " + bowlerIndex;
        bowlerName = name;
        bowlerRuns = 0;
        bowlerWickets = 0;
        bowlerBalls = 0;
        bowlerIndex++;
    }

    // ==================== HELPERS ====================

    private void rotateStrike() {
        String tempName = strikerName; int tempRuns = strikerRuns; int tempBalls = strikerBalls;
        strikerName = nonStrikerName; strikerRuns = nonStrikerRuns; strikerBalls = nonStrikerBalls;
        nonStrikerName = tempName; nonStrikerRuns = tempRuns; nonStrikerBalls = tempBalls;
    }

    private String getBallDisplayLabel(String type, int runs, boolean isWicket) {
        if (isWicket) return "W";
        switch (type) {
            case "Wide": return "Wd";
            case "No Ball": return "Nb";
            case "Bye": return runs + "B";
            case "Leg Bye": return runs + "Lb";
            default: return String.valueOf(runs);
        }
    }

    public String computeMatchResult() {
        if (currentInning == 2 && totalRuns > innings1Runs) {
            String chasingTeam = battingFirst.equals(team1Name) ? team2Name : team1Name;
            return chasingTeam + " won by " + (10 - totalWickets) + " wickets";
        } else if (currentInning == 2 && totalRuns == innings1Runs) {
            return "Match Tied!";
        } else {
            return battingFirst + " won by " + (innings1Runs - totalRuns) + " runs";
        }
    }

    public String getBattingTeamName(int inning) {
        if (inning == 1) return battingFirst;
        return battingFirst.equals(team1Name) ? team2Name : team1Name;
    }

    public String formatOvers(int balls) {
        return (balls / 6) + "." + (balls % 6);
    }

    // ==================== GETTERS ====================
    public int getCurrentInning() { return currentInning; }
    public int getTotalRuns() { return totalRuns; }
    public int getTotalWickets() { return totalWickets; }
    public int getTotalBalls() { return totalBalls; }
    public int getExtras() { return extras; }
    public int getInnings1Runs() { return innings1Runs; }
    public int getInnings1Wickets() { return innings1Wickets; }
    public int getInnings1Balls() { return innings1Balls; }
    public int getTotalOvers() { return totalOvers; }
    public String getTeam1Name() { return team1Name; }
    public String getTeam2Name() { return team2Name; }
    public String getStrikerName() { return strikerName; }
    public int getStrikerRuns() { return strikerRuns; }
    public int getStrikerBalls() { return strikerBalls; }
    public String getNonStrikerName() { return nonStrikerName; }
    public int getNonStrikerRuns() { return nonStrikerRuns; }
    public int getNonStrikerBalls() { return nonStrikerBalls; }
    public String getBowlerName() { return bowlerName; }
    public int getBowlerRuns() { return bowlerRuns; }
    public int getBowlerWickets() { return bowlerWickets; }
    public int getBowlerBalls() { return bowlerBalls; }
    public List<String> getCurrentOverBalls() { return currentOverBalls; }
    public List<String> getBallHistory() { return ballHistory; }
    public int getBatsmanIndex() { return batsmanIndex; }
    public int getBowlerIndex() { return bowlerIndex; }

    // ==================== RESULT CLASSES ====================

    public static class BallResult {
        public final String displayLabel;
        public final boolean isLegalDelivery;
        public final boolean overCompleted;
        public final boolean matchEnded;
        public final boolean inningsEnded;
        public final int preBallTotal; // totalBalls before endInnings reset

        public BallResult(String displayLabel, boolean isLegalDelivery,
                          boolean overCompleted, boolean matchEnded,
                          boolean inningsEnded, int preBallTotal) {
            this.displayLabel = displayLabel;
            this.isLegalDelivery = isLegalDelivery;
            this.overCompleted = overCompleted;
            this.matchEnded = matchEnded;
            this.inningsEnded = inningsEnded;
            this.preBallTotal = preBallTotal;
        }
    }

    public static class UndoResult {
        public final String type;
        public final int runs;
        public final boolean wasWicket;

        public UndoResult(String type, int runs, boolean wasWicket) {
            this.type = type;
            this.runs = runs;
            this.wasWicket = wasWicket;
        }
    }
}

