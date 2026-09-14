package com.cricket.scorer.ui.fragments;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cricket.scorer.R;
import com.cricket.scorer.adapters.TournamentTeamAdapter;
import com.cricket.scorer.models.Tournament;
import com.cricket.scorer.models.TournamentTeam;
import com.cricket.scorer.viewmodels.TournamentViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PlanTournamentsFragment extends Fragment {
    private int tournamentId = -1;
    private TournamentViewModel tournamentViewModel;
    private Tournament currentTournament;

    private TextView tournamentTitle, tournamentStatusBadge;
    private TextView tournamentFormatText, tournamentTeamsCountText;
    private TextView tournamentDescriptionText, tournamentCreatedDateText;
    private TextView emptyStandingsText;
    private Button btnAddTeamToTournament, deleteButton;
    private RecyclerView standingsRecyclerView;
    private TournamentTeamAdapter teamAdapter;

    public static PlanTournamentsFragment newInstance(int tournamentId) {
        PlanTournamentsFragment fragment = new PlanTournamentsFragment();
        Bundle args = new Bundle();
        args.putInt("tournament_id", tournamentId);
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

        tournamentViewModel = new ViewModelProvider(this).get(TournamentViewModel.class);
        initializeViews(view);
        setupRecyclerView();
        setupClickListeners();
        observeViewModel();

        if (tournamentId > 0) {
            tournamentViewModel.loadTournamentById(tournamentId);
            tournamentViewModel.loadPointsTable(tournamentId);
        }
    }

    private void initializeViews(View view) {
        tournamentTitle = view.findViewById(R.id.tournamentTitle);
        tournamentStatusBadge = view.findViewById(R.id.tournamentStatusBadge);
        tournamentFormatText = view.findViewById(R.id.tournamentFormatText);
        tournamentTeamsCountText = view.findViewById(R.id.tournamentTeamsCountText);
        tournamentDescriptionText = view.findViewById(R.id.tournamentDescriptionText);
        tournamentCreatedDateText = view.findViewById(R.id.tournamentCreatedDateText);
        emptyStandingsText = view.findViewById(R.id.emptyStandingsText);
        btnAddTeamToTournament = view.findViewById(R.id.btnAddTeamToTournament);
        deleteButton = view.findViewById(R.id.deleteButton);
        standingsRecyclerView = view.findViewById(R.id.standingsRecyclerView);
    }

    private void setupRecyclerView() {
        teamAdapter = new TournamentTeamAdapter();
        standingsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        standingsRecyclerView.setAdapter(teamAdapter);
    }

    private void setupClickListeners() {
        btnAddTeamToTournament.setOnClickListener(v -> showAddTeamDialog());
        deleteButton.setOnClickListener(v -> confirmDelete());
    }

    private void observeViewModel() {
        tournamentViewModel.getCurrentTournament().observe(getViewLifecycleOwner(), tournament -> {
            if (tournament != null) {
                currentTournament = tournament;
                populateTournamentDetails(tournament);
            }
        });

        tournamentViewModel.getPointsTable().observe(getViewLifecycleOwner(), teams -> {
            if (teams != null && !teams.isEmpty()) {
                teamAdapter.setTeams(teams);
                standingsRecyclerView.setVisibility(View.VISIBLE);
                emptyStandingsText.setVisibility(View.GONE);
            } else {
                teamAdapter.setTeams(null);
                standingsRecyclerView.setVisibility(View.GONE);
                emptyStandingsText.setVisibility(View.VISIBLE);
            }
        });
    }

    private void populateTournamentDetails(Tournament t) {
        tournamentTitle.setText(t.name != null ? t.name : "Tournament");

        String status = t.status != null ? t.status : "Upcoming";
        tournamentStatusBadge.setText(status);
        if ("Ongoing".equalsIgnoreCase(status)) {
            tournamentStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.green_50)));
            tournamentStatusBadge.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.success_green));
        } else {
            tournamentStatusBadge.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.indigo_50)));
            tournamentStatusBadge.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.indigo_600));
        }

        tournamentFormatText.setText("Format: " + (t.format != null ? t.format : "League"));
        tournamentTeamsCountText.setText("Total Teams Target: " + (t.totalTeams > 0 ? t.totalTeams : "Open"));
        tournamentDescriptionText.setText("Description: " + (t.description != null && !t.description.isEmpty() ? t.description : "None"));

        if (t.createdAt > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
            tournamentCreatedDateText.setText("Created: " + sdf.format(new Date(t.createdAt)));
        } else {
            tournamentCreatedDateText.setText("Created: -");
        }
    }

    private void showAddTeamDialog() {
        EditText input = new EditText(requireContext());
        input.setHint("Enter team name");

        new AlertDialog.Builder(requireContext())
                .setTitle("Add Team to Tournament")
                .setMessage("Enter the name of the team to register in this tournament:")
                .setView(input)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty() && tournamentId > 0) {
                        TournamentTeam team = new TournamentTeam(tournamentId, 0, name);
                        tournamentViewModel.addTeamToTournament(team, () ->
                                requireActivity().runOnUiThread(() ->
                                        Toast.makeText(getContext(), name + " added to tournament", Toast.LENGTH_SHORT).show()));
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Tournament")
                .setMessage("Are you sure you want to delete this tournament? All standings data will be lost.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (tournamentId > 0) {
                        tournamentViewModel.deleteTournament(tournamentId);
                        Toast.makeText(getContext(), "Tournament deleted", Toast.LENGTH_SHORT).show();
                        if (getActivity() != null) {
                            getActivity().getSupportFragmentManager().popBackStack();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
