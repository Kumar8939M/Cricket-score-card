package com.cricket.scorer.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.cricket.scorer.R;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.viewmodels.MatchViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MatchDetailActivity extends AppCompatActivity {
    private MatchViewModel matchViewModel;
    private int matchId;
    private Match currentMatch;

    private TextView matchTitle, matchTypeText, matchStatus;
    private TextView team1Name, team1Score, team2Name, team2Score;
    private TextView venueText, groundText, tossText, dateText;
    private TextView battingFirstText, totalOversText;
    private TextView noScorecardText;
    private RecyclerView scorecardRecyclerView;
    private Button scoringButton, deleteButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_detail);

        matchViewModel = new ViewModelProvider(this).get(MatchViewModel.class);
        matchId = getIntent().getIntExtra("match_id", -1);

        initializeViews();
        loadMatchDetails();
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
        noScorecardText = findViewById(R.id.noScorecardText);
        scorecardRecyclerView = findViewById(R.id.scorecardRecyclerView);
        scoringButton = findViewById(R.id.scoringButton);
        deleteButton = findViewById(R.id.deleteButton);

        scoringButton.setOnClickListener(v -> navigateToScoring());
        deleteButton.setOnClickListener(v -> confirmDelete());
    }

    private void loadMatchDetails() {
        // Try to get data from intent extras first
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
            if (status.equals("Live")) {
                matchStatus.setTextColor(getColor(R.color.live_red));
                scoringButton.setVisibility(View.VISIBLE);
            } else if (status.equals("Completed")) {
                matchStatus.setTextColor(getColor(R.color.green_600));
                scoringButton.setVisibility(View.GONE);
            } else {
                // "Not Started" — allow starting the scoring
                matchStatus.setTextColor(getColor(R.color.yellow_400));
                scoringButton.setVisibility(View.VISIBLE);
                scoringButton.setText("Start Scoring");
            }
        } else {
            // Default: show scoring button
            scoringButton.setVisibility(View.VISIBLE);
        }

        if (venue != null && !venue.isEmpty()) {
            venueText.setText(venue);
        }

        if (ground != null && !ground.isEmpty()) {
            groundText.setText(ground);
        }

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

        // Default score display
        team1Score.setText("Yet to bat");
        team2Score.setText("Yet to bat");

        // Show no scorecard message
        noScorecardText.setVisibility(View.VISIBLE);
        scorecardRecyclerView.setVisibility(View.GONE);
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

