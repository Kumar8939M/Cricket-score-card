package com.cricket.scorer.repository;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.network.FirestoreSyncManager;

import java.util.List;

public class MatchRepository {
    private static volatile MatchRepository instance;
    private final CricketScorerDatabase database;
    private final FirestoreSyncManager firestoreSync;
    private final MutableLiveData<List<Match>> liveMatches = new MutableLiveData<>();
    private final MutableLiveData<List<Match>> completedMatches = new MutableLiveData<>();
    private final MutableLiveData<List<Match>> userMatches = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private MatchRepository(Context context, CricketScorerDatabase database) {
        this.database = database;
        this.firestoreSync = FirestoreSyncManager.getInstance();

        // Listen to live matches from Firestore (real-time)
        listenToCloudLiveMatches();
    }

    public static MatchRepository getInstance(Context context, CricketScorerDatabase database) {
        if (instance == null) {
            synchronized (MatchRepository.class) {
                if (instance == null) {
                    instance = new MatchRepository(context, database);
                }
            }
        }
        return instance;
    }

    private void listenToCloudLiveMatches() {
        firestoreSync.listenToLiveMatches(new FirestoreSyncManager.SyncCallback<Match>() {
            @Override
            public void onDataChanged(List<Match> items) {
                if (items != null && !items.isEmpty()) {
                    liveMatches.postValue(items);
                    // Also save cloud matches to local DB
                    new Thread(() -> {
                        for (Match match : items) {
                            database.matchDao().insertMatch(match);
                        }
                    }).start();
                }
            }

            @Override
            public void onError(String error) {
                // Firestore not available — local DB is still primary
            }
        });
    }

    public LiveData<List<Match>> getLiveMatches() {
        return liveMatches;
    }

    public LiveData<List<Match>> getCompletedMatches() {
        return completedMatches;
    }

    public LiveData<List<Match>> getUserMatches() {
        return userMatches;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void fetchLiveMatches() {
        // Local DB first (always available)
        new Thread(() -> {
            try {
                List<Match> local = database.matchDao().getLiveMatches();
                Log.d("MatchRepository", "Fetched " + (local != null ? local.size() : 0) + " live matches from local DB");
                // Always post, even if empty - this ensures loading observer fires
                liveMatches.postValue(local);
            } catch (Exception e) {
                Log.e("MatchRepository", "Error fetching live matches", e);
                errorMessage.postValue("Failed to load live matches: " + e.getMessage());
            }
        }).start();
        // Firestore real-time listener already handles cloud updates
    }

    public void fetchCompletedMatches() {
        // Local DB first
        new Thread(() -> {
            List<Match> local = database.matchDao().getCompletedMatches();
            completedMatches.postValue(local);
        }).start();

        // Then sync from Firestore cloud
        firestoreSync.fetchCompletedMatchesFromCloud(new FirestoreSyncManager.SyncCallback<Match>() {
            @Override
            public void onDataChanged(List<Match> items) {
                if (items != null && !items.isEmpty()) {
                    completedMatches.postValue(items);
                    new Thread(() -> {
                        for (Match match : items) {
                            database.matchDao().insertMatch(match);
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

    public void fetchUserMatches(String userId) {
        // Fetch user-created matches from local DB
        new Thread(() -> {
            List<Match> local = database.matchDao().getUserMatches(userId);
            userMatches.postValue(local);
        }).start();
    }

    public void createMatch(Match match) {
        // Sync to Firestore cloud in background
        firestoreSync.syncMatchToCloud(match);
    }

    public void updateMatch(Match match) {
        // Update local DB
        new Thread(() -> database.matchDao().updateMatch(match)).start();
        // Sync to Firestore cloud
        firestoreSync.syncMatchToCloud(match);
    }

    public void deleteMatch(int matchId) {
        // Cascade delete from local DB
        new Thread(() -> {
            try {
                database.ballDao().deleteBallsByMatch(matchId);
                database.battingScorecardDao().deleteScorecardsByMatch(matchId);
                database.bowlingScorecardDao().deleteScorecardsByMatch(matchId);
                database.inningDao().deleteInningsByMatch(matchId);
                database.matchDao().deleteMatchById(matchId);

                // Instantly refresh local live and completed matches
                fetchLiveMatches();
                fetchCompletedMatches();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        // Delete from Firestore cloud
        firestoreSync.deleteMatchFromCloud(matchId);
    }

    public void endMatch(int matchId) {
        new Thread(() -> {
            try {
                database.matchDao().endMatch(matchId);
                fetchLiveMatches();
                fetchCompletedMatches();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
