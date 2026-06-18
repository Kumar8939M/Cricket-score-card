package com.cricket.scorer.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.Team;
import com.cricket.scorer.repository.TeamRepository;

import java.util.List;

public class TeamViewModel extends AndroidViewModel {
    private final TeamRepository repository;
    private final CricketScorerDatabase database;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Team> currentTeam = new MutableLiveData<>();
    private final MutableLiveData<List<Team>> teams = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public TeamViewModel(@NonNull Application application) {
        super(application);
        database = CricketScorerDatabase.getDatabase(application);
        repository = TeamRepository.getInstance(application.getApplicationContext(), database);

        // Observe repository LiveData and forward to local MutableLiveData
        repository.getTeams().observeForever(teamList -> {
            teams.postValue(teamList);
            isLoading.postValue(false);
        });
        repository.getErrorMessage().observeForever(error -> {
            if (error != null) {
                errorMessage.postValue(error);
                isLoading.postValue(false);
            }
        });
    }

    public LiveData<List<Team>> getTeams() {
        return teams;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Team> getCurrentTeam() {
        return currentTeam;
    }

    public void loadTeams() {
        isLoading.setValue(true);
        repository.fetchTeams();
    }

    public void createTeam(Team team) {
        isLoading.setValue(true);
        repository.createTeam(team);
    }

    public void deleteTeam(int teamId) {
        isLoading.setValue(true);
        repository.deleteTeam(teamId);
    }

    public void getTeamById(int teamId) {
        new Thread(() -> {
            try {
                Team team = database.teamDao().getTeamById(teamId);
                currentTeam.postValue(team);
            } catch (Exception e) {
                errorMessage.postValue("Failed to fetch team: " + e.getMessage());
            }
        }).start();
    }

    public void updateTeam(Team team) {
        new Thread(() -> {
            try {
                database.teamDao().updateTeam(team);
                currentTeam.postValue(team);
            } catch (Exception e) {
                errorMessage.postValue("Failed to update team: " + e.getMessage());
            }
        }).start();
    }

    public void searchTeams(String query) {
        new Thread(() -> {
            try {
                List<Team> searchResults = database.teamDao().searchTeams("%" + query + "%");
                teams.postValue(searchResults);
            } catch (Exception e) {
                errorMessage.postValue("Search failed: " + e.getMessage());
            }
        }).start();
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        // Note: In production, store observer references and remove them here
    }
}
