package com.cricket.scorer.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.Player;
import com.cricket.scorer.repository.PlayerRepository;
import com.cricket.scorer.network.PlayerStats;

import java.util.List;

public class PlayerViewModel extends AndroidViewModel {
    private final PlayerRepository repository;
    private final LiveData<List<Player>> players;
    private final LiveData<Player> currentPlayer;
    private final LiveData<PlayerStats> playerStats;
    private final LiveData<Boolean> isLoading;
    private final LiveData<String> errorMessage;

    public PlayerViewModel(@NonNull Application application) {
        super(application);
        CricketScorerDatabase database = CricketScorerDatabase.getDatabase(application);
        repository = PlayerRepository.getInstance(application.getApplicationContext(), database);
        players = repository.getPlayers();
        currentPlayer = repository.getCurrentPlayer();
        playerStats = repository.getPlayerStats();
        isLoading = repository.getIsLoading();
        errorMessage = repository.getErrorMessage();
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

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void loadAllPlayers() {
        repository.fetchAllPlayers();
    }

    public void addPlayer(Player player) {
        repository.addPlayer(player);
    }

    public void getPlayersByTeam(int teamId) {
        repository.fetchPlayersByTeam(teamId);
    }

    public void getPlayerById(int playerId) {
        repository.getPlayerById(playerId);
    }

    public void updatePlayer(Player player) {
        repository.updatePlayer(player);
    }

    public void deletePlayer(int playerId) {
        repository.deletePlayer(playerId);
    }

    public void fetchPlayerStats(int playerId, String type) {
        repository.fetchPlayerStats(playerId, type);
    }
}
