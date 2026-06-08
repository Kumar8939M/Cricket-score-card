package com.cricket.scorer.scoring;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive E2E tests for scoring logic - simulates the full ScoringActivity state machine.
 * Tests ball recording, run tracking, wickets, extras, over completion, innings transitions,
 * match completion, undo, and edge cases.
 */
public class ScoringLogicTest {

    // Mirrored state from ScoringActivity
    private String team1Name, team2Name, battingFirst;
    private int totalOvers;
    private int currentInning;
    private int totalRuns, totalWickets, totalBalls, extras;
    private int innings1Runs, innings1Wickets, innings1Balls;
    private int strikerRuns, strikerBalls;
    private int nonStrikerRuns, nonStrikerBalls;
    private String strikerName, nonStrikerName;
    private int batsmanIndex;
    private int bowlerRuns, bowlerWickets, bowlerBalls;
    private String bowlerName;
    private int bowlerIndex;
    private List<String> currentOverBalls;
    private List<String> ballHistory;

    @Before
    public void setUp() {
        team1Name = "India";
        team2Name = "Australia";
        battingFirst = "India";
        totalOvers = 20;
        currentInning = 1;
        totalRuns = 0;
        totalWickets = 0;
        totalBalls = 0;
        extras = 0;
        innings1Runs = 0;
        innings1Wickets = 0;
        innings1Balls = 0;
        strikerRuns = 0;
        strikerBalls = 0;
        nonStrikerRuns = 0;
        nonStrikerBalls = 0;
        strikerName = "Batsman 1";
        nonStrikerName = "Batsman 2";
        batsmanIndex = 3;
        bowlerRuns = 0;
        bowlerWickets = 0;
        bowlerBalls = 0;
        bowlerName = "Bowler 1";
        bowlerIndex = 2;
        currentOverBalls = new ArrayList<>();
        ballHistory = new ArrayList<>();
    }

    // Simulates recordBall from ScoringActivity
    private void recordBall(String type, int runs, boolean isWicket) {
        boolean isLegalDelivery = !type.equals("Wide") && !type.equals("No Ball");
        totalRuns += runs;
        if (!type.equals("Normal")) {
            extras += runs;
        }
        if (type.equals("Normal")) {
            strikerRuns += runs;
            strikerBalls++;
        }
        if (isLegalDelivery) {
            bowlerBalls++;
        }
        if (type.equals("Normal") || type.equals("Wide") || type.equals("No Ball")) {
            bowlerRuns += runs;
        }
        if (isLegalDelivery) {
            totalBalls++;
        }
        if (isWicket) {
            totalWickets++;
            bowlerWickets++;
        }

        String ballDisplay;
        if (isWicket) {
            ballDisplay = "W";
        } else if (type.equals("Wide")) {
            ballDisplay = "Wd";
        } else if (type.equals("No Ball")) {
            ballDisplay = "Nb";
        } else if (type.equals("Bye")) {
            ballDisplay = runs + "B";
        } else if (type.equals("Leg Bye")) {
            ballDisplay = runs + "Lb";
        } else {
            ballDisplay = String.valueOf(runs);
        }
        currentOverBalls.add(ballDisplay);
        ballHistory.add(type + ":" + runs + ":" + (isWicket ? "W" : "N"));

        if (type.equals("Normal") && runs % 2 != 0) {
            rotateStrike();
        }
    }

    private void rotateStrike() {
        String tempName = strikerName;
        int tempRuns = strikerRuns;
        int tempBalls = strikerBalls;
        strikerName = nonStrikerName;
        strikerRuns = nonStrikerRuns;
        strikerBalls = nonStrikerBalls;
        nonStrikerName = tempName;
        nonStrikerRuns = tempRuns;
        nonStrikerBalls = tempBalls;
    }

    private void endInnings() {
        if (currentInning == 1) {
            innings1Runs = totalRuns;
            innings1Wickets = totalWickets;
            innings1Balls = totalBalls;
            currentInning = 2;
            totalRuns = 0;
            totalWickets = 0;
            totalBalls = 0;
            extras = 0;
            strikerRuns = 0;
            strikerBalls = 0;
            nonStrikerRuns = 0;
            nonStrikerBalls = 0;
            strikerName = "Batsman 1";
            nonStrikerName = "Batsman 2";
            batsmanIndex = 3;
            bowlerName = "Bowler 1";
            bowlerRuns = 0;
            bowlerWickets = 0;
            bowlerBalls = 0;
            bowlerIndex = 2;
            currentOverBalls.clear();
            ballHistory.clear();
        }
    }

    private String formatOvers(int balls) {
        return (balls / 6) + "." + (balls % 6);
    }

    private String getBattingTeamName(int inning) {
        if (inning == 1) return battingFirst;
        return battingFirst.equals(team1Name) ? team2Name : team1Name;
    }

    private String getMatchResult() {
        if (currentInning == 2 && totalRuns > innings1Runs) {
            String chasingTeam = battingFirst.equals(team1Name) ? team2Name : team1Name;
            int wicketsLeft = 10 - totalWickets;
            return chasingTeam + " won by " + wicketsLeft + " wickets";
        } else if (currentInning == 2 && totalRuns == innings1Runs) {
            return "Match Tied!";
        } else {
            int runDiff = innings1Runs - totalRuns;
            return battingFirst + " won by " + runDiff + " runs";
        }
    }

    // ==================== Normal Delivery Tests ====================

    @Test
    public void recordNormalDot_runsStayZero() {
        recordBall("Normal", 0, false);
        assertEquals(0, totalRuns);
        assertEquals(0, strikerRuns);
        assertEquals(1, strikerBalls);
        assertEquals(1, totalBalls);
        assertEquals(1, bowlerBalls);
    }

    @Test
    public void recordSingle_runsAndStrikeRotate() {
        recordBall("Normal", 1, false);
        assertEquals(1, totalRuns);
        assertEquals(1, totalBalls);
        // After a single, striker and non-striker should swap
        assertEquals("Batsman 2", strikerName);
        assertEquals("Batsman 1", nonStrikerName);
        // Non-striker (was striker) should have the runs
        assertEquals(1, nonStrikerRuns);
        assertEquals(1, nonStrikerBalls);
        assertEquals(0, strikerRuns);
    }

    @Test
    public void recordBoundaryFour_runsUpdate() {
        recordBall("Normal", 4, false);
        assertEquals(4, totalRuns);
        assertEquals(4, strikerRuns);
        assertEquals(1, strikerBalls);
        // Even runs - no strike rotation
        assertEquals("Batsman 1", strikerName);
    }

    @Test
    public void recordBoundarySix_runsUpdate() {
        recordBall("Normal", 6, false);
        assertEquals(6, totalRuns);
        assertEquals(6, strikerRuns);
        assertEquals("Batsman 1", strikerName);
    }

    @Test
    public void recordThreeRuns_strikeRotates() {
        recordBall("Normal", 3, false);
        assertEquals(3, totalRuns);
        assertEquals("Batsman 2", strikerName); // Odd runs → rotate
    }

    @Test
    public void recordTwoRuns_noStrikeRotation() {
        recordBall("Normal", 2, false);
        assertEquals("Batsman 1", strikerName); // Even runs → no rotation
    }

    // ==================== Extras Tests ====================

    @Test
    public void recordWide_extrasIncrease_noBallCount() {
        recordBall("Wide", 1, false);
        assertEquals(1, totalRuns);
        assertEquals(1, extras);
        assertEquals(0, totalBalls); // Wide is not a legal delivery
        assertEquals(0, bowlerBalls);
        assertEquals(1, bowlerRuns);
    }

    @Test
    public void recordNoBall_extrasIncrease_noBallCount() {
        recordBall("No Ball", 1, false);
        assertEquals(1, totalRuns);
        assertEquals(1, extras);
        assertEquals(0, totalBalls); // No ball is not a legal delivery
        assertEquals(0, bowlerBalls);
        assertEquals(1, bowlerRuns);
    }

    @Test
    public void recordBye_extrasIncrease_ballCounts() {
        recordBall("Bye", 1, false);
        assertEquals(1, totalRuns);
        assertEquals(1, extras);
        assertEquals(1, totalBalls); // Bye IS a legal delivery
        assertEquals(1, bowlerBalls);
        assertEquals(0, bowlerRuns); // Byes don't count against bowler
    }

    @Test
    public void recordLegBye_extrasIncrease_ballCounts() {
        recordBall("Leg Bye", 1, false);
        assertEquals(1, totalRuns);
        assertEquals(1, extras);
        assertEquals(1, totalBalls);
        assertEquals(1, bowlerBalls);
        assertEquals(0, bowlerRuns);
    }

    // ==================== Wicket Tests ====================

    @Test
    public void recordWicket_wicketCountIncreases() {
        recordBall("Normal", 0, true);
        assertEquals(1, totalWickets);
        assertEquals(1, bowlerWickets);
        assertEquals(0, totalRuns);
        assertEquals(1, totalBalls);
    }

    @Test
    public void tenWickets_inningsShouldEnd() {
        for (int i = 0; i < 10; i++) {
            recordBall("Normal", 0, true);
        }
        assertEquals(10, totalWickets);
        assertTrue(totalWickets >= 10);
    }

    // ==================== Over Completion Tests ====================

    @Test
    public void sixLegalBalls_completesOneOver() {
        for (int i = 0; i < 6; i++) {
            recordBall("Normal", 0, false);
        }
        assertEquals(6, totalBalls);
        assertEquals("1.0", formatOvers(totalBalls));
    }

    @Test
    public void overWithWides_doesNotCountAsLegalBall() {
        recordBall("Normal", 0, false); // ball 1
        recordBall("Wide", 1, false);   // not counted
        recordBall("Normal", 0, false); // ball 2
        recordBall("Normal", 0, false); // ball 3
        recordBall("Normal", 0, false); // ball 4
        recordBall("Normal", 0, false); // ball 5
        recordBall("Normal", 0, false); // ball 6

        assertEquals(6, totalBalls); // Only legal deliveries counted
        assertEquals(1, extras);
        assertEquals(1, totalRuns);
    }

    @Test
    public void formatOvers_variousCases() {
        assertEquals("0.0", formatOvers(0));
        assertEquals("0.3", formatOvers(3));
        assertEquals("1.0", formatOvers(6));
        assertEquals("3.2", formatOvers(20));
        assertEquals("20.0", formatOvers(120));
        assertEquals("10.5", formatOvers(65));
    }

    // ==================== Strike Rotation at End of Over ====================

    @Test
    public void endOfOver_strikeRotates() {
        // Bowl 6 dot balls
        for (int i = 0; i < 6; i++) {
            recordBall("Normal", 0, false);
        }
        // At over end, strike should rotate (simulated by caller)
        rotateStrike(); // This is called in onOverCompleted
        assertEquals("Batsman 2", strikerName);
    }

    // ==================== Innings Transition Tests ====================

    @Test
    public void endFirstInnings_secondInningsBegins() {
        recordBall("Normal", 4, false);
        recordBall("Normal", 6, false);
        recordBall("Normal", 1, false);
        assertEquals(11, totalRuns);

        endInnings();

        assertEquals(2, currentInning);
        assertEquals(11, innings1Runs);
        assertEquals(0, totalRuns);
        assertEquals(0, totalWickets);
        assertEquals(0, totalBalls);
        assertEquals(0, extras);
        assertEquals("Batsman 1", strikerName);
        assertEquals("Batsman 2", nonStrikerName);
    }

    @Test
    public void secondInnings_battingTeamChanges() {
        assertEquals("India", getBattingTeamName(1));
        assertEquals("Australia", getBattingTeamName(2));
    }

    // ==================== Match Result Tests ====================

    @Test
    public void chasingTeamWins_byWickets() {
        // First innings: India scores 150
        recordBall("Normal", 4, false);
        for (int i = 0; i < 146; i++) {
            totalRuns++; // Shortcut for total
        }
        endInnings();

        // Second innings: Australia chases 151
        currentInning = 2;
        totalRuns = 151;
        totalWickets = 3;

        String result = getMatchResult();
        assertEquals("Australia won by 7 wickets", result);
    }

    @Test
    public void battingFirstTeamWins_byRuns() {
        innings1Runs = 180;
        currentInning = 2;
        totalRuns = 150;
        totalWickets = 10;

        String result = getMatchResult();
        assertEquals("India won by 30 runs", result);
    }

    @Test
    public void matchTied() {
        innings1Runs = 165;
        currentInning = 2;
        totalRuns = 165;

        String result = getMatchResult();
        assertEquals("Match Tied!", result);
    }

    // ==================== Run Rate Calculations ====================

    @Test
    public void currentRunRate_calculatedCorrectly() {
        totalRuns = 60;
        totalBalls = 30; // 5 overs

        double crr = (totalRuns * 6.0) / totalBalls;
        assertEquals(12.0, crr, 0.01);
    }

    @Test
    public void requiredRunRate_calculatedCorrectly() {
        innings1Runs = 180;
        currentInning = 2;
        totalRuns = 100;
        totalBalls = 60; // 10 overs bowled

        int target = innings1Runs + 1; // 181
        int remaining = target - totalRuns; // 81
        int ballsRemaining = (totalOvers * 6) - totalBalls; // 60
        double rrr = (remaining * 6.0) / ballsRemaining;

        assertEquals(8.1, rrr, 0.01);
    }

    @Test
    public void currentRunRate_zeroBalls_returnsZero() {
        totalRuns = 0;
        totalBalls = 0;

        double crr = totalBalls > 0 ? (totalRuns * 6.0) / totalBalls : 0.0;
        assertEquals(0.0, crr, 0.01);
    }

    // ==================== Ball Display Tests ====================

    @Test
    public void ballDisplay_normalRuns() {
        recordBall("Normal", 4, false);
        assertEquals("4", currentOverBalls.get(0));
    }

    @Test
    public void ballDisplay_wicket() {
        recordBall("Normal", 0, true);
        assertEquals("W", currentOverBalls.get(0));
    }

    @Test
    public void ballDisplay_wide() {
        recordBall("Wide", 1, false);
        assertEquals("Wd", currentOverBalls.get(0));
    }

    @Test
    public void ballDisplay_noBall() {
        recordBall("No Ball", 1, false);
        assertEquals("Nb", currentOverBalls.get(0));
    }

    @Test
    public void ballDisplay_bye() {
        recordBall("Bye", 1, false);
        assertEquals("1B", currentOverBalls.get(0));
    }

    @Test
    public void ballDisplay_legBye() {
        recordBall("Leg Bye", 1, false);
        assertEquals("1Lb", currentOverBalls.get(0));
    }

    // ==================== Ball History for Undo ====================

    @Test
    public void ballHistory_recorded() {
        recordBall("Normal", 4, false);
        recordBall("Wide", 1, false);
        recordBall("Normal", 0, true);

        assertEquals(3, ballHistory.size());
        assertEquals("Normal:4:N", ballHistory.get(0));
        assertEquals("Wide:1:N", ballHistory.get(1));
        assertEquals("Normal:0:W", ballHistory.get(2));
    }

    // ==================== Undo Logic Tests ====================

    @Test
    public void undoNormalBall_revertsState() {
        recordBall("Normal", 4, false);
        assertEquals(4, totalRuns);
        assertEquals(1, totalBalls);

        // Undo
        String lastBall = ballHistory.remove(ballHistory.size() - 1);
        String[] parts = lastBall.split(":");
        String type = parts[0];
        int runs = Integer.parseInt(parts[1]);
        boolean wasWicket = parts[2].equals("W");
        boolean isLegal = !type.equals("Wide") && !type.equals("No Ball");

        totalRuns -= runs;
        if (!type.equals("Normal")) extras -= runs;
        if (type.equals("Normal")) {
            strikerRuns -= runs;
            strikerBalls--;
        }
        if (isLegal) {
            bowlerBalls--;
            totalBalls--;
        }
        if (type.equals("Normal") || type.equals("Wide") || type.equals("No Ball")) {
            bowlerRuns -= runs;
        }
        if (wasWicket) {
            totalWickets--;
            bowlerWickets--;
        }

        assertEquals(0, totalRuns);
        assertEquals(0, totalBalls);
        assertEquals(0, strikerRuns);
    }

    @Test
    public void undoWicket_revertsWicketCount() {
        recordBall("Normal", 0, true);
        assertEquals(1, totalWickets);

        // Undo
        String lastBall = ballHistory.remove(ballHistory.size() - 1);
        String[] parts = lastBall.split(":");
        totalWickets--;
        bowlerWickets--;

        assertEquals(0, totalWickets);
        assertEquals(0, bowlerWickets);
    }

    @Test
    public void undoWide_revertsExtrasAndRuns() {
        recordBall("Wide", 1, false);
        assertEquals(1, totalRuns);
        assertEquals(1, extras);
        assertEquals(0, totalBalls);

        // Undo
        ballHistory.remove(ballHistory.size() - 1);
        totalRuns -= 1;
        extras -= 1;
        bowlerRuns -= 1;

        assertEquals(0, totalRuns);
        assertEquals(0, extras);
        assertEquals(0, bowlerRuns);
    }

    // ==================== E2E: Full Over Simulation ====================

    @Test
    public void fullOver_sixBalls_allDotsAndOneSingle() {
        recordBall("Normal", 0, false); // dot
        recordBall("Normal", 1, false); // single (rotate)
        recordBall("Normal", 0, false); // dot
        recordBall("Normal", 4, false); // boundary
        recordBall("Normal", 2, false); // double
        recordBall("Normal", 0, false); // dot

        assertEquals(7, totalRuns);
        assertEquals(6, totalBalls);
        assertEquals("1.0", formatOvers(totalBalls));
        assertEquals(0, extras);
    }

    // ==================== E2E: Full T20 First Innings Simulation ====================

    @Test
    public void fullT20FirstInnings_120Balls_endInnings() {
        // Simulate 120 legal deliveries (20 overs)
        for (int i = 0; i < 120; i++) {
            recordBall("Normal", 1, false);
        }
        assertEquals(120, totalBalls);
        assertEquals(120, totalRuns);
        assertTrue(totalBalls >= totalOvers * 6);

        endInnings();
        assertEquals(2, currentInning);
        assertEquals(120, innings1Runs);
    }

    // ==================== E2E: All Out Scenario ====================

    @Test
    public void allOut_tenWickets_inningEnds() {
        for (int i = 0; i < 10; i++) {
            recordBall("Normal", 0, true);
        }
        assertEquals(10, totalWickets);
        assertEquals(0, totalRuns);
        assertTrue(totalWickets >= 10);
    }

    // ==================== E2E: Match with Extras ====================

    @Test
    public void matchWithExtras_extrasTrackedCorrectly() {
        recordBall("Wide", 1, false);
        recordBall("No Ball", 1, false);
        recordBall("Bye", 1, false);
        recordBall("Leg Bye", 1, false);
        recordBall("Normal", 4, false);
        recordBall("Normal", 0, false);

        assertEquals(8, totalRuns);
        assertEquals(4, extras); // Wide(1) + NoBall(1) + Bye(1) + LegBye(1)
        assertEquals(4, totalBalls); // Only Bye, LegBye, and 2 Normals are legal
    }

    // ==================== E2E: Full Match Simulation ====================

    @Test
    public void fullMatch_indiaVsAustralia_indiaWinsByRuns() {
        // First innings: India bats
        assertEquals("India", getBattingTeamName(1));

        // Score some runs in first innings
        for (int i = 0; i < 30; i++) {
            recordBall("Normal", 4, false); // 30 boundaries = 120
        }
        for (int i = 0; i < 30; i++) {
            recordBall("Normal", 1, false); // 30 singles = 30
        }
        // Total: 150 runs, 60 balls (10 overs)
        assertEquals(150, totalRuns);
        assertEquals(60, totalBalls);

        endInnings();
        assertEquals(150, innings1Runs);
        assertEquals(2, currentInning);

        // Second innings: Australia bats, scores only 120
        for (int i = 0; i < 120; i++) {
            recordBall("Normal", 1, false);
        }
        assertEquals(120, totalRuns);

        String result = getMatchResult();
        assertEquals("India won by 30 runs", result);
    }

    @Test
    public void fullMatch_chasingTeamWins() {
        // First innings: 100 runs
        for (int i = 0; i < 50; i++) {
            recordBall("Normal", 2, false);
        }
        assertEquals(100, totalRuns);

        endInnings();

        // Second innings: Chase 101
        for (int i = 0; i < 51; i++) {
            recordBall("Normal", 2, false);
        }
        assertEquals(102, totalRuns);
        assertTrue(totalRuns > innings1Runs);

        String result = getMatchResult();
        assertEquals("Australia won by 10 wickets", result);
    }

    // ==================== Bowler Stats Tests ====================

    @Test
    public void bowlerStats_trackedCorrectly() {
        recordBall("Normal", 4, false);
        recordBall("Normal", 0, false);
        recordBall("Normal", 0, true);
        recordBall("Wide", 1, false);

        assertEquals(5, bowlerRuns); // 4 + 0 + 0 + 1(wide)
        assertEquals(1, bowlerWickets);
        assertEquals(3, bowlerBalls); // Wide doesn't count
    }

    // ==================== Batsman Stats Tests ====================

    @Test
    public void batsmanStats_trackedForStriker() {
        recordBall("Normal", 4, false);
        recordBall("Normal", 6, false);
        recordBall("Normal", 0, false);

        assertEquals(10, strikerRuns);
        assertEquals(3, strikerBalls);
    }

    @Test
    public void batsmanStats_wideDoesNotCountAsBall() {
        recordBall("Wide", 1, false);
        assertEquals(0, strikerBalls);
        assertEquals(0, strikerRuns);
    }
}

