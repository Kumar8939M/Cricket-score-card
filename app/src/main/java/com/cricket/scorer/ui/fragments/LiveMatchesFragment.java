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
import com.cricket.scorer.adapters.PlayerAdapter;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.models.Player;
import com.cricket.scorer.ui.activities.CreateMatchActivity;
import com.cricket.scorer.ui.activities.LiveMatchViewActivity;
import com.cricket.scorer.utils.SessionManager;
import com.cricket.scorer.viewmodels.MatchViewModel;
import com.cricket.scorer.viewmodels.PlayerViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class LiveMatchesFragment extends Fragment implements PlayerAdapter.OnPlayerClickListener, MatchAdapter.OnMatchClickListener {
    private RecyclerView playersRecyclerView;
    private RecyclerView liveMatchesListRecyclerView;
    private TextView liveMatchesTitle;
    private FloatingActionButton createMatchButton;
    private ProgressBar progressBar;
    private TextView emptyView;
    private PlayerAdapter playerAdapter;
    private MatchAdapter liveMatchAdapter;
    private PlayerViewModel playerViewModel;
    private MatchViewModel matchViewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_live_matches, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        playerViewModel = new ViewModelProvider(this).get(PlayerViewModel.class);
        matchViewModel = new ViewModelProvider(this).get(MatchViewModel.class);
        setupRecyclerView();
        setupClickListeners(view);
        setupWelcomeText(view);
        observeViewModel();

        // Load top players
        playerViewModel.loadAllPlayers();

        // Load live matches from Firestore
        matchViewModel.loadLiveMatches();

        // Load sample data if no players exist
        loadSamplePlayersIfNeeded();
    }

    private void initializeViews(View view) {
        playersRecyclerView = view.findViewById(R.id.liveMatchesRecyclerView);
        liveMatchesListRecyclerView = view.findViewById(R.id.liveMatchesListRecyclerView);
        liveMatchesTitle = view.findViewById(R.id.liveMatchesTitle);
        createMatchButton = view.findViewById(R.id.createMatchButton);
        progressBar = view.findViewById(R.id.progressBar);
        emptyView = view.findViewById(R.id.emptyView);
    }

    private void setupRecyclerView() {
        playerAdapter = new PlayerAdapter(this);
        playersRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        playersRecyclerView.setAdapter(playerAdapter);
        playersRecyclerView.setNestedScrollingEnabled(false);

        // Live matches RecyclerView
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
                welcomeTitle.setText(String.format(getString(R.string.dashboard_welcome), userName));
            } else {
                welcomeTitle.setText(getString(R.string.app_name));
            }
        }
    }

    private void setupClickListeners(View view) {
        // FAB button
        createMatchButton.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), CreateMatchActivity.class);
            startActivity(intent);
        });

        // Inline "Create Match" button in the green CTA card
        Button createMatchInline = view.findViewById(R.id.createMatchButtonInline);
        if (createMatchInline != null) {
            createMatchInline.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), CreateMatchActivity.class);
                startActivity(intent);
            });
        }
    }

    private void observeViewModel() {
        // Observe live matches
        matchViewModel.getLiveMatches().observe(getViewLifecycleOwner(), matches -> {
            if (matches != null && !matches.isEmpty()) {
                liveMatchAdapter.setMatches(matches);
                liveMatchesTitle.setVisibility(View.VISIBLE);
                liveMatchesListRecyclerView.setVisibility(View.VISIBLE);
            } else {
                liveMatchesTitle.setVisibility(View.GONE);
                liveMatchesListRecyclerView.setVisibility(View.GONE);
            }
        });

        playerViewModel.getPlayers().observe(getViewLifecycleOwner(), players -> {
            if (players != null && !players.isEmpty()) {
                // Show only top 5 players sorted by ranking points
                List<Player> topPlayers = new ArrayList<>(players);
                topPlayers.sort((a, b) -> b.rankingPoints - a.rankingPoints);
                if (topPlayers.size() > 5) {
                    topPlayers = topPlayers.subList(0, 5);
                }
                playerAdapter.setPlayers(topPlayers);
                playersRecyclerView.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);
            } else {
                // Show sample data as fallback
                playerAdapter.setPlayers(getSamplePlayers());
                playersRecyclerView.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);
            }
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
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                progressBar.setVisibility(View.GONE);
                // Show sample data on error
                playerAdapter.setPlayers(getSamplePlayers());
                playersRecyclerView.setVisibility(View.VISIBLE);
            }
        });
    }

    private void loadSamplePlayersIfNeeded() {
        // Show sample players immediately for demo
        playerAdapter.setPlayers(getSamplePlayers());
        playersRecyclerView.setVisibility(View.VISIBLE);
    }

    private List<Player> getSamplePlayers() {
        List<Player> samplePlayers = new ArrayList<>();

        Player p1 = new Player(1, "Virat Kohli", "Batsman", 18, "Right-hand bat");
        p1.country = "IND";
        p1.countryFlag = "\uD83C\uDDEE\uD83C\uDDF3";
        p1.rankingPoints = 720;
        p1.rankChange = 2;
        p1.ranking = 1;
        p1.totalMatches = 512;
        p1.totalHundreds = 44;
        p1.totalRuns = 25000;
        samplePlayers.add(p1);

        Player p2 = new Player(2, "Joe Root", "Batsman", 66, "Right-hand bat");
        p2.country = "ENG";
        p2.countryFlag = "\uD83C\uDFF4\uDB40\uDC67\uDB40\uDC62\uDB40\uDC65\uDB40\uDC6E\uDB40\uDC67\uDB40\uDC7F";
        p2.rankingPoints = 708;
        p2.rankChange = -1;
        p2.ranking = 2;
        p2.totalMatches = 480;
        p2.totalHundreds = 30;
        p2.totalRuns = 22000;
        samplePlayers.add(p2);

        Player p3 = new Player(1, "KL Rahul", "Batsman", 1, "Right-hand bat");
        p3.country = "IND";
        p3.countryFlag = "\uD83C\uDDEE\uD83C\uDDF3";
        p3.rankingPoints = 690;
        p3.rankChange = -2;
        p3.ranking = 3;
        p3.totalMatches = 350;
        p3.totalHundreds = 18;
        p3.totalRuns = 15000;
        samplePlayers.add(p3);

        Player p4 = new Player(2, "Jos Buttler", "Wicket-Keeper", 63, "Right-hand bat");
        p4.country = "ENG";
        p4.countryFlag = "\uD83C\uDFF4\uDB40\uDC67\uDB40\uDC62\uDB40\uDC65\uDB40\uDC6E\uDB40\uDC67\uDB40\uDC7F";
        p4.rankingPoints = 675;
        p4.rankChange = -1;
        p4.ranking = 4;
        p4.totalMatches = 320;
        p4.totalHundreds = 12;
        p4.totalRuns = 12000;
        samplePlayers.add(p4);

        Player p5 = new Player(3, "Steve Smith", "Batsman", 49, "Right-hand bat");
        p5.country = "AUS";
        p5.countryFlag = "\uD83C\uDDE6\uD83C\uDDFA";
        p5.rankingPoints = 660;
        p5.rankChange = 1;
        p5.ranking = 5;
        p5.totalMatches = 450;
        p5.totalHundreds = 32;
        p5.totalRuns = 20000;
        samplePlayers.add(p5);

        return samplePlayers;
    }

    @Override
    public void onPlayerClick(Player player) {
        // Handled by adapter - navigates to PlayerDetailActivity
    }

    // MatchAdapter click handlers - open LiveMatchViewActivity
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
        // Refresh live matches when returning to this fragment
        matchViewModel.loadLiveMatches();
    }
}
