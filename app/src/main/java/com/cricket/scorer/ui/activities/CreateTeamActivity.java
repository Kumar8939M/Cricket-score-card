package com.cricket.scorer.ui.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.cricket.scorer.R;
import com.cricket.scorer.models.Team;
import com.cricket.scorer.viewmodels.TeamViewModel;

public class CreateTeamActivity extends AppCompatActivity {
    private EditText teamNameEditText;
    private EditText captainNameEditText;
    private EditText shortNameEditText;
    private Button createButton;
    private ImageView backButton;
    private TextView titleText;
    private TeamViewModel teamViewModel;

    private int teamId = -1;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_team);

        teamViewModel = new ViewModelProvider(this).get(TeamViewModel.class);
        initializeViews();
        checkIntentExtras();
        setupClickListeners();
    }

    private void initializeViews() {
        teamNameEditText = findViewById(R.id.teamNameEditText);
        captainNameEditText = findViewById(R.id.captainNameEditText);
        shortNameEditText = findViewById(R.id.shortNameEditText);
        createButton = findViewById(R.id.createButton);
        backButton = findViewById(R.id.backButton);
        titleText = findViewById(R.id.createTeamTitle);
    }

    private void checkIntentExtras() {
        teamId = getIntent().getIntExtra("team_id", -1);
        if (teamId > 0) {
            isEditMode = true;
            String name = getIntent().getStringExtra("team_name");
            String captain = getIntent().getStringExtra("captain_name");
            String shortName = getIntent().getStringExtra("short_name");

            if (name != null) teamNameEditText.setText(name);
            if (captain != null) captainNameEditText.setText(captain);
            if (shortName != null) shortNameEditText.setText(shortName);

            createButton.setText("Update Team");
            if (titleText != null) {
                titleText.setText("Edit Team");
            }
        }
    }

    private void setupClickListeners() {
        createButton.setOnClickListener(v -> saveTeam());
        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }
    }

    private void saveTeam() {
        String teamName = teamNameEditText.getText().toString().trim();
        String captainName = captainNameEditText.getText().toString().trim();
        String shortName = shortNameEditText.getText().toString().trim();

        if (teamName.isEmpty() || captainName.isEmpty() || shortName.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        createButton.setEnabled(false);

        if (isEditMode) {
            Team team = new Team(teamName, "", captainName, 0);
            team.id = teamId;
            team.shortName = shortName;
            teamViewModel.updateTeam(team);
            Toast.makeText(this, "Team updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Team team = new Team(teamName, "", captainName, 0);
            team.shortName = shortName;
            teamViewModel.createTeam(team);
            Toast.makeText(this, "Team created successfully", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
