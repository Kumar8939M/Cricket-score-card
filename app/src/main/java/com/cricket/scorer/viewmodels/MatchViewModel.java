package com.cricket.scorer.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.Match;
import com.cricket.scorer.repository.MatchRepository;

import java.util.List;

public class MatchViewModel extends AndroidViewModel {
    private final MatchRepository repository;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    private final LiveData<List<Match>> liveMatches;
    private final LiveData<List<Match>> completedMatches;
    private final LiveData<List<Match>> userMatches;
    private final LiveData<String> errorMessage;

    // Store observer references for cleanup
    private final Observer<List<Match>> liveMatchesObserver = matches -> isLoading.postValue(false);
    private final Observer<List<Match>> completedMatchesObserver = matches -> isLoading.postValue(false);
    private final Observer<List<Match>> userMatchesObserver = matches -> isLoading.postValue(false);

    public MatchViewModel(@NonNull Application application) {
        super(application);
        CricketScorerDatabase database = CricketScorerDatabase.getDatabase(application);
        repository = MatchRepository.getInstance(application.getApplicationContext(), database);

        this.liveMatches = repository.getLiveMatches();
        this.completedMatches = repository.getCompletedMatches();
        this.userMatches = repository.getUserMatches();
        this.errorMessage = repository.getErrorMessage();

        // Reset loading when data arrives
        liveMatches.observeForever(liveMatchesObserver);
        completedMatches.observeForever(completedMatchesObserver);
        userMatches.observeForever(userMatchesObserver);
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

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void loadLiveMatches() {
        isLoading.postValue(true);
        repository.fetchLiveMatches();
    }

    public void loadCompletedMatches() {
        isLoading.postValue(true);
        repository.fetchCompletedMatches();
    }

    public void loadUserMatches(String userId) {
        isLoading.postValue(true);
        repository.fetchUserMatches(userId);
    }

    public void createMatch(Match match) {
        isLoading.postValue(true);
        repository.createMatch(match);
    }

    public void updateMatch(Match match) {
        repository.updateMatch(match);
    }

    public void deleteMatch(int matchId) {
        repository.deleteMatch(matchId);
    }

    public void endMatch(int matchId) {
        repository.endMatch(matchId);
    }

    public LiveData<Match> getMatchById(int matchId) {
        final MutableLiveData<Match> matchData = new MutableLiveData<>();
        new Thread(() -> {
            CricketScorerDatabase db = CricketScorerDatabase.getDatabase(getApplication());
            Match match = db.matchDao().getMatchById(matchId);
            matchData.postValue(match);
        }).start();
        return matchData;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        liveMatches.removeObserver(liveMatchesObserver);
        completedMatches.removeObserver(completedMatchesObserver);
        userMatches.removeObserver(userMatchesObserver);
    }
}
