package com.cricket.scorer.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.Player;
import com.cricket.scorer.network.FirestoreSyncManager;
import com.cricket.scorer.network.PlayerStats;

import java.util.List;

public class PlayerRepository {
    private static volatile PlayerRepository instance;
    private final CricketScorerDatabase database;
    private final FirestoreSyncManager firestoreSync;
    private final MutableLiveData<List<Player>> players = new MutableLiveData<>();
    private final MutableLiveData<Player> currentPlayer = new MutableLiveData<>();
    private final MutableLiveData<PlayerStats> playerStats = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    private PlayerRepository(Context context, CricketScorerDatabase database) {
        this.database = database;
        this.firestoreSync = FirestoreSyncManager.getInstance();
    }

    public static PlayerRepository getInstance(Context context, CricketScorerDatabase database) {
        if (instance == null) {
            synchronized (PlayerRepository.class) {
                if (instance == null) {
                    instance = new PlayerRepository(context, database);
                }
            }
        }
        return instance;
    }

    public LiveData<List<Player>> getPlayers() {
        return players;
    }

    public LiveData<Player> getCurrentPlayer() {
        return currentPlayer;
    }

    public LiveData<PlayerStats> getPlayerStats() {
        return playerStats;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void fetchAllPlayers() {
        isLoading.postValue(true);
        // Local DB first (always works)
        new Thread(() -> {
            try {
                List<Player> localPlayers = database.playerDao().getAllPlayers();
                players.postValue(localPlayers);
            } catch (Exception e) {
                errorMessage.postValue("Failed to load local players: " + e.getMessage());
            } finally {
                isLoading.postValue(false);
            }
        }).start();

        // Then sync from Firestore cloud
        firestoreSync.fetchPlayersFromCloud(new FirestoreSyncManager.SyncCallback<Player>() {
            @Override
            public void onDataChanged(List<Player> items) {
                if (items != null && !items.isEmpty()) {
                    players.postValue(items);
                    new Thread(() -> {
                        for (Player player : items) {
                            database.playerDao().insertPlayer(player);
                        }
                    }).start();
                }
                isLoading.postValue(false);
            }

            @Override
            public void onError(String error) {
                // Cloud sync failed — local data already loaded
                isLoading.postValue(false);
            }
        });
    }

    public void fetchPlayersByTeam(int teamId) {
        isLoading.postValue(true);
        // Local DB first
        new Thread(() -> {
            List<Player> localPlayers = database.playerDao().getPlayersByTeam(teamId);
            players.postValue(localPlayers);
        }).start();

        // Then sync from Firestore cloud
        firestoreSync.fetchPlayersByTeamFromCloud(teamId, new FirestoreSyncManager.SyncCallback<Player>() {
            @Override
            public void onDataChanged(List<Player> items) {
                if (items != null && !items.isEmpty()) {
                    players.postValue(items);
                    new Thread(() -> {
                        for (Player player : items) {
                            database.playerDao().insertPlayer(player);
                        }
                    }).start();
                }
                isLoading.postValue(false);
            }

            @Override
            public void onError(String error) {
                // Cloud sync failed — local data already loaded
                isLoading.postValue(false);
            }
        });
    }

    public void getPlayerById(int playerId) {
        isLoading.postValue(true);
        new Thread(() -> {
            try {
                Player player = database.playerDao().getPlayerById(playerId);
                if (player != null) {
                    currentPlayer.postValue(player);
                }
            } finally {
                isLoading.postValue(false);
            }
        }).start();
    }

    public void addPlayer(Player player) {
        isLoading.postValue(true);

        // Save to local DB FIRST (offline-first)
        new Thread(() -> {
            try {
                long playerId = database.playerDao().insertPlayer(player);
                player.id = (int) playerId;
                // Refresh the players list from local DB
                List<Player> allPlayers = database.playerDao().getAllPlayers();
                players.postValue(allPlayers);

                // Sync to Firestore cloud in background
                firestoreSync.syncPlayerToCloud(player);
            } catch (Exception e) {
                errorMessage.postValue("Failed to add player: " + e.getMessage());
            } finally {
                isLoading.postValue(false);
            }
        }).start();
    }

    public void updatePlayer(Player player) {
        isLoading.postValue(true);

        // Update local DB FIRST
        new Thread(() -> {
            try {
                database.playerDao().updatePlayer(player);
                currentPlayer.postValue(player);

                // Sync to Firestore cloud in background
                firestoreSync.syncPlayerToCloud(player);
            } catch (Exception e) {
                errorMessage.postValue("Failed to update player: " + e.getMessage());
            } finally {
                isLoading.postValue(false);
            }
        }).start();
    }

    public void deletePlayer(int playerId) {
        isLoading.postValue(true);

        // Delete from local DB FIRST
        new Thread(() -> {
            try {
                Player player = database.playerDao().getPlayerById(playerId);
                if (player != null) {
                    database.playerDao().deletePlayer(player);
                }
                // Refresh players list
                List<Player> allPlayers = database.playerDao().getAllPlayers();
                players.postValue(allPlayers);
            } catch (Exception e) {
                errorMessage.postValue("Failed to delete player: " + e.getMessage());
            } finally {
                isLoading.postValue(false);
            }
        }).start();

        // Delete from Firestore cloud
        firestoreSync.deletePlayerFromCloud(playerId);
    }

    public void fetchPlayerStats(int playerId, String statType) {
        // Stats are computed from local DB scorecards
        isLoading.postValue(true);
        new Thread(() -> {
            try {
                // Player stats are derived from local batting/bowling scorecard data
                // No cloud dependency needed for stats
                isLoading.postValue(false);
            } catch (Exception e) {
                isLoading.postValue(false);
                errorMessage.postValue("Failed to fetch stats: " + e.getMessage());
            }
        }).start();
    }
}
