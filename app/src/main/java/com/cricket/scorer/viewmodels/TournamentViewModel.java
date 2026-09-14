package com.cricket.scorer.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.Tournament;
import com.cricket.scorer.models.TournamentTeam;
import com.cricket.scorer.repository.TournamentRepository;

import java.util.List;

public class TournamentViewModel extends AndroidViewModel {
    private final TournamentRepository repository;
    private final LiveData<List<Tournament>> tournaments;
    private final LiveData<Tournament> currentTournament;
    private final LiveData<List<TournamentTeam>> pointsTable;
    private final LiveData<Boolean> isLoading;
    private final LiveData<String> errorMessage;

    public TournamentViewModel(@NonNull Application application) {
        super(application);
        CricketScorerDatabase database = CricketScorerDatabase.getDatabase(application);
        repository = TournamentRepository.getInstance(application.getApplicationContext(), database);
        tournaments = repository.getTournaments();
        currentTournament = repository.getCurrentTournament();
        pointsTable = repository.getPointsTable();
        isLoading = repository.getIsLoading();
        errorMessage = repository.getErrorMessage();
    }

    public LiveData<List<Tournament>> getTournaments() {
        return tournaments;
    }

    public LiveData<Tournament> getCurrentTournament() {
        return currentTournament;
    }

    public LiveData<List<TournamentTeam>> getPointsTable() {
        return pointsTable;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void loadTournaments() {
        repository.loadTournaments();
    }

    public void loadTournamentById(int tournamentId) {
        repository.loadTournamentById(tournamentId);
    }

    public void loadPointsTable(int tournamentId) {
        repository.loadPointsTable(tournamentId);
    }

    public void createTournament(Tournament tournament, TournamentRepository.OnTournamentCreatedListener listener) {
        repository.createTournament(tournament, listener);
    }

    public void deleteTournament(int tournamentId) {
        repository.deleteTournament(tournamentId);
    }

    public void addTeamToTournament(TournamentTeam team, Runnable onDone) {
        repository.addTeamToTournament(team, onDone);
    }
}
