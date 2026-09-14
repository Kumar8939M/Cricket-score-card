package com.cricket.scorer.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public class SessionManager {
    private static final String PREF_NAME = "cricket_scorer_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_IS_ADMIN = "is_admin";
    private static final String KEY_LOGIN_TIME = "login_time";
    private static final String KEY_PHONE = "user_phone";

    private final SharedPreferences sharedPreferences;

    public SessionManager(Context context) {
        SharedPreferences prefs;
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            prefs = EncryptedSharedPreferences.create(
                    context,
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM);
        } catch (Exception e) {
            // Fallback to regular SharedPreferences on devices with Keystore issues
            android.util.Log.w("SessionManager",
                    "EncryptedSharedPreferences failed, using fallback", e);
            prefs = context.getSharedPreferences(PREF_NAME + "_fallback",
                    Context.MODE_PRIVATE);
        }
        sharedPreferences = prefs;
    }

    public void createSession(int userId, String token, String email, String name, boolean isAdmin) {
        createSession(userId, token, email, "", name, isAdmin);
    }

    public void createSession(int userId, String token, String email, String phone, String name, boolean isAdmin) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_PHONE, phone);
        editor.putString(KEY_NAME, name);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putBoolean(KEY_IS_ADMIN, isAdmin);
        editor.putLong(KEY_LOGIN_TIME, System.currentTimeMillis());
        editor.apply();
    }

    public void logout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public int getUserId() {
        return sharedPreferences.getInt(KEY_USER_ID, -1);
    }

    public String getToken() {
        return sharedPreferences.getString(KEY_TOKEN, "");
    }

    public String getUserEmail() {
        return sharedPreferences.getString(KEY_EMAIL, "");
    }

    public String getUserPhone() {
        return sharedPreferences.getString(KEY_PHONE, "");
    }

    public String getUserName() {
        return sharedPreferences.getString(KEY_NAME, "");
    }

    public boolean isAdmin() {
        return sharedPreferences.getBoolean(KEY_IS_ADMIN, false);
    }

    public long getLoginTime() {
        return sharedPreferences.getLong(KEY_LOGIN_TIME, 0);
    }

    public void updateUserName(String name) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_NAME, name);
        editor.apply();
    }

    public void updateUserEmail(String email) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_EMAIL, email);
        editor.apply();
    }

    public void updateUserPhone(String phone) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_PHONE, phone);
        editor.apply();
    }

    public void setNotificationsEnabled(boolean enabled) {
        sharedPreferences.edit().putBoolean("pref_notifications", enabled).apply();
    }

    public boolean isNotificationsEnabled() {
        return sharedPreferences.getBoolean("pref_notifications", true);
    }

    public void setSoundEnabled(boolean enabled) {
        sharedPreferences.edit().putBoolean("pref_sound", enabled).apply();
    }

    public boolean isSoundEnabled() {
        return sharedPreferences.getBoolean("pref_sound", true);
    }

    public void setVibrationEnabled(boolean enabled) {
        sharedPreferences.edit().putBoolean("pref_vibration", enabled).apply();
    }

    public boolean isVibrationEnabled() {
        return sharedPreferences.getBoolean("pref_vibration", true);
    }
}
