package com.cricket.scorer.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cricket.scorer.R;
import com.cricket.scorer.adapters.MatchAdapter;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.ui.activities.MatchDetailActivity;
import com.cricket.scorer.utils.SessionManager;
import com.cricket.scorer.viewmodels.MatchViewModel;

public class MyMatchesFragment extends Fragment implements MatchAdapter.OnMatchClickListener {
    private RecyclerView matchesRecyclerView;
    private ProgressBar progressBar;
    private TextView emptyView;
    private Button btnAllMatches, btnMyMatches;
    private MatchAdapter matchAdapter;
    private MatchViewModel matchViewModel;
    private boolean isShowingMyMatches = true;
    private String userId;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_my_matches, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        matchViewModel = new ViewModelProvider(this).get(MatchViewModel.class);
        setupRecyclerView();
        setupButtonListeners();
        observeViewModel();

        // Get current logged-in user's Firebase UID
        SessionManager session = new SessionManager(requireContext());
        userId = session.getToken();
        
        // Load both datasets
        matchViewModel.loadLiveMatches();
        
        if (userId != null && !userId.isEmpty()) {
            matchViewModel.loadUserMatches(userId);
        } else {
            emptyView.setText("Please log in to view your matches");
        }
    }

    private void initializeViews(View view) {
        matchesRecyclerView = view.findViewById(R.id.matchesRecyclerView);
        progressBar = view.findViewById(R.id.progressBar);
        emptyView = view.findViewById(R.id.emptyView);
        btnAllMatches = view.findViewById(R.id.btnAllMatches);
        btnMyMatches = view.findViewById(R.id.btnMyMatches);
    }

    private void setupRecyclerView() {
        matchAdapter = new MatchAdapter(this);
        matchesRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        matchesRecyclerView.setAdapter(matchAdapter);
    }

    private void setupButtonListeners() {
        btnAllMatches.setOnClickListener(v -> {
            if (!isShowingMyMatches) return; // Already showing all
            switchToAllMatches();
        });

        btnMyMatches.setOnClickListener(v -> {
            if (isShowingMyMatches) return; // Already showing my matches
            switchToMyMatches();
        });
    }

    private void switchToAllMatches() {
        isShowingMyMatches = false;
        updateButtonStates();
        renderMatches(matchViewModel.getLiveMatches().getValue(), "No live matches available");
    }

    private void switchToMyMatches() {
        isShowingMyMatches = true;
        updateButtonStates();
        renderMatches(matchViewModel.getUserMatches().getValue(), "You haven't created any matches yet");
    }

    private void renderMatches(java.util.List<Match> matches, String emptyText) {
        if (matches != null && !matches.isEmpty()) {
            matchAdapter.setMatches(matches);
            matchesRecyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            progressBar.setVisibility(View.GONE);
        } else {
            matchAdapter.setMatches(null);
            emptyView.setText(emptyText);
            emptyView.setVisibility(View.VISIBLE);
            matchesRecyclerView.setVisibility(View.GONE);
            progressBar.setVisibility(View.GONE);
        }
    }

    private void updateButtonStates() {
        if (isShowingMyMatches) {
            // My Matches is active (indigo_600)
            btnMyMatches.setBackgroundTintList(
                    getResources().getColorStateList(R.color.indigo_600));
            btnMyMatches.setTextColor(getResources().getColor(R.color.white));
            btnMyMatches.setAlpha(1.0f);
            
            // All Matches is inactive (white)
            btnAllMatches.setBackgroundTintList(
                    getResources().getColorStateList(R.color.white));
            btnAllMatches.setTextColor(getResources().getColor(R.color.gray_700));
            btnAllMatches.setAlpha(0.7f);
        } else {
            // All Matches is active (indigo_600)
            btnAllMatches.setBackgroundTintList(
                    getResources().getColorStateList(R.color.indigo_600));
            btnAllMatches.setTextColor(getResources().getColor(R.color.white));
            btnAllMatches.setAlpha(1.0f);
            
            // My Matches is inactive (white)
            btnMyMatches.setBackgroundTintList(
                    getResources().getColorStateList(R.color.white));
            btnMyMatches.setTextColor(getResources().getColor(R.color.gray_700));
            btnMyMatches.setAlpha(0.7f);
        }
    }

    private void observeViewModel() {
        // Observe user matches
        matchViewModel.getUserMatches().observe(getViewLifecycleOwner(), matches -> {
            if (isShowingMyMatches) {
                renderMatches(matches, "You haven't created any matches yet");
            }
        });

        // Observe live matches
        matchViewModel.getLiveMatches().observe(getViewLifecycleOwner(), matches -> {
            if (!isShowingMyMatches) {
                renderMatches(matches, "No live matches available");
            }
        });

        // Observe loading state
        matchViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading) {
                progressBar.setVisibility(View.VISIBLE);
                matchesRecyclerView.setVisibility(View.GONE);
                emptyView.setVisibility(View.GONE);
            }
        });

        // Observe errors
        matchViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                progressBar.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void onMatchClick(Match match) {
        Intent intent = new Intent(requireContext(), MatchDetailActivity.class);
        intent.putExtra("match_id", match.id);
        intent.putExtra("team1_name", match.team1Name);
        intent.putExtra("team2_name", match.team2Name);
        intent.putExtra("match_type", match.matchType);
        intent.putExtra("total_overs", match.customOvers);
        intent.putExtra("status", match.status);
        intent.putExtra("venue", match.location);
        intent.putExtra("ground_name", match.groundName);
        intent.putExtra("toss_winner", match.tossWinner);
        intent.putExtra("batting_first", match.battingFirst);
        intent.putExtra("match_date", match.matchDate);
        startActivity(intent);
    }

    @Override
    public void onEditMatch(Match match) {
        Toast.makeText(getContext(), "Edit: " + match.team1Name + " vs " + match.team2Name, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteMatch(Match match) {
        if (getContext() == null) return;
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Delete Match?")
                .setMessage("Are you sure you want to delete \"" + match.team1Name + " vs " + match.team2Name + "\"?\n\nThis will permanently delete all balls and scorecard records.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    matchViewModel.deleteMatch(match.id);
                    Toast.makeText(getContext(), "Match deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
