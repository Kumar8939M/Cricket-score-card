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
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cricket.scorer.R;
import com.cricket.scorer.adapters.MatchAdapter;
import com.cricket.scorer.adapters.PlayerAdapter;
import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.BattingScorecard;
import com.cricket.scorer.models.BowlingScorecard;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.models.Player;
import com.cricket.scorer.ui.activities.CreateMatchActivity;
import com.cricket.scorer.ui.activities.LiveMatchViewActivity;
import com.cricket.scorer.ui.activities.MatchDetailActivity;
import com.cricket.scorer.utils.SessionManager;
import com.cricket.scorer.viewmodels.MatchViewModel;
import com.cricket.scorer.viewmodels.PlayerViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LiveMatchesFragment extends Fragment implements PlayerAdapter.OnPlayerClickListener, MatchAdapter.OnMatchClickListener {
    private RecyclerView playersRecyclerView;
    private RecyclerView liveMatchesListRecyclerView;
    private TextView liveMatchesTitle;
    private View noLiveMatchesCard;
    private TextView tabBatters;
    private TextView tabBowlers;
    private FloatingActionButton createMatchButton;
    private ProgressBar progressBar;
    private TextView emptyView;
    private PlayerAdapter playerAdapter;
    private MatchAdapter liveMatchAdapter;
    private MatchViewModel matchViewModel;

    private boolean isBattersTab = true;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_live_matches, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        matchViewModel = new ViewModelProvider(this).get(MatchViewModel.class);
        setupRecyclerView();
        setupClickListeners(view);
        setupWelcomeText(view);
        observeViewModel();

        loadTopPerformers();
        matchViewModel.loadLiveMatches();
    }

    private void initializeViews(View view) {
        playersRecyclerView = view.findViewById(R.id.liveMatchesRecyclerView);
        liveMatchesListRecyclerView = view.findViewById(R.id.liveMatchesListRecyclerView);
        liveMatchesTitle = view.findViewById(R.id.liveMatchesTitle);
        noLiveMatchesCard = view.findViewById(R.id.noLiveMatchesCard);
        tabBatters = view.findViewById(R.id.tabBatters);
        tabBowlers = view.findViewById(R.id.tabBowlers);
        createMatchButton = view.findViewById(R.id.createMatchButton);
        progressBar = view.findViewById(R.id.progressBar);
        emptyView = view.findViewById(R.id.emptyView);
    }

    private void setupRecyclerView() {
        playerAdapter = new PlayerAdapter(this);
        playersRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        playersRecyclerView.setAdapter(playerAdapter);
        playersRecyclerView.setNestedScrollingEnabled(false);

        liveMatchAdapter = new MatchAdapter(this);
        liveMatchesListRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        liveMatchesListRecyclerView.setAdapter(liveMatchAdapter);
        liveMatchesListRecyclerView.setNestedScrollingEnabled(false);
    }

    private void setupWelcomeText(View view) {
        TextView welcomeTitle = view.findViewById(R.id.welcomeTitle);
        if (welcomeTitle != null && getActivity() != null) {
            SessionManager session = new SessionManager(requireContext());
            String userName = session.getUserName();
            if (userName != null && !userName.isEmpty()) {
                welcomeTitle.setText("Welcome, " + userName + " 🏏");
            } else {
                welcomeTitle.setText(getString(R.string.app_name));
            }
        }
    }

    private void setupClickListeners(View view) {
        createMatchButton.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), CreateMatchActivity.class);
            startActivity(intent);
        });

        Button createMatchInline = view.findViewById(R.id.createMatchButtonInline);
        if (createMatchInline != null) {
            createMatchInline.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), CreateMatchActivity.class);
                startActivity(intent);
            });
        }

        if (tabBatters != null) {
            tabBatters.setOnClickListener(v -> {
                if (isBattersTab) return;
                isBattersTab = true;
                updateTabStyles();
                loadTopPerformers();
            });
        }

        if (tabBowlers != null) {
            tabBowlers.setOnClickListener(v -> {
                if (!isBattersTab) return;
                isBattersTab = false;
                updateTabStyles();
                loadTopPerformers();
            });
        }
    }

    private void updateTabStyles() {
        if (isBattersTab) {
            tabBatters.setTextColor(getResources().getColor(R.color.white));
            tabBatters.setBackgroundResource(R.drawable.bg_pill_red);
            tabBatters.setBackgroundTintList(getResources().getColorStateList(R.color.indigo_600));

            tabBowlers.setTextColor(getResources().getColor(R.color.gray_600));
            tabBowlers.setBackgroundResource(android.R.color.transparent);
            tabBowlers.setBackgroundTintList(null);
        } else {
            tabBowlers.setTextColor(getResources().getColor(R.color.white));
            tabBowlers.setBackgroundResource(R.drawable.bg_pill_red);
            tabBowlers.setBackgroundTintList(getResources().getColorStateList(R.color.indigo_600));

            tabBatters.setTextColor(getResources().getColor(R.color.gray_600));
            tabBatters.setBackgroundResource(android.R.color.transparent);
            tabBatters.setBackgroundTintList(null);
        }
    }

    private void observeViewModel() {
        matchViewModel.getLiveMatches().observe(getViewLifecycleOwner(), matches -> {
            if (matches != null && !matches.isEmpty()) {
                liveMatchAdapter.setMatches(matches);
                liveMatchesTitle.setVisibility(View.VISIBLE);
                liveMatchesListRecyclerView.setVisibility(View.VISIBLE);
                if (noLiveMatchesCard != null) noLiveMatchesCard.setVisibility(View.GONE);
            } else {
                liveMatchAdapter.setMatches(null);
                liveMatchesTitle.setVisibility(View.GONE);
                liveMatchesListRecyclerView.setVisibility(View.GONE);
                if (noLiveMatchesCard != null) noLiveMatchesCard.setVisibility(View.VISIBLE);
            }
        });
    }

    private void loadTopPerformers() {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        new Thread(() -> {
            try {
                CricketScorerDatabase db = CricketScorerDatabase.getDatabase(requireContext());
                List<Player> topList = new ArrayList<>();

                if (isBattersTab) {
                    List<BattingScorecard> cards = db.battingScorecardDao().getAllBattingScorecards();
                    Map<String, int[]> statsMap = new HashMap<>(); // [runs, balls, 100s, matchesCount]
                    Map<String, Set<Integer>> matchSet = new HashMap<>();

                    if (cards != null) {
                        for (BattingScorecard c : cards) {
                            String name = c.playerName != null ? c.playerName.trim() : "Unknown";
                            int[] stat = statsMap.computeIfAbsent(name, k -> new int[3]);
                            stat[0] += c.runs;
                            stat[1] += c.ballsFaced;
                            if (c.runs >= 100) stat[2]++;
                            matchSet.computeIfAbsent(name, k -> new HashSet<>()).add(c.matchId);
                        }
                    }

                    int rank = 1;
                    for (Map.Entry<String, int[]> entry : statsMap.entrySet()) {
                        Player p = new Player();
                        p.playerName = entry.getKey();
                        p.role = "Batter";
                        p.totalRuns = entry.getValue()[0];
                        p.totalHundreds = entry.getValue()[2];
                        p.totalMatches = matchSet.containsKey(entry.getKey()) ? matchSet.get(entry.getKey()).size() : 1;
                        p.ranking = rank++;
                        p.rankingPoints = p.totalRuns;
                        topList.add(p);
                    }
                    topList.sort((a, b) -> Integer.compare(b.totalRuns, a.totalRuns));
                } else {
                    List<BowlingScorecard> cards = db.bowlingScorecardDao().getAllBowlingScorecards();
                    Map<String, int[]> statsMap = new HashMap<>(); // [wickets, runsConceded, balls]
                    Map<String, Set<Integer>> matchSet = new HashMap<>();

                    if (cards != null) {
                        for (BowlingScorecard c : cards) {
                            String name = c.playerName != null ? c.playerName.trim() : "Unknown";
                            int[] stat = statsMap.computeIfAbsent(name, k -> new int[3]);
                            stat[0] += c.wickets;
                            stat[1] += c.runsConceded;
                            stat[2] += c.balls;
                            matchSet.computeIfAbsent(name, k -> new HashSet<>()).add(c.matchId);
                        }
                    }

                    int rank = 1;
                    for (Map.Entry<String, int[]> entry : statsMap.entrySet()) {
                        Player p = new Player();
                        p.playerName = entry.getKey();
                        p.role = "Bowler";
                        p.totalWickets = entry.getValue()[0];
                        p.totalRuns = p.totalWickets; // points display
                        p.totalMatches = matchSet.containsKey(entry.getKey()) ? matchSet.get(entry.getKey()).size() : 1;
                        p.ranking = rank++;
                        p.rankingPoints = p.totalWickets;
                        topList.add(p);
                    }
                    topList.sort((a, b) -> Integer.compare(b.totalWickets, a.totalWickets));
                }

                // If fewer than 5 or no match cards yet, supplement with registered players from DB
                if (topList.isEmpty()) {
                    List<Player> dbPlayers = db.playerDao().getAllPlayers();
                    if (dbPlayers != null) {
                        for (Player p : dbPlayers) {
                            if (isBattersTab && ("Batsman".equalsIgnoreCase(p.role) || "All-rounder".equalsIgnoreCase(p.role) || p.role == null)) {
                                topList.add(p);
                            } else if (!isBattersTab && ("Bowler".equalsIgnoreCase(p.role) || "All-rounder".equalsIgnoreCase(p.role))) {
                                topList.add(p);
                            }
                        }
                    }
                }

                if (topList.size() > 5) {
                    topList = topList.subList(0, 5);
                }

                final List<Player> finalList = topList;
                if (getActivity() == null) return;
                requireActivity().runOnUiThread(() -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    if (finalList.isEmpty()) {
                        playersRecyclerView.setVisibility(View.GONE);
                        emptyView.setVisibility(View.VISIBLE);
                        emptyView.setText(isBattersTab
                                ? "No batting stats recorded yet.\nScore a match to see your top run scorers here!"
                                : "No bowling stats recorded yet.\nScore a match to see your top wicket takers here!");
                    } else {
                        playerAdapter.setPlayers(finalList);
                        playersRecyclerView.setVisibility(View.VISIBLE);
                        emptyView.setVisibility(View.GONE);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                if (getActivity() == null) return;
                requireActivity().runOnUiThread(() -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                });
            }
        }).start();
    }

    @Override
    public void onPlayerClick(Player player) {
        // Navigates to PlayerDetailActivity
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
    }

    @Override
    public void onDeleteMatch(Match match) {
        if (getContext() == null) return;
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Match?")
                .setMessage("Are you sure you want to delete \"" + match.team1Name + " vs " + match.team2Name + "\"?\n\nThis will permanently delete all balls and scorecard records.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    matchViewModel.deleteMatch(match.id);
                    Toast.makeText(getContext(), "Match deleted", Toast.LENGTH_SHORT).show();
                    loadTopPerformers();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        matchViewModel.loadLiveMatches();
        loadTopPerformers();
    }
}
