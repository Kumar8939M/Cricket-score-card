package com.cricket.scorer.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.cricket.scorer.ui.activities.MainActivity;
import com.cricket.scorer.viewmodels.MatchViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class TournamentsFragment extends Fragment implements MatchAdapter.OnMatchClickListener {
    private RecyclerView tournamentsRecyclerView;
    private FloatingActionButton createTournamentButton;
    private ProgressBar progressBar;
    private TextView emptyStateTextView;
    private MatchViewModel matchViewModel;
    private MatchAdapter matchAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tournaments, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        matchViewModel = new ViewModelProvider(this).get(MatchViewModel.class);
        setupRecyclerView();
        setupClickListeners();
        observeViewModel();

        matchViewModel.loadLiveMatches();
    }

    private void initializeViews(View view) {
        tournamentsRecyclerView = view.findViewById(R.id.tournamentsRecyclerView);
        createTournamentButton = view.findViewById(R.id.createTournamentButton);
        progressBar = view.findViewById(R.id.progressBar);
        emptyStateTextView = view.findViewById(R.id.emptyView);
    }

    private void setupRecyclerView() {
        matchAdapter = new MatchAdapter(this);
        tournamentsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        tournamentsRecyclerView.setAdapter(matchAdapter);
    }

    private void setupClickListeners() {
        createTournamentButton.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Create Tournament coming soon", Toast.LENGTH_SHORT).show();
        });
    }

    private void observeViewModel() {
        // Observe live matches (used as tournament matches for now)
        matchViewModel.getLiveMatches().observe(getViewLifecycleOwner(), matches -> {
            if (matches != null && !matches.isEmpty()) {
                matchAdapter.setMatches(matches);
                tournamentsRecyclerView.setVisibility(View.VISIBLE);
                emptyStateTextView.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);
            } else {
                emptyStateTextView.setVisibility(View.VISIBLE);
                tournamentsRecyclerView.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);
            }
        });

        // Observe loading state
        matchViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading) {
                progressBar.setVisibility(View.VISIBLE);
                tournamentsRecyclerView.setVisibility(View.GONE);
                emptyStateTextView.setVisibility(View.GONE);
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
        if (getActivity() instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) getActivity();
            mainActivity.navigateToFragment(PlanTournamentsFragment.newInstance(match.id), true);
        }
    }

    @Override
    public void onEditMatch(Match match) {
        Toast.makeText(getContext(), "Edit: " + match.team1Name + " vs " + match.team2Name, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteMatch(Match match) {
        matchViewModel.deleteMatch(match.id);
        Toast.makeText(getContext(), "Match deleted", Toast.LENGTH_SHORT).show();
    }
}
