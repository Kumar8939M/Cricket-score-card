package com.cricket.scorer.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.cricket.scorer.R;
import com.cricket.scorer.models.Ball;
import com.cricket.scorer.models.Inning;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.network.FirestoreSyncManager;

import java.util.List;
import java.util.Locale;

/**
 * Read-only live match viewer.
 * Listens to Firestore in real-time and shows score updates as they happen.
 * Other users (viewers) open this to watch a match being scored live.
 */
public class LiveMatchViewActivity extends AppCompatActivity {

    private FirestoreSyncManager firestoreSync;
    private int matchId = -1;

    // Views
    private TextView matchTitleText, matchTypeText, liveBadge;
    private TextView battingTeamName, bowlingTeamName;
    private TextView totalRunsText, wicketsText, oversText;
    private TextView currentRunRateText, targetText, requiredRunRateText;
    private LinearLayout lastBallsLayout;
    private LinearLayout firstInningsCard;
    private TextView firstInningsTeamName, firstInningsScore;
    private LinearLayout ballCommentaryLayout;
    private TextView venueText, tossText, matchStatusText;

    // State from Firestore
    private Match currentMatch;
    private List<Inning> currentInnings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_match_view);

        firestoreSync = FirestoreSyncManager.getInstance();
        loadIntentData();
        initializeViews();
        startListening();
    }

    private void loadIntentData() {
        Intent intent = getIntent();
        matchId = intent.getIntExtra("match_id", -1);
    }

    private void initializeViews() {
        matchTitleText = findViewById(R.id.matchTitleText);
        matchTypeText = findViewById(R.id.matchTypeText);
        liveBadge = findViewById(R.id.liveBadge);
        battingTeamName = findViewById(R.id.battingTeamName);
        bowlingTeamName = findViewById(R.id.bowlingTeamName);
        totalRunsText = findViewById(R.id.totalRunsText);
        wicketsText = findViewById(R.id.wicketsText);
        oversText = findViewById(R.id.oversText);
        currentRunRateText = findViewById(R.id.currentRunRateText);
        targetText = findViewById(R.id.targetText);
        requiredRunRateText = findViewById(R.id.requiredRunRateText);
        lastBallsLayout = findViewById(R.id.lastBallsLayout);
        firstInningsCard = findViewById(R.id.firstInningsCard);
        firstInningsTeamName = findViewById(R.id.firstInningsTeamName);
        firstInningsScore = findViewById(R.id.firstInningsScore);
        ballCommentaryLayout = findViewById(R.id.ballCommentaryLayout);
        venueText = findViewById(R.id.venueText);
        tossText = findViewById(R.id.tossText);
        matchStatusText = findViewById(R.id.matchStatusText);

        ImageView backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());
    }

    private void startListening() {
        if (matchId <= 0) return;

        // Listen to match document
        firestoreSync.listenToSingleMatch(matchId, new FirestoreSyncManager.SingleItemCallback<Match>() {
            @Override
            public void onItemChanged(Match match) {
                currentMatch = match;
                updateMatchInfo(match);
            }

            @Override
            public void onError(String error) {
                matchStatusText.setText("Connection error...");
            }
        });

        // Listen to innings
        firestoreSync.listenToMatchInnings(matchId, new FirestoreSyncManager.SyncCallback<Inning>() {
            @Override
            public void onDataChanged(List<Inning> innings) {
                currentInnings = innings;
                updateInningsDisplay(innings);
            }

            @Override
            public void onError(String error) { }
        });

        // Listen to balls
        firestoreSync.listenToMatchBalls(matchId, new FirestoreSyncManager.SyncCallback<Ball>() {
            @Override
            public void onDataChanged(List<Ball> balls) {
                updateBallsDisplay(balls);
            }

            @Override
            public void onError(String error) { }
        });
    }

    private void updateMatchInfo(Match match) {
        runOnUiThread(() -> {
            matchTitleText.setText(match.team1Name + " vs " + match.team2Name);
            matchTypeText.setText(match.matchType != null ? match.matchType + " Match" : "Match");

            // Live / Completed badge
            if (match.isCompleted) {
                liveBadge.setText("COMPLETED");
                liveBadge.setBackgroundColor(getColor(R.color.gray_600));
            } else if (match.isLive) {
                liveBadge.setText("● LIVE");
                liveBadge.setBackgroundColor(getColor(R.color.red_500));
            } else {
                liveBadge.setText("UPCOMING");
                liveBadge.setBackgroundColor(getColor(R.color.blue_600));
            }

            // Match info
            if (match.location != null && !match.location.isEmpty()) {
                String venueInfo = "📍 " + match.location;
                if (match.groundName != null && !match.groundName.isEmpty()) {
                    venueInfo += " - " + match.groundName;
                }
                venueText.setText(venueInfo);
            }
            if (match.tossWinner != null && !match.tossWinner.isEmpty()) {
                tossText.setText("🪙 Toss: " + match.tossWinner + " (Bat first: " + match.battingFirst + ")");
            }
            if (match.result != null && !match.result.isEmpty()) {
                matchStatusText.setText("🏆 " + match.result);
                matchStatusText.setVisibility(View.VISIBLE);
            }
        });
    }

    private void updateInningsDisplay(List<Inning> innings) {
        runOnUiThread(() -> {
            if (innings == null || innings.isEmpty()) {
                battingTeamName.setText("Waiting for innings...");
                totalRunsText.setText("0");
                wicketsText.setText("/0");
                oversText.setText("Overs: 0.0");
                return;
            }

            // Determine current inning (last one)
            Inning currentInning = innings.get(innings.size() - 1);
            boolean isSecondInnings = innings.size() >= 2;

            // Current batting team score
            battingTeamName.setText(currentInning.teamName != null ? currentInning.teamName : "Batting");
            totalRunsText.setText(String.valueOf(currentInning.totalRuns));
            wicketsText.setText("/" + currentInning.totalWickets);
            oversText.setText("Overs: " + formatOvers(currentInning.totalBalls));

            // Bowling team
            if (currentMatch != null) {
                String bowlTeam;
                if (currentInning.teamName != null && currentInning.teamName.equals(currentMatch.team1Name)) {
                    bowlTeam = currentMatch.team2Name;
                } else {
                    bowlTeam = currentMatch.team1Name;
                }
                bowlingTeamName.setText(bowlTeam);
            }

            // Current run rate
            if (currentInning.totalBalls > 0) {
                double crr = (currentInning.totalRuns * 6.0) / currentInning.totalBalls;
                currentRunRateText.setText(String.format(Locale.US, "CRR: %.2f", crr));
            } else {
                currentRunRateText.setText("CRR: 0.00");
            }

            // 1st innings info (when in 2nd innings)
            if (isSecondInnings) {
                Inning firstInning = innings.get(0);
                firstInningsCard.setVisibility(View.VISIBLE);
                firstInningsTeamName.setText(firstInning.teamName != null ? firstInning.teamName : "1st Innings");
                firstInningsScore.setText(firstInning.totalRuns + "/" + firstInning.totalWickets +
                        " (" + formatOvers(firstInning.totalBalls) + " ov)");

                // Target
                int target = firstInning.totalRuns + 1;
                int remaining = target - currentInning.totalRuns;
                targetText.setText("Target: " + target);
                targetText.setVisibility(View.VISIBLE);

                if (remaining > 0 && currentMatch != null) {
                    int totalMatchBalls = currentMatch.customOvers * 6;
                    int ballsRemaining = totalMatchBalls - currentInning.totalBalls;
                    if (ballsRemaining > 0) {
                        double rrr = (remaining * 6.0) / ballsRemaining;
                        requiredRunRateText.setText(String.format(Locale.US, "Need %d off %d balls (RRR: %.2f)", remaining, ballsRemaining, rrr));
                        requiredRunRateText.setVisibility(View.VISIBLE);
                    }
                } else if (remaining <= 0) {
                    requiredRunRateText.setText("Target achieved! 🎉");
                    requiredRunRateText.setVisibility(View.VISIBLE);
                }
            } else {
                firstInningsCard.setVisibility(View.GONE);
                targetText.setVisibility(View.GONE);
                requiredRunRateText.setVisibility(View.GONE);
            }
        });
    }

    private void updateBallsDisplay(List<Ball> balls) {
        runOnUiThread(() -> {
            if (balls == null || balls.isEmpty()) return;

            // Last 6 balls indicator
            lastBallsLayout.removeAllViews();
            int start = Math.max(0, balls.size() - 6);
            for (int i = start; i < balls.size(); i++) {
                Ball ball = balls.get(i);
                TextView ballView = new TextView(this);
                String label;
                int bgColor;

                if (ball.isWicket) {
                    label = "W";
                    bgColor = getColor(R.color.red_500);
                } else if ("Wide".equals(ball.ballType)) {
                    label = "Wd";
                    bgColor = getColor(R.color.orange_500);
                } else if ("No Ball".equals(ball.ballType)) {
                    label = "Nb";
                    bgColor = getColor(R.color.orange_500);
                } else if (ball.runs == 4) {
                    label = "4";
                    bgColor = getColor(R.color.blue_600);
                } else if (ball.runs == 6) {
                    label = "6";
                    bgColor = getColor(R.color.green_600);
                } else {
                    label = String.valueOf(ball.runs);
                    bgColor = getColor(R.color.gray_600);
                }

                ballView.setText(label);
                ballView.setTextColor(getColor(R.color.white));
                ballView.setTextSize(13);
                ballView.setGravity(Gravity.CENTER);
                ballView.setBackgroundColor(bgColor);
                ballView.setPadding(12, 6, 12, 6);

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                params.setMargins(4, 0, 4, 0);
                ballView.setLayoutParams(params);
                lastBallsLayout.addView(ballView);
            }

            // Ball-by-ball commentary (last 15 balls, newest first)
            ballCommentaryLayout.removeAllViews();
            int commentStart = Math.max(0, balls.size() - 15);
            for (int i = balls.size() - 1; i >= commentStart; i--) {
                Ball ball = balls.get(i);
                TextView commentView = new TextView(this);

                String overBall = ball.overNumber + "." + ball.ballNumber;
                String desc;
                if (ball.isWicket) {
                    desc = "WICKET! " + (ball.batsmanName != null ? ball.batsmanName : "") + " is out";
                } else if ("Wide".equals(ball.ballType)) {
                    desc = "Wide ball, " + ball.runs + " run(s)";
                } else if ("No Ball".equals(ball.ballType)) {
                    desc = "No ball, " + ball.runs + " run(s)";
                } else if (ball.runs == 4) {
                    desc = "FOUR! by " + (ball.batsmanName != null ? ball.batsmanName : "batsman");
                } else if (ball.runs == 6) {
                    desc = "SIX! by " + (ball.batsmanName != null ? ball.batsmanName : "batsman");
                } else if (ball.runs == 0) {
                    desc = "Dot ball to " + (ball.batsmanName != null ? ball.batsmanName : "batsman");
                } else {
                    desc = ball.runs + " run(s) by " + (ball.batsmanName != null ? ball.batsmanName : "batsman");
                }

                String bowlerInfo = ball.bowlerName != null ? " | " + ball.bowlerName : "";
                commentView.setText(overBall + "  " + desc + bowlerInfo);
                commentView.setTextColor(ball.isWicket ? getColor(R.color.red_500) : getColor(R.color.gray_700));
                commentView.setTextSize(13);
                commentView.setPadding(0, 6, 0, 6);
                ballCommentaryLayout.addView(commentView);
            }

            if (balls.isEmpty()) {
                TextView noData = new TextView(this);
                noData.setText("Waiting for first ball...");
                noData.setTextColor(getColor(R.color.gray_400));
                noData.setTextSize(14);
                ballCommentaryLayout.addView(noData);
            }
        });
    }

    private String formatOvers(int totalBalls) {
        return (totalBalls / 6) + "." + (totalBalls % 6);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        firestoreSync.removeMatchViewerListeners();
    }
}

