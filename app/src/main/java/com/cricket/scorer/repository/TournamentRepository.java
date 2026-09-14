package com.cricket.scorer.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.database.TournamentDao;
import com.cricket.scorer.database.TournamentTeamDao;
import com.cricket.scorer.models.Tournament;
import com.cricket.scorer.models.TournamentTeam;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TournamentRepository {
    private static TournamentRepository instance;
    private final TournamentDao tournamentDao;
    private final TournamentTeamDao tournamentTeamDao;
    private final ExecutorService executor = Executors.newFixedThreadPool(3);

    private final MutableLiveData<List<Tournament>> tournaments = new MutableLiveData<>();
    private final MutableLiveData<Tournament> currentTournament = new MutableLiveData<>();
    private final MutableLiveData<List<TournamentTeam>> pointsTable = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private TournamentRepository(Context context, CricketScorerDatabase database) {
        this.tournamentDao = database.tournamentDao();
        this.tournamentTeamDao = database.tournamentTeamDao();
    }

    public static synchronized TournamentRepository getInstance(Context context, CricketScorerDatabase database) {
        if (instance == null) {
            instance = new TournamentRepository(context, database);
        }
        return instance;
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
        isLoading.postValue(true);
        executor.execute(() -> {
            try {
                List<Tournament> list = tournamentDao.getAllTournaments();
                tournaments.postValue(list);
                isLoading.postValue(false);
            } catch (Exception e) {
                errorMessage.postValue("Failed to load tournaments: " + e.getMessage());
                isLoading.postValue(false);
            }
        });
    }

    public void loadTournamentById(int tournamentId) {
        isLoading.postValue(true);
        executor.execute(() -> {
            try {
                Tournament tournament = tournamentDao.getTournamentById(tournamentId);
                currentTournament.postValue(tournament);
                isLoading.postValue(false);
            } catch (Exception e) {
                errorMessage.postValue("Failed to load tournament: " + e.getMessage());
                isLoading.postValue(false);
            }
        });
    }

    public void loadPointsTable(int tournamentId) {
        executor.execute(() -> {
            try {
                List<TournamentTeam> table = tournamentTeamDao.getTournamentPointsTable(tournamentId);
                pointsTable.postValue(table);
            } catch (Exception e) {
                errorMessage.postValue("Failed to load points table: " + e.getMessage());
            }
        });
    }

    public void createTournament(Tournament tournament, OnTournamentCreatedListener listener) {
        isLoading.postValue(true);
        executor.execute(() -> {
            try {
                long id = tournamentDao.insertTournament(tournament);
                tournament.id = (int) id;
                loadTournaments();
                if (listener != null) listener.onSuccess((int) id);
            } catch (Exception e) {
                errorMessage.postValue("Failed to create tournament: " + e.getMessage());
                isLoading.postValue(false);
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public void deleteTournament(int tournamentId) {
        executor.execute(() -> {
            try {
                Tournament t = tournamentDao.getTournamentById(tournamentId);
                if (t != null) {
                    tournamentDao.deleteTournament(t);
                    loadTournaments();
                }
            } catch (Exception e) {
                errorMessage.postValue("Failed to delete tournament: " + e.getMessage());
            }
        });
    }

    public void addTeamToTournament(TournamentTeam team, Runnable onDone) {
        executor.execute(() -> {
            try {
                tournamentTeamDao.insertTournamentTeam(team);
                loadPointsTable(team.tournamentId);
                if (onDone != null) onDone.run();
            } catch (Exception e) {
                errorMessage.postValue("Failed to add team to tournament: " + e.getMessage());
            }
        });
    }

    public interface OnTournamentCreatedListener {
        void onSuccess(int tournamentId);
        void onError(String error);
    }
}
