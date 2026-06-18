package com.cricket.scorer.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.Team;
import com.cricket.scorer.network.FirestoreSyncManager;

import java.util.List;

public class TeamRepository {
    private static volatile TeamRepository instance;
    private final CricketScorerDatabase database;
    private final FirestoreSyncManager firestoreSync;
    private final MutableLiveData<List<Team>> teams = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private TeamRepository(Context context, CricketScorerDatabase database) {
        this.database = database;
        this.firestoreSync = FirestoreSyncManager.getInstance();
    }

    public static TeamRepository getInstance(Context context, CricketScorerDatabase database) {
        if (instance == null) {
            synchronized (TeamRepository.class) {
                if (instance == null) {
                    instance = new TeamRepository(context, database);
                }
            }
        }
        return instance;
    }

    public LiveData<List<Team>> getTeams() {
        return teams;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void fetchTeams() {
        // Local DB first (always works)
        new Thread(() -> {
            List<Team> localTeams = database.teamDao().getAllTeams();
            teams.postValue(localTeams);
        }).start();

        // Then sync from Firestore cloud
        firestoreSync.fetchTeamsFromCloud(new FirestoreSyncManager.SyncCallback<Team>() {
            @Override
            public void onDataChanged(List<Team> items) {
                if (items != null && !items.isEmpty()) {
                    teams.postValue(items);
                    new Thread(() -> {
                        for (Team team : items) {
                            database.teamDao().insertTeam(team);
                        }
                    }).start();
                }
            }

            @Override
            public void onError(String error) {
                // Cloud sync failed — local data already loaded
            }
        });
    }

    public void createTeam(Team team) {
        // Save to local DB FIRST (offline-first)
        new Thread(() -> {
            try {
                long teamId = database.teamDao().insertTeam(team);
                team.id = (int) teamId;

                // Refresh the teams list from local DB
                List<Team> allTeams = database.teamDao().getAllTeams();
                teams.postValue(allTeams);

                // Sync to Firestore cloud in background
                firestoreSync.syncTeamToCloud(team);
            } catch (Exception e) {
                errorMessage.postValue("Failed to create team: " + e.getMessage());
            }
        }).start();
    }

    public void deleteTeam(int teamId) {
        // Delete from local DB FIRST
        new Thread(() -> {
            try {
                Team team = database.teamDao().getTeamById(teamId);
                if (team != null) {
                    database.teamDao().deleteTeam(team);
                }
                // Refresh the teams list
                List<Team> allTeams = database.teamDao().getAllTeams();
                teams.postValue(allTeams);
            } catch (Exception e) {
                errorMessage.postValue("Failed to delete team: " + e.getMessage());
            }
        }).start();

        // Delete from Firestore cloud
        firestoreSync.deleteTeamFromCloud(teamId);
    }
}
