package com.cricket.scorer.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.cricket.scorer.R;
import com.cricket.scorer.scoring.ScoringEngine;
import com.cricket.scorer.scoring.ScoringRepository;

import java.util.Locale;

/**
 * Thin Activity that coordinates between ScoringEngine (logic) and ScoringRepository (persistence).
 * Refactored from 783 lines → ~280 lines. Only handles UI + wiring.
 */
public class ScoringActivity extends AppCompatActivity implements ScoringEngine.ScoringCallback {

    private ScoringEngine engine;
    private ScoringRepository repository;

    private String team1Name, team2Name, matchType, battingFirst;
    private String tossWinner, venue, groundName;
    private int totalOvers;
    private int matchId = -1;

    // Views
    private TextView matchTitleText, matchTypeText;
    private TextView battingTeamName, bowlingTeamName;
    private TextView totalRunsText, wicketsText, oversText;
    private TextView targetText, requiredRunRateText, currentRunRateText;
    private TextView strikerNameText, strikerStatsText;
    private TextView nonStrikerNameText, nonStrikerStatsText;
    private TextView bowlerNameText, bowlerStatsText;
    private LinearLayout currentOverBallsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scoring);

        engine = new ScoringEngine();
        repository = new ScoringRepository(getApplicationContext());

        loadMatchData();
        engine.init(team1Name, team2Name, battingFirst, totalOvers);
        engine.setCallback(this);

        initializeViews();
        setupButtonListeners();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() { confirmExit(); }
        });

        if (matchId > 0) repository.updateMatchToLive(matchId);
        createInning();
        updateDisplay();
    }

    private void loadMatchData() {
        Intent intent = getIntent();
        team1Name = intent.getStringExtra("team1_name");
        team2Name = intent.getStringExtra("team2_name");
        matchType = intent.getStringExtra("match_type");
        totalOvers = intent.getIntExtra("total_overs", 20);
        battingFirst = intent.getStringExtra("batting_first");
        matchId = intent.getIntExtra("match_id", -1);
        tossWinner = intent.getStringExtra("toss_winner");
        venue = intent.getStringExtra("venue");
        groundName = intent.getStringExtra("ground_name");

        if (team1Name == null) team1Name = "Team A";
        if (team2Name == null) team2Name = "Team B";
        if (matchType == null) matchType = "T20";
        if (battingFirst == null) battingFirst = team1Name;
    }

    private void initializeViews() {
        matchTitleText = findViewById(R.id.matchTitleText);
        matchTypeText = findViewById(R.id.matchTypeText);
        battingTeamName = findViewById(R.id.battingTeamName);
        bowlingTeamName = findViewById(R.id.bowlingTeamName);
        totalRunsText = findViewById(R.id.totalRunsText);
        wicketsText = findViewById(R.id.wicketsText);
        oversText = findViewById(R.id.oversText);
        targetText = findViewById(R.id.targetText);
        requiredRunRateText = findViewById(R.id.requiredRunRateText);
        currentRunRateText = findViewById(R.id.currentRunRateText);
        strikerNameText = findViewById(R.id.strikerNameText);
        strikerStatsText = findViewById(R.id.strikerStatsText);
        nonStrikerNameText = findViewById(R.id.nonStrikerNameText);
        nonStrikerStatsText = findViewById(R.id.nonStrikerStatsText);
        bowlerNameText = findViewById(R.id.bowlerNameText);
        bowlerStatsText = findViewById(R.id.bowlerStatsText);
        currentOverBallsLayout = findViewById(R.id.currentOverBalls);

        ImageView backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> confirmExit());
        ImageView undoButton = findViewById(R.id.undoButton);
        undoButton.setOnClickListener(v -> handleUndo());

        matchTitleText.setText(team1Name + " vs " + team2Name);
        matchTypeText.setText(matchType + " Match");
    }

    private void setupButtonListeners() {
        int[] runBtnIds = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7};
        for (int i = 0; i < runBtnIds.length; i++) {
            final int runs = i;
            findViewById(runBtnIds[i]).setOnClickListener(v -> handleBall("Normal", runs, false));
        }
        findViewById(R.id.btnWide).setOnClickListener(v -> handleBall("Wide", 1, false));
        findViewById(R.id.btnNoBall).setOnClickListener(v -> handleBall("No Ball", 1, false));
        findViewById(R.id.btnBye).setOnClickListener(v -> handleBall("Bye", 1, false));
        findViewById(R.id.btnLegBye).setOnClickListener(v -> handleBall("Leg Bye", 1, false));
        findViewById(R.id.btnWicket).setOnClickListener(v -> showWicketDialog());
        findViewById(R.id.btnEndInnings).setOnClickListener(v -> confirmEndInnings());
    }

    // ==================== ACTIONS ====================

    private void handleBall(String type, int runs, boolean isWicket) {
        // Capture current state BEFORE recordBall (endInnings may reset engine)
        String preStrikerName = engine.getStrikerName();
        String preBowlerName = engine.getBowlerName();

        ScoringEngine.BallResult result = engine.recordBall(type, runs, isWicket);

        // Use pre-recorded totalBalls for the ball that was just bowled
        // After endInnings, engine.getTotalBalls() would be 0 (reset for 2nd innings)
        int ballTotalForPersist = result.inningsEnded
                ? result.preBallTotal : engine.getTotalBalls();

        repository.persistBall(matchId, type, runs, isWicket,
                ballTotalForPersist, preStrikerName, preBowlerName);

        // Only update inning if the innings hasn't ended (onInningsEnded handles that)
        if (!result.inningsEnded && !result.matchEnded) {
            repository.updateInning(engine.getTotalRuns(), engine.getTotalWickets(),
                    engine.getTotalBalls(), engine.getExtras(), false);
        }
    }

    private void handleUndo() {
        ScoringEngine.UndoResult undo = engine.undoLastBall();
        if (undo == null) {
            Toast.makeText(this, "Nothing to undo", Toast.LENGTH_SHORT).show();
            return;
        }
        repository.undoLastBall();
        repository.updateInning(engine.getTotalRuns(), engine.getTotalWickets(),
                engine.getTotalBalls(), engine.getExtras(), false);
        Toast.makeText(this, "Last ball undone", Toast.LENGTH_SHORT).show();
    }

    private void createInning() {
        String battingTeam = engine.getBattingTeamName(engine.getCurrentInning());
        repository.createInningByTeamName(matchId, battingTeam);
    }

    // ==================== SCORING ENGINE CALLBACKS ====================

    @Override
    public void onOverCompleted(int overNumber) {
        runOnUiThread(() -> {
            String defaultBowler = "Bowler " + engine.getBowlerIndex();
            android.widget.EditText input = new android.widget.EditText(this);
            input.setHint("Enter bowler name");
            input.setText(defaultBowler);
            input.selectAll();
            new AlertDialog.Builder(this)
                    .setTitle("Over Completed")
                    .setMessage("Over " + overNumber + " complete. Next bowler?")
                    .setView(input).setCancelable(false)
                    .setPositiveButton("OK", (dialog, which) -> {
                        engine.setNewBowler(input.getText().toString().trim());
                        updateDisplay();
                    }).show();
        });
    }

    @Override
    public void onInningsEnded(int inningsNumber) {
        repository.updateInning(engine.getInnings1Runs(), engine.getInnings1Wickets(),
                engine.getInnings1Balls(), engine.getExtras(), true);
        createInning();
        runOnUiThread(() -> {
            Toast.makeText(this, "1st Innings: " + engine.getInnings1Runs() + "/" +
                    engine.getInnings1Wickets() + " | Target: " + (engine.getInnings1Runs() + 1),
                    Toast.LENGTH_LONG).show();
            updateDisplay();
        });
    }

    @Override
    public void onMatchCompleted(String result) {
        repository.persistMatchCompleted(matchId, engine.getTotalRuns(), engine.getTotalWickets(),
                engine.getTotalBalls(), engine.getExtras(), result);
        runOnUiThread(() -> new AlertDialog.Builder(this)
                .setTitle("Match Completed! 🏏")
                .setMessage(result + "\n\n" +
                        engine.getBattingTeamName(1) + ": " + engine.getInnings1Runs() + "/" +
                        engine.getInnings1Wickets() + " (" + engine.formatOvers(engine.getInnings1Balls()) + " ov)\n" +
                        engine.getBattingTeamName(2) + ": " + engine.getTotalRuns() + "/" +
                        engine.getTotalWickets() + " (" + engine.formatOvers(engine.getTotalBalls()) + " ov)")
                .setCancelable(false)
                .setPositiveButton("Done", (dialog, which) -> finish())
                .show());
    }

    @Override
    public void onWicketFallen(int totalWickets) {
        runOnUiThread(() -> {
            String defaultName = "Batsman " + engine.getBatsmanIndex();
            android.widget.EditText input = new android.widget.EditText(this);
            input.setHint("Enter batsman name");
            input.setText(defaultName);
            input.selectAll();
            new AlertDialog.Builder(this)
                    .setTitle("New Batsman")
                    .setMessage(engine.getStrikerName() + " is out! Who's next?")
                    .setView(input).setCancelable(false)
                    .setPositiveButton("OK", (dialog, which) -> {
                        engine.setNewBatsman(input.getText().toString().trim());
                        updateDisplay();
                    }).show();
        });
    }

    @Override
    public void onDisplayUpdate() {
        runOnUiThread(this::updateDisplay);
    }

    // ==================== DIALOGS ====================

    private void showWicketDialog() {
        String[] types = {"Bowled", "Caught", "LBW", "Run Out", "Stumped", "Hit Wicket", "Retired Hurt"};
        new AlertDialog.Builder(this).setTitle("Wicket Type")
                .setItems(types, (d, w) -> handleWicket(types[w]))
                .setNegativeButton("Cancel", null).show();
    }

    private void handleWicket(String wicketType) {
        // Capture pre-state
        String preStrikerName = engine.getStrikerName();
        String preBowlerName = engine.getBowlerName();

        ScoringEngine.BallResult result = engine.recordBall("Normal", 0, true);

        int ballTotalForPersist = result.inningsEnded
                ? result.preBallTotal : engine.getTotalBalls();

        repository.persistWicketBall(matchId, wicketType, ballTotalForPersist,
                preStrikerName, preBowlerName);

        if (!result.inningsEnded && !result.matchEnded) {
            repository.updateInning(engine.getTotalRuns(), engine.getTotalWickets(),
                    engine.getTotalBalls(), engine.getExtras(), false);
        }
    }

    private void confirmEndInnings() {
        new AlertDialog.Builder(this).setTitle("End Innings?")
                .setMessage("Are you sure you want to end this innings?")
                .setPositiveButton("End Innings", (d, w) -> engine.endInnings())
                .setNegativeButton("Cancel", null).show();
    }

    private void confirmExit() {
        new AlertDialog.Builder(this).setTitle("Exit Scoring?")
                .setMessage("Your scoring progress is saved. Exit?")
                .setPositiveButton("Exit", (d, w) -> {
                    repository.updateInning(engine.getTotalRuns(), engine.getTotalWickets(),
                            engine.getTotalBalls(), engine.getExtras(), false);
                    finish();
                }).setNegativeButton("Cancel", null).show();
    }

    // ==================== UPDATE DISPLAY ====================

    private void updateDisplay() {
        String currentBattingTeam = engine.getBattingTeamName(engine.getCurrentInning());
        String currentBowlingTeam = currentBattingTeam.equals(team1Name) ? team2Name : team1Name;

        battingTeamName.setText(currentBattingTeam);
        bowlingTeamName.setText(currentBowlingTeam);
        totalRunsText.setText(String.valueOf(engine.getTotalRuns()));
        wicketsText.setText("/" + engine.getTotalWickets());
        oversText.setText("Overs: " + engine.formatOvers(engine.getTotalBalls()));

        if (engine.getCurrentInning() == 2) {
            int target = engine.getInnings1Runs() + 1;
            int remaining = target - engine.getTotalRuns();
            targetText.setText(engine.getInnings1Runs() + "/" + engine.getInnings1Wickets());
            if (remaining > 0) {
                int ballsRemaining = (totalOvers * 6) - engine.getTotalBalls();
                if (ballsRemaining > 0) {
                    double rrr = (remaining * 6.0) / ballsRemaining;
                    requiredRunRateText.setText(String.format(Locale.US,
                            "Need %d off %d balls (RRR: %.2f)", remaining, ballsRemaining, rrr));
                }
            }
        } else {
            targetText.setText("Yet to bat");
            requiredRunRateText.setText("");
        }

        double crr = engine.getTotalBalls() > 0 ? (engine.getTotalRuns() * 6.0) / engine.getTotalBalls() : 0;
        currentRunRateText.setText(String.format(Locale.US, "%.2f", crr));

        strikerNameText.setText(engine.getStrikerName() + " *");
        strikerStatsText.setText(engine.getStrikerRuns() + " (" + engine.getStrikerBalls() + ")");
        nonStrikerNameText.setText(engine.getNonStrikerName());
        nonStrikerStatsText.setText(engine.getNonStrikerRuns() + " (" + engine.getNonStrikerBalls() + ")");
        bowlerNameText.setText(engine.getBowlerName());
        bowlerStatsText.setText(engine.getBowlerWickets() + "/" + engine.getBowlerRuns() +
                " (" + engine.formatOvers(engine.getBowlerBalls()) + ")");

        currentOverBallsLayout.removeAllViews();
        for (String ball : engine.getCurrentOverBalls()) {
            TextView bv = new TextView(this);
            bv.setText(ball); bv.setTextSize(12);
            bv.setTextColor(getColor(R.color.white));
            bv.setGravity(Gravity.CENTER); bv.setPadding(8, 4, 8, 4);
            if (ball.equals("W")) bv.setBackgroundColor(getColor(R.color.red_500));
            else if (ball.equals("4")) bv.setBackgroundColor(getColor(R.color.blue_600));
            else if (ball.equals("6")) bv.setBackgroundColor(getColor(R.color.green_600));
            else if (ball.equals("Wd") || ball.equals("Nb")) bv.setBackgroundColor(getColor(R.color.orange_500));
            else bv.setBackgroundColor(getColor(R.color.white_alpha_20));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            p.setMargins(4, 0, 4, 0); bv.setLayoutParams(p);
            currentOverBallsLayout.addView(bv);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        repository.shutdown();
    }
}
