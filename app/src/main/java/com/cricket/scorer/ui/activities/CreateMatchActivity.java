package com.cricket.scorer.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.cricket.scorer.R;
import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.utils.SessionManager;
import com.cricket.scorer.viewmodels.MatchViewModel;

public class CreateMatchActivity extends AppCompatActivity {
    private RadioGroup matchTypeGroup;
    private RadioButton radioT20, radioODI, radioCustom;
    private LinearLayout customOversLayout;
    private EditText customOversEditText;
    private EditText team1NameEditText, team2NameEditText;
    private EditText venueEditText, groundNameEditText;
    private RadioGroup tossWinnerGroup, battingFirstGroup;
    private RadioButton tossTeam1, tossTeam2, batTeam1, batTeam2;
    private Button startMatchButton;
    private ImageView backButton;
    private MatchViewModel matchViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_match);

        matchViewModel = new ViewModelProvider(this).get(MatchViewModel.class);
        initializeViews();
        setupListeners();
        observeViewModel();
    }

    private void initializeViews() {
        matchTypeGroup = findViewById(R.id.matchTypeGroup);
        radioT20 = findViewById(R.id.radioT20);
        radioODI = findViewById(R.id.radioODI);
        radioCustom = findViewById(R.id.radioCustom);
        customOversLayout = findViewById(R.id.customOversLayout);
        customOversEditText = findViewById(R.id.customOversEditText);
        team1NameEditText = findViewById(R.id.team1NameEditText);
        team2NameEditText = findViewById(R.id.team2NameEditText);
        venueEditText = findViewById(R.id.venueEditText);
        groundNameEditText = findViewById(R.id.groundNameEditText);
        tossWinnerGroup = findViewById(R.id.tossWinnerGroup);
        battingFirstGroup = findViewById(R.id.battingFirstGroup);
        tossTeam1 = findViewById(R.id.tossTeam1);
        tossTeam2 = findViewById(R.id.tossTeam2);
        batTeam1 = findViewById(R.id.batTeam1);
        batTeam2 = findViewById(R.id.batTeam2);
        startMatchButton = findViewById(R.id.startMatchButton);
        backButton = findViewById(R.id.backButton);

        View btnSelectTeam1 = findViewById(R.id.btnSelectTeam1);
        View btnSelectTeam2 = findViewById(R.id.btnSelectTeam2);
        if (btnSelectTeam1 != null) {
            btnSelectTeam1.setOnClickListener(v -> pickSavedTeam(true));
        }
        if (btnSelectTeam2 != null) {
            btnSelectTeam2.setOnClickListener(v -> pickSavedTeam(false));
        }
    }

    private void pickSavedTeam(boolean isTeam1) {
        new Thread(() -> {
            java.util.List<com.cricket.scorer.models.Team> teams =
                    CricketScorerDatabase.getDatabase(getApplicationContext()).teamDao().getAllTeams();
            runOnUiThread(() -> {
                if (teams == null || teams.isEmpty()) {
                    Toast.makeText(this, "No saved teams found. You can type any name.", Toast.LENGTH_SHORT).show();
                    return;
                }
                String[] names = new String[teams.size()];
                for (int i = 0; i < teams.size(); i++) {
                    names[i] = teams.get(i).teamName;
                }
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Select " + (isTeam1 ? "Team 1" : "Team 2"))
                        .setItems(names, (dialog, which) -> {
                            if (isTeam1) {
                                team1NameEditText.setText(names[which]);
                            } else {
                                team2NameEditText.setText(names[which]);
                            }
                            updateRadioLabels();
                        })
                        .show();
            });
        }).start();
    }

    private void setupListeners() {
        backButton.setOnClickListener(v -> finish());

        // Show/hide custom overs field
        matchTypeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioCustom) {
                customOversLayout.setVisibility(View.VISIBLE);
            } else {
                customOversLayout.setVisibility(View.GONE);
            }
        });

        // Update toss/batting radio labels when team names change
        team1NameEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) updateRadioLabels();
        });
        team2NameEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) updateRadioLabels();
        });

        startMatchButton.setOnClickListener(v -> createAndStartMatch());
    }

    private void updateRadioLabels() {
        String t1 = team1NameEditText.getText().toString().trim();
        String t2 = team2NameEditText.getText().toString().trim();
        if (!t1.isEmpty()) {
            tossTeam1.setText(t1);
            batTeam1.setText(t1);
        }
        if (!t2.isEmpty()) {
            tossTeam2.setText(t2);
            batTeam2.setText(t2);
        }
    }

    private void createAndStartMatch() {
        String team1Name = team1NameEditText.getText().toString().trim();
        String team2Name = team2NameEditText.getText().toString().trim();
        String venue = venueEditText.getText().toString().trim();
        String groundName = groundNameEditText.getText().toString().trim();

        if (team1Name.isEmpty() || team2Name.isEmpty()) {
            Toast.makeText(this, "Please enter both team names", Toast.LENGTH_SHORT).show();
            return;
        }

        // Determine match type & overs
        String matchType;
        int overs;
        if (radioT20.isChecked()) {
            matchType = "T20";
            overs = 20;
        } else if (radioODI.isChecked()) {
            matchType = "ODI";
            overs = 50;
        } else {
            matchType = "Custom";
            String customOversStr = customOversEditText.getText().toString().trim();
            if (customOversStr.isEmpty()) {
                Toast.makeText(this, "Please enter number of overs", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                overs = Integer.parseInt(customOversStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show();
                return;
            }
            if (overs < 1 || overs > 100) {
                Toast.makeText(this, "Overs must be between 1 and 100", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Toss info
        String tossWinner = tossTeam1.isChecked() ? team1Name : team2Name;
        String battingFirst = batTeam1.isChecked() ? team1Name : team2Name;

        // Create Match object
        Match match = new Match(0, 0, team1Name, team2Name, matchType);
        match.customOvers = overs;
        match.location = venue;
        match.groundName = groundName;
        match.tossWinner = tossWinner;
        match.battingFirst = battingFirst;
        match.isLive = true;
        match.status = "Live";
        match.matchDate = System.currentTimeMillis();
        
        // Set userId from current logged-in user
        SessionManager session = new SessionManager(this);
        match.userId = session.getToken(); // Firebase UID

        // Save to local database first to get match_id, then navigate
        startMatchButton.setEnabled(false);

        // Store final values for use in background thread
        final String finalTeam1 = team1Name;
        final String finalTeam2 = team2Name;
        final String finalMatchType = matchType;
        final int finalOvers = overs;
        final String finalTossWinner = tossWinner;
        final String finalBattingFirst = battingFirst;
        final String finalVenue = venue;
        final String finalGroundName = groundName;

        new Thread(() -> {
            try {
                // Insert to local DB and get the generated match_id
                long matchId = CricketScorerDatabase.getDatabase(getApplicationContext())
                        .matchDao().insertMatch(match);

                // Update match object with the generated ID before syncing
                match.id = (int) matchId;

                // Sync to Firestore cloud in background (fire-and-forget)
                matchViewModel.createMatch(match);

                // Navigate to ScoringActivity on main thread with the match_id
                runOnUiThread(() -> {
                    Intent intent = new Intent(CreateMatchActivity.this, ScoringActivity.class);
                    intent.putExtra("match_id", (int) matchId);
                    intent.putExtra("team1_name", finalTeam1);
                    intent.putExtra("team2_name", finalTeam2);
                    intent.putExtra("match_type", finalMatchType);
                    intent.putExtra("total_overs", finalOvers);
                    intent.putExtra("toss_winner", finalTossWinner);
                    intent.putExtra("batting_first", finalBattingFirst);
                    intent.putExtra("venue", finalVenue);
                    intent.putExtra("ground_name", finalGroundName);
                    startActivity(intent);
                    finish();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(CreateMatchActivity.this, "Failed to create match: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    startMatchButton.setEnabled(true);
                });
            }
        }).start();
    }

    private void observeViewModel() {
        matchViewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
                startMatchButton.setEnabled(true);
            }
        });
    }
}

