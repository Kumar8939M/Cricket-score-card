package com.cricket.scorer.ui.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cricket.scorer.R;
import com.cricket.scorer.adapters.ScorecardAdapter;
import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.Ball;
import com.cricket.scorer.models.BattingScorecard;
import com.cricket.scorer.models.BowlingScorecard;
import com.cricket.scorer.models.Inning;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.viewmodels.MatchViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MatchDetailActivity extends AppCompatActivity {
    private MatchViewModel matchViewModel;
    private CricketScorerDatabase database;
    private int matchId;

    private TextView matchTitle, matchTypeText, matchStatus;
    private TextView team1Name, team1Score, team2Name, team2Score;
    private TextView venueText, groundText, tossText, dateText;
    private Button scoringButton, deleteButton;

    // Scorecard views
    private LinearLayout inningTabsLayout;
    private Button tabInning1, tabInning2;
    private LinearLayout scorecardContentLayout;
    private TextView battingSectionTitle, bowlingSectionTitle;
    private TextView inningSummaryText;
    private TextView noScorecardText;
    private RecyclerView battingRecyclerView, bowlingRecyclerView;

    private ScorecardAdapter.BattingAdapter battingAdapter;
    private ScorecardAdapter.BowlingAdapter bowlingAdapter;

    private List<Inning> matchInnings = new ArrayList<>();
    private int selectedInningIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_detail);

        database = CricketScorerDatabase.getDatabase(this);
        matchViewModel = new ViewModelProvider(this).get(MatchViewModel.class);
        matchId = getIntent().getIntExtra("match_id", -1);

        initializeViews();
        loadMatchDetails();
        loadScorecardData();
    }

    private void initializeViews() {
        ImageView backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        matchTitle = findViewById(R.id.matchTitle);
        matchTypeText = findViewById(R.id.matchTypeText);
        matchStatus = findViewById(R.id.matchStatus);
        team1Name = findViewById(R.id.team1Name);
        team1Score = findViewById(R.id.team1Score);
        team2Name = findViewById(R.id.team2Name);
        team2Score = findViewById(R.id.team2Score);
        venueText = findViewById(R.id.venueText);
        groundText = findViewById(R.id.groundText);
        tossText = findViewById(R.id.tossText);
        dateText = findViewById(R.id.dateText);
        scoringButton = findViewById(R.id.scoringButton);
        deleteButton = findViewById(R.id.deleteButton);
        ImageView btnDeleteTop = findViewById(R.id.btnDeleteMatchDetail);
        if (btnDeleteTop != null) {
            btnDeleteTop.setOnClickListener(v -> confirmDelete());
        }

        // Scorecard
        inningTabsLayout = findViewById(R.id.inningTabsLayout);
        tabInning1 = findViewById(R.id.tabInning1);
        tabInning2 = findViewById(R.id.tabInning2);
        scorecardContentLayout = findViewById(R.id.scorecardContentLayout);
        battingSectionTitle = findViewById(R.id.battingSectionTitle);
        bowlingSectionTitle = findViewById(R.id.bowlingSectionTitle);
        inningSummaryText = findViewById(R.id.inningSummaryText);
        noScorecardText = findViewById(R.id.noScorecardText);
        battingRecyclerView = findViewById(R.id.battingRecyclerView);
        bowlingRecyclerView = findViewById(R.id.bowlingRecyclerView);

        battingAdapter = new ScorecardAdapter.BattingAdapter();
        battingRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        battingRecyclerView.setAdapter(battingAdapter);

        bowlingAdapter = new ScorecardAdapter.BowlingAdapter();
        bowlingRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bowlingRecyclerView.setAdapter(bowlingAdapter);

        tabInning1.setOnClickListener(v -> selectInningTab(0));
        tabInning2.setOnClickListener(v -> selectInningTab(1));

        scoringButton.setOnClickListener(v -> navigateToScoring());
        deleteButton.setOnClickListener(v -> confirmDelete());
    }

    private void loadMatchDetails() {
        String t1Name = getIntent().getStringExtra("team1_name");
        String t2Name = getIntent().getStringExtra("team2_name");
        String type = getIntent().getStringExtra("match_type");
        String status = getIntent().getStringExtra("status");
        String venue = getIntent().getStringExtra("venue");
        String ground = getIntent().getStringExtra("ground_name");
        String toss = getIntent().getStringExtra("toss_winner");
        String batFirst = getIntent().getStringExtra("batting_first");
        int overs = getIntent().getIntExtra("total_overs", 0);
        long date = getIntent().getLongExtra("match_date", 0);

        if (t1Name != null && t2Name != null) {
            matchTitle.setText(t1Name + " vs " + t2Name);
            team1Name.setText(t1Name);
            team2Name.setText(t2Name);
        }

        if (type != null) {
            String oversInfo = overs > 0 ? " (" + overs + " overs)" : "";
            matchTypeText.setText(type + " Match" + oversInfo);
        }

        if (status != null) {
            matchStatus.setText(status);
            if ("Live".equalsIgnoreCase(status)) {
                matchStatus.setTextColor(getColor(R.color.live_red));
                scoringButton.setVisibility(View.VISIBLE);
                scoringButton.setText(R.string.continue_scoring);
            } else if ("Completed".equalsIgnoreCase(status)) {
                matchStatus.setTextColor(getColor(R.color.success_green));
                scoringButton.setVisibility(View.GONE);
            } else {
                matchStatus.setTextColor(getColor(R.color.yellow_400));
                scoringButton.setVisibility(View.VISIBLE);
                scoringButton.setText("Start Scoring");
            }
        } else {
            scoringButton.setVisibility(View.VISIBLE);
        }

        if (venue != null && !venue.isEmpty()) venueText.setText(venue);
        if (ground != null && !ground.isEmpty()) groundText.setText(ground);

        if (toss != null && !toss.isEmpty()) {
            String tossInfo = toss + " won the toss";
            if (batFirst != null && !batFirst.isEmpty()) {
                tossInfo += ", " + batFirst + " elected to bat";
            }
            tossText.setText(tossInfo);
        }

        if (date > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
            dateText.setText(sdf.format(new Date(date)));
        }

        team1Score.setText("Yet to bat");
        team2Score.setText("Yet to bat");
    }

    private void loadScorecardData() {
        if (matchId <= 0) return;

        new Thread(() -> {
            try {
                // Fetch match from DB if available for latest result
                Match dbMatch = database.matchDao().getMatchById(matchId);
                List<Inning> innings = database.inningDao().getInningsByMatch(matchId);

                // Auto-generate scorecards from balls if not yet present
                for (Inning inn : innings) {
                    List<BattingScorecard> bCards = database.battingScorecardDao().getBattingScorecardByInning(inn.id);
                    if (bCards == null || bCards.isEmpty()) {
                        generateScorecardsFromBalls(inn.id, matchId);
                    }
                }

                runOnUiThread(() -> {
                    if (dbMatch != null) {
                        if (dbMatch.result != null && !dbMatch.result.isEmpty()) {
                            matchStatus.setText(dbMatch.result);
                            matchStatus.setTextColor(getColor(R.color.success_green));
                        }
                    }

                    matchInnings = innings;
                    if (innings != null && !innings.isEmpty()) {
                        // Update scores on top card
                        for (int i = 0; i < innings.size(); i++) {
                            Inning inn = innings.get(i);
                            int fullOvers = inn.totalBalls / 6;
                            int remBalls = inn.totalBalls % 6;
                            String scoreStr = inn.totalRuns + "/" + inn.totalWickets +
                                    " (" + fullOvers + "." + remBalls + " ov)";

                            if (i == 0) {
                                tabInning1.setText(inn.teamName != null ? inn.teamName : "1st Innings");
                                if (inn.teamName != null && inn.teamName.equalsIgnoreCase(team1Name.getText().toString())) {
                                    team1Score.setText(scoreStr);
                                } else {
                                    team2Score.setText(scoreStr);
                                }
                            } else if (i == 1) {
                                tabInning2.setText(inn.teamName != null ? inn.teamName : "2nd Innings");
                                if (inn.teamName != null && inn.teamName.equalsIgnoreCase(team2Name.getText().toString())) {
                                    team2Score.setText(scoreStr);
                                } else {
                                    team1Score.setText(scoreStr);
                                }
                            }
                        }

                        // Display scorecard
                        selectInningTab(0);
                    } else {
                        scorecardContentLayout.setVisibility(View.GONE);
                        noScorecardText.setVisibility(View.VISIBLE);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void selectInningTab(int index) {
        selectedInningIndex = index;

        // Style buttons
        if (index == 0) {
            tabInning1.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.indigo_600)));
            tabInning1.setTextColor(getColor(R.color.white));
            tabInning2.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.white)));
            tabInning2.setTextColor(getColor(R.color.gray_700));
        } else {
            tabInning2.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.indigo_600)));
            tabInning2.setTextColor(getColor(R.color.white));
            tabInning1.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.white)));
            tabInning1.setTextColor(getColor(R.color.gray_700));
        }

        if (matchInnings == null || matchInnings.size() <= index) {
            scorecardContentLayout.setVisibility(View.GONE);
            noScorecardText.setVisibility(View.VISIBLE);
            noScorecardText.setText("No scorecard recorded for this innings yet");
            return;
        }

        Inning inning = matchInnings.get(index);
        new Thread(() -> {
            List<BattingScorecard> battingList = database.battingScorecardDao().getBattingScorecardByInning(inning.id);
            List<BowlingScorecard> bowlingList = database.bowlingScorecardDao().getBowlingScorecardByInning(inning.id);

            runOnUiThread(() -> {
                if ((battingList == null || battingList.isEmpty()) && (bowlingList == null || bowlingList.isEmpty())) {
                    scorecardContentLayout.setVisibility(View.GONE);
                    noScorecardText.setVisibility(View.VISIBLE);
                    noScorecardText.setText("No balls bowled in this innings yet");
                } else {
                    noScorecardText.setVisibility(View.GONE);
                    scorecardContentLayout.setVisibility(View.VISIBLE);

                    battingSectionTitle.setText(inning.teamName != null ? inning.teamName + " - Batting" : "Batting");
                    battingAdapter.setItems(battingList);

                    int fullOvers = inning.totalBalls / 6;
                    int remBalls = inning.totalBalls % 6;
                    String summary = "Total: " + inning.totalRuns + "/" + inning.totalWickets +
                            "  (" + fullOvers + "." + remBalls + " ov)   Extras: " + inning.extras;
                    inningSummaryText.setText(summary);

                    bowlingSectionTitle.setText("Bowling");
                    bowlingAdapter.setItems(bowlingList);
                }
            });
        }).start();
    }

    private void generateScorecardsFromBalls(int inningId, int mId) {
        try {
            List<Ball> balls = database.ballDao().getBallsByInning(inningId);
            if (balls == null || balls.isEmpty()) return;

            Map<String, BattingScorecard> batsmanMap = new LinkedHashMap<>();
            Map<String, BowlingScorecard> bowlerMap = new LinkedHashMap<>();

            for (Ball ball : balls) {
                String bName = ball.batsmanName != null && !ball.batsmanName.isEmpty() ? ball.batsmanName : "Batsman";
                BattingScorecard bCard = batsmanMap.computeIfAbsent(bName, k -> new BattingScorecard(inningId, mId, 0, bName));

                if ("Normal".equals(ball.ballType)) {
                    bCard.runs += ball.runs;
                    bCard.ballsFaced++;
                    if (ball.runs == 4) bCard.fours++;
                    else if (ball.runs == 6) bCard.sixes++;
                } else if ("Bye".equals(ball.ballType) || "Leg Bye".equals(ball.ballType)) {
                    bCard.ballsFaced++;
                }

                if (ball.isWicket && bName.equals(ball.batsmanName)) {
                    bCard.isOut = true;
                    bCard.outType = ball.wicketType != null ? ball.wicketType : "Wicket";
                    bCard.bowledBy = ball.bowlerName;
                }

                String bwName = ball.bowlerName != null && !ball.bowlerName.isEmpty() ? ball.bowlerName : "Bowler";
                BowlingScorecard bwCard = bowlerMap.computeIfAbsent(bwName, k -> new BowlingScorecard(inningId, mId, 0, bwName));

                boolean isLegal = !"Wide".equals(ball.ballType) && !"No Ball".equals(ball.ballType);
                if (isLegal) bwCard.balls++;
                if ("Normal".equals(ball.ballType) || "Wide".equals(ball.ballType) || "No Ball".equals(ball.ballType)) {
                    bwCard.runsConceded += ball.runs;
                }
                if (ball.isWicket && !"Run Out".equalsIgnoreCase(ball.wicketType)) {
                    bwCard.wickets++;
                }
                if ("Wide".equals(ball.ballType)) bwCard.wides++;
                if ("No Ball".equals(ball.ballType)) bwCard.noBalls++;
            }

            database.battingScorecardDao().deleteByInning(inningId);
            for (BattingScorecard card : batsmanMap.values()) {
                if (card.ballsFaced > 0) card.strikeRate = (card.runs * 100.0) / card.ballsFaced;
                database.battingScorecardDao().insertBattingScorecard(card);
            }

            database.bowlingScorecardDao().deleteByInning(inningId);
            for (BowlingScorecard card : bowlerMap.values()) {
                card.overs = card.balls / 6;
                if (card.balls > 0) card.economy = (card.runsConceded * 6.0) / card.balls;
                database.bowlingScorecardDao().insertBowlingScorecard(card);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void navigateToScoring() {
        Intent intent = new Intent(this, ScoringActivity.class);
        intent.putExtra("match_id", matchId);
        intent.putExtra("team1_name", getIntent().getStringExtra("team1_name"));
        intent.putExtra("team2_name", getIntent().getStringExtra("team2_name"));
        intent.putExtra("match_type", getIntent().getStringExtra("match_type"));
        intent.putExtra("total_overs", getIntent().getIntExtra("total_overs", 20));
        intent.putExtra("batting_first", getIntent().getStringExtra("batting_first"));
        intent.putExtra("toss_winner", getIntent().getStringExtra("toss_winner"));
        intent.putExtra("venue", getIntent().getStringExtra("venue"));
        intent.putExtra("ground_name", getIntent().getStringExtra("ground_name"));
        startActivity(intent);
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Match")
                .setMessage("Are you sure you want to delete this match? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (matchId > 0) {
                        matchViewModel.deleteMatch(matchId);
                    }
                    Toast.makeText(this, "Match deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
