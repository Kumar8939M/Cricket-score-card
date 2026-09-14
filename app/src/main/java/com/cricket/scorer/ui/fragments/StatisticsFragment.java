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
import com.cricket.scorer.adapters.PlayerAdapter;
import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.Inning;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.models.Player;
import com.cricket.scorer.models.Team;
import com.cricket.scorer.viewmodels.PlayerViewModel;

import java.util.ArrayList;
import java.util.List;

public class StatisticsFragment extends Fragment implements PlayerAdapter.OnPlayerClickListener {
    private RecyclerView playersRecyclerView;
    private ProgressBar progressBar;
    private TextView emptyView;

    private TextView statTotalMatches;
    private TextView statTotalRuns;
    private TextView statTotalWickets;
    private TextView statTotalTeams;

    private PlayerAdapter playerAdapter;
    private PlayerViewModel playerViewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_statistics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        playerViewModel = new ViewModelProvider(this).get(PlayerViewModel.class);
        setupRecyclerView();
        observeViewModel();

        loadAggregateStats();
        playerViewModel.loadAllPlayers();
    }

    private void initializeViews(View view) {
        playersRecyclerView = view.findViewById(R.id.playersRecyclerView);
        progressBar = view.findViewById(R.id.progressBar);
        emptyView = view.findViewById(R.id.emptyView);

        statTotalMatches = view.findViewById(R.id.statTotalMatches);
        statTotalRuns = view.findViewById(R.id.statTotalRuns);
        statTotalWickets = view.findViewById(R.id.statTotalWickets);
        statTotalTeams = view.findViewById(R.id.statTotalTeams);
    }

    private void setupRecyclerView() {
        playerAdapter = new PlayerAdapter(this);
        playersRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        playersRecyclerView.setAdapter(playerAdapter);
    }

    private void loadAggregateStats() {
        new Thread(() -> {
            try {
                CricketScorerDatabase db = CricketScorerDatabase.getDatabase(requireContext());
                List<Match> matches = db.matchDao().getAllMatches();
                List<Team> teams = db.teamDao().getAllTeams();

                int totalMatches = matches != null ? matches.size() : 0;
                int totalTeams = teams != null ? teams.size() : 0;
                int totalRuns = 0;
                int totalWickets = 0;

                if (matches != null) {
                    for (Match m : matches) {
                        List<Inning> innings = db.inningDao().getInningsByMatch(m.id);
                        if (innings != null) {
                            for (Inning inn : innings) {
                                totalRuns += inn.totalRuns;
                                totalWickets += inn.totalWickets;
                            }
                        }
                    }
                }

                final int finalMatches = totalMatches;
                final int finalTeams = totalTeams;
                final int finalRuns = totalRuns;
                final int finalWickets = totalWickets;

                if (getActivity() == null) return;
                requireActivity().runOnUiThread(() -> {
                    if (statTotalMatches != null) statTotalMatches.setText(String.valueOf(finalMatches));
                    if (statTotalTeams != null) statTotalTeams.setText(String.valueOf(finalTeams));
                    if (statTotalRuns != null) statTotalRuns.setText(String.valueOf(finalRuns));
                    if (statTotalWickets != null) statTotalWickets.setText(String.valueOf(finalWickets));
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void observeViewModel() {
        // Observe players
        playerViewModel.getPlayers().observe(getViewLifecycleOwner(), players -> {
            loadPlayerStatsFromDatabase();
        });

        playerViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading) {
                progressBar.setVisibility(View.VISIBLE);
                playersRecyclerView.setVisibility(View.GONE);
                emptyView.setVisibility(View.GONE);
            }
        });

        playerViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                progressBar.setVisibility(View.GONE);
                loadPlayerStatsFromDatabase();
            }
        });
    }

    private void loadPlayerStatsFromDatabase() {
        new Thread(() -> {
            try {
                CricketScorerDatabase db = CricketScorerDatabase.getDatabase(requireContext());
                List<com.cricket.scorer.models.BattingScorecard> cards = db.battingScorecardDao().getAllBattingScorecards();
                java.util.Map<String, int[]> statsMap = new java.util.HashMap<>();
                java.util.Map<String, java.util.Set<Integer>> matchSet = new java.util.HashMap<>();

                if (cards != null) {
                    for (com.cricket.scorer.models.BattingScorecard c : cards) {
                        String name = c.playerName != null ? c.playerName.trim() : "Player";
                        int[] stat = statsMap.computeIfAbsent(name, k -> new int[3]);
                        stat[0] += c.runs;
                        stat[1] += c.ballsFaced;
                        if (c.runs >= 100) stat[2]++;
                        matchSet.computeIfAbsent(name, k -> new java.util.HashSet<>()).add(c.matchId);
                    }
                }

                List<Player> topList = new ArrayList<>();
                int rank = 1;
                for (java.util.Map.Entry<String, int[]> entry : statsMap.entrySet()) {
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

                if (topList.isEmpty()) {
                    List<Player> allP = db.playerDao().getAllPlayers();
                    if (allP != null) {
                        topList.addAll(allP);
                    }
                }

                if (topList.size() > 5) {
                    topList = topList.subList(0, 5);
                }

                final List<Player> result = topList;
                if (getActivity() == null) return;
                requireActivity().runOnUiThread(() -> {
                    if (progressBar != null) progressBar.setVisibility(View.GONE);
                    if (result.isEmpty()) {
                        playersRecyclerView.setVisibility(View.GONE);
                        emptyView.setVisibility(View.VISIBLE);
                        emptyView.setText("No player stats recorded yet.\nComplete a match to see player rankings!");
                    } else {
                        playerAdapter.setPlayers(result);
                        playersRecyclerView.setVisibility(View.VISIBLE);
                        emptyView.setVisibility(View.GONE);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @Override
    public void onPlayerClick(Player player) {
        // Handled by adapter
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAggregateStats();
    }
}
