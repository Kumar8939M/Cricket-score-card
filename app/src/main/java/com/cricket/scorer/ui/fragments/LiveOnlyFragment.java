package com.cricket.scorer.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cricket.scorer.R;
import com.cricket.scorer.adapters.MatchAdapter;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.ui.activities.CreateMatchActivity;
import com.cricket.scorer.ui.activities.LiveMatchViewActivity;
import com.cricket.scorer.viewmodels.MatchViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class LiveOnlyFragment extends Fragment implements MatchAdapter.OnMatchClickListener {
    private RecyclerView liveMatchesListRecyclerView;
    private TextView liveMatchesTitle;
    private FloatingActionButton createMatchButton;
    private ProgressBar progressBar;
    private TextView emptyView;
    private MatchAdapter liveMatchAdapter;
    private MatchViewModel matchViewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_live_only, container, false);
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
        liveMatchesListRecyclerView = view.findViewById(R.id.liveMatchesListRecyclerView);
        liveMatchesTitle = view.findViewById(R.id.liveMatchesTitle);
        createMatchButton = view.findViewById(R.id.createMatchButton);
        progressBar = view.findViewById(R.id.progressBar);
        emptyView = view.findViewById(R.id.emptyView);
    }

    private void setupRecyclerView() {
        liveMatchAdapter = new MatchAdapter(this);
        liveMatchesListRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        liveMatchesListRecyclerView.setAdapter(liveMatchAdapter);
        liveMatchesListRecyclerView.setNestedScrollingEnabled(false);
    }

    private void setupClickListeners() {
        createMatchButton.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), CreateMatchActivity.class);
            startActivity(intent);
        });
    }

    private void observeViewModel() {
        matchViewModel.getLiveMatches().observe(getViewLifecycleOwner(), matches -> {
            if (matches != null && !matches.isEmpty()) {
                liveMatchAdapter.setMatches(matches);
                liveMatchesTitle.setVisibility(View.VISIBLE);
                liveMatchesListRecyclerView.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);
            } else {
                liveMatchesTitle.setVisibility(View.GONE);
                liveMatchesListRecyclerView.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
                progressBar.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void onMatchClick(Match match) {
        Intent intent = new Intent(requireContext(), LiveMatchViewActivity.class);
        intent.putExtra("match_id", match.id);
        startActivity(intent);
    }

    @Override
    public void onEditMatch(Match match) {
        // Not applicable for live view
    }

    @Override
    public void onDeleteMatch(Match match) {
        // Not applicable for live view
    }

    @Override
    public void onResume() {
        super.onResume();
        matchViewModel.loadLiveMatches();
    }
}
