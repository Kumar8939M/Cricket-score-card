package com.cricket.scorer.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.User;
import com.cricket.scorer.network.ApiService;
import com.cricket.scorer.network.ApiResponse;
import com.cricket.scorer.network.LoginRequest;
import com.cricket.scorer.network.LoginResponse;
import com.cricket.scorer.network.RetrofitClient;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserRepository {
    private static volatile UserRepository instance;
    private final ApiService apiService;
    private final CricketScorerDatabase database;
    private final FirebaseAuth firebaseAuth;
    private final DatabaseReference usersRef;
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    private UserRepository(Context context, CricketScorerDatabase database) {
        this.database = database;
        this.apiService = RetrofitClient.getApiService(context);
        this.firebaseAuth = FirebaseAuth.getInstance();
        this.usersRef = FirebaseDatabase.getInstance().getReference("users");
    }

    public static UserRepository getInstance(Context context, CricketScorerDatabase database) {
        if (instance == null) {
            synchronized (UserRepository.class) {
                if (instance == null) {
                    instance = new UserRepository(context, database);
                }
            }
        }
        return instance;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void registerUser(User user) {
        isLoading.setValue(true);
        // Firebase Auth Registration
        firebaseAuth.createUserWithEmailAndPassword(user.email, user.password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().getUser() != null) {
                        String firebaseId = task.getResult().getUser().getUid();
                        // Save user details to Realtime Database
                        usersRef.child(firebaseId).setValue(user)
                                .addOnSuccessListener(aVoid -> {
                                    isLoading.setValue(false);
                                    new Thread(() -> database.userDao().insertUser(user)).start();
                                })
                                .addOnFailureListener(e -> {
                                    isLoading.setValue(false);
                                    errorMessage.setValue("Database sync failed: " + e.getMessage());
                                });
                    } else {
                        isLoading.setValue(false);
                        errorMessage.setValue("Firebase Registration failed: " + (task.getException() != null ? task.getException().getMessage() : "Unknown error"));
                    }
                });
    }

    public void loginUser(String email, String password) {
        isLoading.setValue(true);
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        isLoading.setValue(false);
                        // Sync with local DB if needed
                    } else {
                        isLoading.setValue(false);
                        errorMessage.setValue("Login failed: " + (task.getException() != null ? task.getException().getMessage() : "Invalid credentials"));
                    }
                });
    }
}
