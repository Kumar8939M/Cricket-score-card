package com.cricket.scorer.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cricket.scorer.R;
import com.cricket.scorer.adapters.TeamAdapter;
import com.cricket.scorer.models.Team;
import com.cricket.scorer.ui.activities.CreateTeamActivity;
import com.cricket.scorer.ui.activities.MainActivity;
import com.cricket.scorer.viewmodels.TeamViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class TeamsFragment extends Fragment implements TeamAdapter.OnTeamClickListener {
    private RecyclerView teamsRecyclerView;
    private FloatingActionButton createTeamButton;
    private ProgressBar progressBar;
    private TextView emptyView;
    private TeamAdapter teamAdapter;
    private TeamViewModel teamViewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_teams, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        teamViewModel = new ViewModelProvider(this).get(TeamViewModel.class);
        setupRecyclerView();
        setupClickListeners();
        observeViewModel();

        teamViewModel.loadTeams();
    }

    private void initializeViews(View view) {
        teamsRecyclerView = view.findViewById(R.id.teamsRecyclerView);
        createTeamButton = view.findViewById(R.id.createTeamButton);
        progressBar = view.findViewById(R.id.progressBar);
        emptyView = view.findViewById(R.id.emptyView);
    }

    private void setupRecyclerView() {
        teamAdapter = new TeamAdapter(this);
        teamsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        teamsRecyclerView.setAdapter(teamAdapter);
    }

    private void setupClickListeners() {
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBackToHome();
            }
        });

        createTeamButton.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), CreateTeamActivity.class);
            startActivity(intent);
        });
    }

    private void goBackToHome() {
        if (requireActivity() instanceof MainActivity) {
            ((MainActivity) requireActivity()).showHomeFragment();
        } else {
            requireActivity().getSupportFragmentManager().popBackStack();
        }
    }

    private void observeViewModel() {
        // Observe teams
        teamViewModel.getTeams().observe(getViewLifecycleOwner(), teams -> {
            if (teams != null && !teams.isEmpty()) {
                teamAdapter.setTeams(teams);
                teamsRecyclerView.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);
            } else {
                emptyView.setVisibility(View.VISIBLE);
                teamsRecyclerView.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);
            }
        });

        // Observe loading state
        teamViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading) {
                progressBar.setVisibility(View.VISIBLE);
                teamsRecyclerView.setVisibility(View.GONE);
                emptyView.setVisibility(View.GONE);
            }
        });

        // Observe errors
        teamViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                progressBar.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void onTeamClick(Team team) {
        showTeamRosterDialog(team);
    }

    private void showTeamRosterDialog(Team team) {
        new Thread(() -> {
            com.cricket.scorer.database.CricketScorerDatabase db =
                    com.cricket.scorer.database.CricketScorerDatabase.getDatabase(requireContext());
            java.util.List<com.cricket.scorer.models.Player> players = db.playerDao().getPlayersByTeam(team.id);

            if (getActivity() == null) return;
            requireActivity().runOnUiThread(() -> {
                StringBuilder msg = new StringBuilder();
                msg.append("Captain: ").append(team.captainName != null ? team.captainName : "-")
                   .append("\nMatches: ").append(team.totalMatches)
                   .append(" | Wins: ").append(team.wins)
                   .append(" | Losses: ").append(team.losses)
                   .append("\n\n--- SQUAD PLAYERS (").append(players.size()).append(") ---\n");

                if (players.isEmpty()) {
                    msg.append("No players added to this squad yet.");
                } else {
                    for (com.cricket.scorer.models.Player p : players) {
                        msg.append("• ").append(p.playerName)
                           .append(" (").append(p.role != null ? p.role : "Player");
                        if (p.jerseyNumber > 0) msg.append(", #").append(p.jerseyNumber);
                        msg.append(")\n");
                    }
                }

                new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle(team.teamName)
                        .setMessage(msg.toString())
                        .setPositiveButton("+ Add Player", (d, w) -> showAddPlayerDialog(team))
                        .setNegativeButton("Close", null)
                        .show();
            });
        }).start();
    }

    private void showAddPlayerDialog(Team team) {
        android.widget.LinearLayout layout = new android.widget.LinearLayout(requireContext());
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 16);

        android.widget.EditText nameInput = new android.widget.EditText(requireContext());
        nameInput.setHint("Player Name");
        layout.addView(nameInput);

        android.widget.Spinner roleSpinner = new android.widget.Spinner(requireContext());
        String[] roles = {"Batsman", "Bowler", "All-Rounder", "Wicket-Keeper"};
        android.widget.ArrayAdapter<String> roleAdapter = new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_dropdown_item, roles);
        roleSpinner.setAdapter(roleAdapter);
        layout.addView(roleSpinner);

        android.widget.EditText jerseyInput = new android.widget.EditText(requireContext());
        jerseyInput.setHint("Jersey Number (e.g. 18)");
        jerseyInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(jerseyInput);

        android.widget.Spinner styleSpinner = new android.widget.Spinner(requireContext());
        String[] styles = {"Right-hand bat", "Left-hand bat"};
        android.widget.ArrayAdapter<String> styleAdapter = new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_dropdown_item, styles);
        styleSpinner.setAdapter(styleAdapter);
        layout.addView(styleSpinner);

        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Add Player to " + team.teamName)
                .setView(layout)
                .setPositiveButton("Add", (dialog, which) -> {
                    String pName = nameInput.getText().toString().trim();
                    if (pName.isEmpty()) {
                        Toast.makeText(getContext(), "Player name is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String role = roles[roleSpinner.getSelectedItemPosition()];
                    String style = styles[styleSpinner.getSelectedItemPosition()];
                    int jersey = 0;
                    try {
                        String jStr = jerseyInput.getText().toString().trim();
                        if (!jStr.isEmpty()) jersey = Integer.parseInt(jStr);
                    } catch (NumberFormatException ignored) {}

                    com.cricket.scorer.models.Player newPlayer =
                            new com.cricket.scorer.models.Player(team.id, pName, role, jersey, style);

                    new Thread(() -> {
                        com.cricket.scorer.database.CricketScorerDatabase db =
                                com.cricket.scorer.database.CricketScorerDatabase.getDatabase(requireContext());
                        db.playerDao().insertPlayer(newPlayer);
                        if (getActivity() != null) {
                            requireActivity().runOnUiThread(() ->
                                    Toast.makeText(getContext(), pName + " added to " + team.teamName, Toast.LENGTH_SHORT).show());
                        }
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onTeamEdit(Team team) {
        // Navigate to CreateTeamActivity with pre-filled data
        Intent intent = new Intent(requireContext(), CreateTeamActivity.class);
        intent.putExtra("team_id", team.id);
        intent.putExtra("team_name", team.teamName);
        intent.putExtra("captain_name", team.captainName);
        intent.putExtra("short_name", team.shortName);
        startActivity(intent);
    }

    @Override
    public void onTeamDelete(Team team) {
        teamViewModel.deleteTeam(team.id);
        Toast.makeText(getContext(), "Deleted: " + team.teamName, Toast.LENGTH_SHORT).show();
    }
}
