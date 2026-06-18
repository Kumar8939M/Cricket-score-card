package com.cricket.scorer.viewmodels;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.User;
import com.cricket.scorer.utils.PasswordUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * AuthViewModel — Firebase Auth as primary authentication.
 * Flow: Firebase Auth (cloud) → Room DB (local cache).
 * This ensures Firestore security rules (request.auth != null) work.
 */
public class AuthViewModel extends AndroidViewModel {
    private static final String TAG = "AuthViewModel";

    private final CricketScorerDatabase database;
    private final FirebaseAuth firebaseAuth;
    private final MutableLiveData<User> currentUser = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        database = CricketScorerDatabase.getDatabase(application);
        firebaseAuth = FirebaseAuth.getInstance();
    }

    public LiveData<User> getCurrentUser() { return currentUser; }
    public LiveData<String> getErrorMessage() { return errorMessage; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    /**
     * Register: Firebase Auth first → then save to local Room DB.
     * Firebase Auth handles email uniqueness, password strength, etc.
     */
    public void registerUser(String email, String phoneNumber, String name, String password, String loginMethod) {
        isLoading.setValue(true);
        errorMessage.setValue(null);

        // Step 1: Create user in Firebase Auth (cloud)
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().getUser() != null) {
                        FirebaseUser firebaseUser = task.getResult().getUser();
                        String firebaseUid = firebaseUser.getUid();
                        Log.d(TAG, "Firebase registration success: " + firebaseUid);

                        // Step 2: Cache user in local Room DB
                        new Thread(() -> {
                            try {
                                User user = new User(email, phoneNumber, name);
                                // Store hashed password locally as backup
                                String salt = PasswordUtils.generateSalt();
                                user.passwordSalt = salt;
                                user.password = PasswordUtils.hashPassword(password, salt);
                                user.loginMethod = loginMethod;
                                user.isAdmin = false;
                                user.token = firebaseUid; // Store Firebase UID as token

                                long userId = database.userDao().insertUser(user);
                                user.id = (int) userId;

                                currentUser.postValue(user);
                                isLoading.postValue(false);
                            } catch (Exception e) {
                                Log.e(TAG, "Local DB save failed", e);
                                // Firebase user created but local save failed — still success
                                User user = new User(email, phoneNumber, name);
                                user.token = firebaseUid;
                                currentUser.postValue(user);
                                isLoading.postValue(false);
                            }
                        }).start();
                    } else {
                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Registration failed";
                        Log.w(TAG, "Firebase registration failed: " + error);
                        errorMessage.postValue(error);
                        isLoading.postValue(false);
                    }
                });
    }

    /**
     * Login: Firebase Auth first → then sync with local Room DB.
     * Firebase Auth session token is automatically used by Firestore.
     */
    public void loginUser(String email, String password) {
        isLoading.setValue(true);
        errorMessage.setValue(null);

        // Step 1: Sign in with Firebase Auth (cloud)
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().getUser() != null) {
                        FirebaseUser firebaseUser = task.getResult().getUser();
                        String firebaseUid = firebaseUser.getUid();
                        Log.d(TAG, "Firebase login success: " + firebaseUid);

                        // Step 2: Get or create local user cache
                        new Thread(() -> {
                            try {
                                User user = database.userDao().getUserByEmail(email);
                                if (user == null) {
                                    // First time login on this device — create local cache
                                    user = new User(email, "", firebaseUser.getDisplayName() != null
                                            ? firebaseUser.getDisplayName() : email.split("@")[0]);
                                    String salt = PasswordUtils.generateSalt();
                                    user.passwordSalt = salt;
                                    user.password = PasswordUtils.hashPassword(password, salt);
                                    user.loginMethod = "email";
                                    long userId = database.userDao().insertUser(user);
                                    user.id = (int) userId;
                                }
                                user.token = firebaseUid;
                                user.lastLogin = System.currentTimeMillis();
                                database.userDao().updateUser(user);

                                currentUser.postValue(user);
                                isLoading.postValue(false);
                            } catch (Exception e) {
                                Log.e(TAG, "Local DB sync failed", e);
                                // Firebase login success but local DB failed — still success
                                User user = new User(email, "", email.split("@")[0]);
                                user.token = firebaseUid;
                                currentUser.postValue(user);
                                isLoading.postValue(false);
                            }
                        }).start();
                    } else {
                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Invalid credentials";
                        Log.w(TAG, "Firebase login failed: " + error);
                        errorMessage.postValue(error);
                        isLoading.postValue(false);
                    }
                });
    }

    /**
     * Social login (Google, etc.) — Firebase Auth handles the provider token.
     */
    public void socialLogin(String email, String name, String socialProvider) {
        isLoading.setValue(true);
        errorMessage.setValue(null);

        // For social login, Firebase Auth is already handled by the provider SDK.
        // We just cache the user locally.
        new Thread(() -> {
            try {
                FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                String firebaseUid = firebaseUser != null ? firebaseUser.getUid() : "";

                User user = database.userDao().getUserByEmail(email);
                if (user == null) {
                    user = new User(email, "", name);
                    user.socialProvider = socialProvider;
                    user.loginMethod = "social";
                    user.isAdmin = false;
                    user.token = firebaseUid;
                    long userId = database.userDao().insertUser(user);
                    user.id = (int) userId;
                } else {
                    user.lastLogin = System.currentTimeMillis();
                    user.token = firebaseUid;
                    database.userDao().updateUser(user);
                }

                currentUser.postValue(user);
                errorMessage.postValue(null);
                isLoading.postValue(false);
            } catch (Exception e) {
                errorMessage.postValue("Social login failed: " + e.getMessage());
                isLoading.postValue(false);
            }
        }).start();
    }

    /**
     * Check if there's an existing Firebase Auth session (for auto-login).
     */
    public boolean isFirebaseAuthenticated() {
        return firebaseAuth.getCurrentUser() != null;
    }

    /**
     * Sign out from Firebase Auth.
     */
    public static void signOut() {
        FirebaseAuth.getInstance().signOut();
    }
}
