package com.cricket.scorer.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.BattingScorecard;
import com.cricket.scorer.models.BowlingScorecard;

import java.util.List;

public class StatisticsViewModel extends AndroidViewModel {
    private final CricketScorerDatabase database;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<List<BattingScorecard>> battingStats = new MutableLiveData<>();
    private final MutableLiveData<List<BowlingScorecard>> bowlingStats = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public StatisticsViewModel(@NonNull Application application) {
        super(application);
        database = CricketScorerDatabase.getDatabase(application);
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<List<BattingScorecard>> getBattingStats() {
        return battingStats;
    }

    public LiveData<List<BowlingScorecard>> getBowlingStats() {
        return bowlingStats;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public void getPlayerBattingStats(int playerId) {
        isLoading.setValue(true);
        new Thread(() -> {
            try {
                List<BattingScorecard> stats = database.battingScorecardDao().getPlayerBattingStats(playerId);
                battingStats.postValue(stats);
                isLoading.postValue(false);
            } catch (Exception e) {
                errorMessage.postValue("Failed to fetch batting stats: " + e.getMessage());
                isLoading.postValue(false);
            }
        }).start();
    }

    public void getPlayerBowlingStats(int playerId) {
        isLoading.setValue(true);
        new Thread(() -> {
            try {
                List<BowlingScorecard> stats = database.bowlingScorecardDao().getPlayerBowlingStats(playerId);
                bowlingStats.postValue(stats);
                isLoading.postValue(false);
            } catch (Exception e) {
                errorMessage.postValue("Failed to fetch bowling stats: " + e.getMessage());
                isLoading.postValue(false);
            }
        }).start();
    }

    public void getInningBattingScorecard(int inningId) {
        isLoading.setValue(true);
        new Thread(() -> {
            try {
                List<BattingScorecard> stats = database.battingScorecardDao().getBattingScorecardByInning(inningId);
                battingStats.postValue(stats);
                isLoading.postValue(false);
            } catch (Exception e) {
                errorMessage.postValue("Failed to fetch batting scorecard: " + e.getMessage());
                isLoading.postValue(false);
            }
        }).start();
    }

    public void getInningBowlingScorecard(int inningId) {
        isLoading.setValue(true);
        new Thread(() -> {
            try {
                List<BowlingScorecard> stats = database.bowlingScorecardDao().getBowlingScorecardByInning(inningId);
                bowlingStats.postValue(stats);
                isLoading.postValue(false);
            } catch (Exception e) {
                errorMessage.postValue("Failed to fetch bowling scorecard: " + e.getMessage());
                isLoading.postValue(false);
            }
        }).start();
    }
}
