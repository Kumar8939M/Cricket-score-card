package com.cricket.scorer.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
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
import com.cricket.scorer.adapters.TournamentAdapter;
import com.cricket.scorer.models.Tournament;
import com.cricket.scorer.repository.TournamentRepository;
import com.cricket.scorer.ui.activities.MainActivity;
import com.cricket.scorer.viewmodels.TournamentViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class TournamentsFragment extends Fragment implements TournamentAdapter.OnTournamentClickListener {
    private RecyclerView tournamentsRecyclerView;
    private FloatingActionButton createTournamentButton;
    private ProgressBar progressBar;
    private TextView emptyStateTextView;
    private TournamentViewModel tournamentViewModel;
    private TournamentAdapter tournamentAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tournaments, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);
        tournamentViewModel = new ViewModelProvider(this).get(TournamentViewModel.class);
        setupRecyclerView();
        setupClickListeners();
        observeViewModel();

        tournamentViewModel.loadTournaments();
    }

    private void initializeViews(View view) {
        tournamentsRecyclerView = view.findViewById(R.id.tournamentsRecyclerView);
        createTournamentButton = view.findViewById(R.id.createTournamentButton);
        progressBar = view.findViewById(R.id.progressBar);
        emptyStateTextView = view.findViewById(R.id.emptyView);
    }

    private void setupRecyclerView() {
        tournamentAdapter = new TournamentAdapter(this);
        tournamentsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        tournamentsRecyclerView.setAdapter(tournamentAdapter);
    }

    private void setupClickListeners() {
        createTournamentButton.setOnClickListener(v -> showCreateTournamentDialog());
    }

    private void observeViewModel() {
        tournamentViewModel.getTournaments().observe(getViewLifecycleOwner(), tournaments -> {
            if (tournaments != null && !tournaments.isEmpty()) {
                tournamentAdapter.setTournaments(tournaments);
                tournamentsRecyclerView.setVisibility(View.VISIBLE);
                emptyStateTextView.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);
            } else {
                emptyStateTextView.setVisibility(View.VISIBLE);
                tournamentsRecyclerView.setVisibility(View.GONE);
                progressBar.setVisibility(View.GONE);
            }
        });

        tournamentViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading) {
                progressBar.setVisibility(View.VISIBLE);
                tournamentsRecyclerView.setVisibility(View.GONE);
                emptyStateTextView.setVisibility(View.GONE);
            }
        });

        tournamentViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void showCreateTournamentDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 16);

        EditText nameInput = new EditText(requireContext());
        nameInput.setHint("Tournament Name (e.g. Premier League)");
        layout.addView(nameInput);

        RadioGroup formatGroup = new RadioGroup(requireContext());
        formatGroup.setOrientation(RadioGroup.HORIZONTAL);
        RadioButton radioLeague = new RadioButton(requireContext());
        radioLeague.setText("League");
        radioLeague.setChecked(true);
        RadioButton radioKnockout = new RadioButton(requireContext());
        radioKnockout.setText("Knockout");
        formatGroup.addView(radioLeague);
        formatGroup.addView(radioKnockout);
        layout.addView(formatGroup);

        EditText teamsInput = new EditText(requireContext());
        teamsInput.setHint("Number of Teams (e.g. 8)");
        teamsInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(teamsInput);

        EditText descInput = new EditText(requireContext());
        descInput.setHint("Description (optional)");
        layout.addView(descInput);

        new AlertDialog.Builder(requireContext())
                .setTitle("Create Tournament")
                .setView(layout)
                .setPositiveButton("Create", (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(getContext(), "Tournament name is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String format = radioLeague.isChecked() ? "League" : "Knockout";
                    int numTeams = 8;
                    try {
                        String tStr = teamsInput.getText().toString().trim();
                        if (!tStr.isEmpty()) numTeams = Integer.parseInt(tStr);
                    } catch (NumberFormatException ignored) {}
                    String desc = descInput.getText().toString().trim();

                    Tournament tournament = new Tournament(name, desc);
                    tournament.format = format;
                    tournament.totalTeams = numTeams;
                    tournament.status = "Upcoming";

                    tournamentViewModel.createTournament(tournament, new TournamentRepository.OnTournamentCreatedListener() {
                        @Override
                        public void onSuccess(int tournamentId) {
                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() ->
                                        Toast.makeText(getContext(), "Tournament created!", Toast.LENGTH_SHORT).show());
                            }
                        }

                        @Override
                        public void onError(String error) {
                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() ->
                                        Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_SHORT).show());
                            }
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onTournamentClick(Tournament tournament) {
        if (getActivity() instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) getActivity();
            mainActivity.navigateToFragment(PlanTournamentsFragment.newInstance(tournament.id), true);
        }
    }

    @Override
    public void onDeleteTournament(Tournament tournament) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Tournament")
                .setMessage("Are you sure you want to delete '" + tournament.name + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    tournamentViewModel.deleteTournament(tournament.id);
                    Toast.makeText(getContext(), "Tournament deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
