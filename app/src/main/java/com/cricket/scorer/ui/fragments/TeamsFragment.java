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
        // Show team info dialog
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(team.teamName)
                .setMessage("Captain: " + team.captainName +
                        "\nShort Name: " + (team.shortName != null ? team.shortName : "-") +
                        "\nMatches: " + team.totalMatches +
                        "\nWins: " + team.wins +
                        "\nLosses: " + team.losses)
                .setPositiveButton("OK", null)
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
