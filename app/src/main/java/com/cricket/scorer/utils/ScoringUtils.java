package com.cricket.scorer.utils;

public class ScoringUtils {
    // Calculate strike rate
    public static double calculateStrikeRate(int runs, int ballsFaced) {
        if (ballsFaced == 0)
            return 0;
        return (double) (runs * 100) / ballsFaced;
    }

    // Calculate economy rate
    public static double calculateEconomyRate(int runsConceded, int balls) {
        if (balls == 0)
            return 0;
        int overs = balls / 6;
        int remainingBalls = balls % 6;
        double totalOvers = overs + (remainingBalls / 6.0);
        if (totalOvers == 0)
            return 0;
        return runsConceded / totalOvers;
    }

    // Calculate batting average
    public static double calculateBattingAverage(int totalRuns, int timesOut) {
        if (timesOut == 0)
            return 0;
        return (double) totalRuns / timesOut;
    }

    // Calculate bowling average
    public static double calculateBowlingAverage(int runsConceded, int wickets) {
        if (wickets == 0)
            return 0;
        return (double) runsConceded / wickets;
    }

    // Format overs (balls to overs.balls)
    public static String formatOvers(int balls) {
        int overs = balls / 6;
        int remainingBalls = balls % 6;
        return overs + "." + remainingBalls;
    }

    // Convert overs.balls to total balls
    public static int convertOversToBalls(double overs) {
        int wholeOvers = (int) overs;
        int balls = (int) ((overs - wholeOvers) * 10);
        return (wholeOvers * 6) + balls;
    }

    // Calculate current run rate
    public static double calculateCurrentRunRate(int runs, int balls) {
        if (balls == 0)
            return 0;
        int overs = balls / 6;
        int remainingBalls = balls % 6;
        double totalOvers = overs + (remainingBalls / 6.0);
        if (totalOvers == 0)
            return 0;
        return runs / totalOvers;
    }

    // Calculate required run rate
    public static double calculateRequiredRunRate(int runsNeeded, int ballsRemaining) {
        if (ballsRemaining == 0)
            return 0;
        int overs = ballsRemaining / 6;
        int remainingBalls = ballsRemaining % 6;
        double totalOvers = overs + (remainingBalls / 6.0);
        if (totalOvers == 0)
            return 0;
        return runsNeeded / totalOvers;
    }
}
