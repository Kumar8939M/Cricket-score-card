package com.cricket.scorer;

import android.app.Application;

import com.cricket.scorer.network.FirestoreSyncManager;

public class CricketScorerApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize Firestore with app context for Toast messages
        FirestoreSyncManager.init(this);
    }
}

