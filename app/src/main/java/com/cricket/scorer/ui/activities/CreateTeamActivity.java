package com.cricket.scorer.ui.activities;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Button;
import android.widget.ImageView;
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
    private TeamViewModel teamViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_team);

        initializeViews();
        teamViewModel = new ViewModelProvider(this).get(TeamViewModel.class);
        setupClickListeners();
        observeViewModel();
    }

    private void initializeViews() {
        teamNameEditText = findViewById(R.id.teamNameEditText);
        captainNameEditText = findViewById(R.id.captainNameEditText);
        shortNameEditText = findViewById(R.id.shortNameEditText);
        createButton = findViewById(R.id.createButton);
        backButton = findViewById(R.id.backButton);
    }

    private void setupClickListeners() {
        createButton.setOnClickListener(v -> createTeam());
        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }
    }

    private void createTeam() {
        String teamName = teamNameEditText.getText().toString().trim();
        String captainName = captainNameEditText.getText().toString().trim();
        String shortName = shortNameEditText.getText().toString().trim();

        if (teamName.isEmpty() || captainName.isEmpty() || shortName.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Team team = new Team(teamName, "", captainName, 0);
        team.shortName = shortName;

        createButton.setEnabled(false);
        teamViewModel.createTeam(team);
    }

    private void observeViewModel() {
        teamViewModel.getTeams().observe(this, teams -> {
            if (teams != null && !teams.isEmpty()) {
                Toast.makeText(CreateTeamActivity.this, "Team created successfully", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        teamViewModel.getErrorMessage().observe(this, errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty()) {
                Toast.makeText(CreateTeamActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                createButton.setEnabled(true);
            }
        });
    }
}
