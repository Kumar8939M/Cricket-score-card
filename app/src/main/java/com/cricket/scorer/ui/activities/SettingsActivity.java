package com.cricket.scorer.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.cricket.scorer.R;
import com.cricket.scorer.utils.SessionManager;
import com.cricket.scorer.viewmodels.AuthViewModel;

public class SettingsActivity extends AppCompatActivity {
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        sessionManager = new SessionManager(this);
        initializeViews();
    }

    private void initializeViews() {
        ImageView backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());

        // Profile info
        TextView userName = findViewById(R.id.settingsUserName);
        TextView userEmail = findViewById(R.id.settingsUserEmail);

        String name = sessionManager.getUserName();
        String email = sessionManager.getUserEmail();
        if (name != null && !name.isEmpty()) userName.setText(name);
        if (email != null && !email.isEmpty()) userEmail.setText(email);

        // Switches
        SwitchCompat notificationsSwitch = findViewById(R.id.notificationsSwitch);
        SwitchCompat soundSwitch = findViewById(R.id.soundSwitch);
        SwitchCompat vibrationSwitch = findViewById(R.id.vibrationSwitch);

        notificationsSwitch.setChecked(sessionManager.isNotificationsEnabled());
        soundSwitch.setChecked(sessionManager.isSoundEnabled());
        vibrationSwitch.setChecked(sessionManager.isVibrationEnabled());

        notificationsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sessionManager.setNotificationsEnabled(isChecked);
            Toast.makeText(this, isChecked ? "Notifications enabled" : "Notifications disabled", Toast.LENGTH_SHORT).show();
        });

        soundSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sessionManager.setSoundEnabled(isChecked);
        });

        vibrationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sessionManager.setVibrationEnabled(isChecked);
        });

        // Logout
        Button logoutButton = findViewById(R.id.logoutButton);
        logoutButton.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Logout", (dialog, which) -> {
                        AuthViewModel.signOut();
                        sessionManager.logout();
                        Intent loginIntent = new Intent(SettingsActivity.this, LoginActivity.class);
                        loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(loginIntent);
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }
}
