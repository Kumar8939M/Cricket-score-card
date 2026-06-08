package com.cricket.scorer.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.cricket.scorer.R;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.viewmodels.MatchViewModel;

public class PlanTournamentsFragment extends Fragment {
    private Match tournament;
    private int tournamentId;
    private MatchViewModel matchViewModel;
    
    private TextView tournamentTitle;
    private TextView team1NameText, team2NameText;
    private TextView matchTypeText, dateText, venueText, groundText;
    private TextView tossWinnerText, battingFirstText, totalOversText;
    private TextView statusText, matchIdText;
    private Button editButton, deleteButton;

    public static PlanTournamentsFragment newInstance(int matchId) {
        PlanTournamentsFragment fragment = new PlanTournamentsFragment();
        Bundle args = new Bundle();
        args.putInt("tournament_id", matchId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            tournamentId = getArguments().getInt("tournament_id", -1);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_plan_tournaments, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initializeViews(view);
        matchViewModel = new ViewModelProvider(this).get(MatchViewModel.class);
        setupClickListeners();
        loadTournamentDetails();
    }

    private void initializeViews(View view) {
        tournamentTitle = view.findViewById(R.id.tournamentTitle);
        team1NameText = view.findViewById(R.id.team1Name);
        team2NameText = view.findViewById(R.id.team2Name);
        matchTypeText = view.findViewById(R.id.matchType);
        dateText = view.findViewById(R.id.matchDate);
        venueText = view.findViewById(R.id.venue);
        groundText = view.findViewById(R.id.ground);
        tossWinnerText = view.findViewById(R.id.tossWinner);
        battingFirstText = view.findViewById(R.id.battingFirst);
        totalOversText = view.findViewById(R.id.totalOvers);
        statusText = view.findViewById(R.id.status);
        matchIdText = view.findViewById(R.id.matchId);
        editButton = view.findViewById(R.id.editButton);
        deleteButton = view.findViewById(R.id.deleteButton);
    }

    private void loadTournamentDetails() {
        if (tournamentId != -1) {
            matchViewModel.getMatchById(tournamentId).observe(getViewLifecycleOwner(), match -> {
                if (match != null) {
                    tournament = match;
                    populateTournamentDetails();
                }
            });
        }
    }

    private void populateTournamentDetails() {
        if (tournament != null) {
            tournamentTitle.setText(tournament.team1Name + " vs " + tournament.team2Name);
            team1NameText.setText("Team 1: " + tournament.team1Name);
            team2NameText.setText("Team 2: " + tournament.team2Name);
            matchTypeText.setText("Match Type: " + tournament.matchType);
            dateText.setText("Date: " + tournament.matchDate);
            venueText.setText("Venue: " + tournament.location);
            groundText.setText("Ground: " + tournament.groundName);
            tossWinnerText.setText("Toss Winner: " + (tournament.tossWinner != null ? tournament.tossWinner : "N/A"));
            battingFirstText.setText("Batting First: " + (tournament.battingFirst != null ? tournament.battingFirst : "N/A"));
            totalOversText.setText("Total Overs: " + tournament.customOvers);
            statusText.setText("Status: " + tournament.status);
            matchIdText.setText("Tournament ID: " + tournament.id);
        }
    }

    private void setupClickListeners() {
        editButton.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Edit tournament coming soon", Toast.LENGTH_SHORT).show();
        });

        deleteButton.setOnClickListener(v -> {
            if (tournament != null) {
                matchViewModel.deleteMatch(tournament.id);
                Toast.makeText(getContext(), "Tournament deleted", Toast.LENGTH_SHORT).show();
                // Navigate back
                if (getActivity() != null) {
                    getActivity().onBackPressed();
                }
            }
        });
    }
}
