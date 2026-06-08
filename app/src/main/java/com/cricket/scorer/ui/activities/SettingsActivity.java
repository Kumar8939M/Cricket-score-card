package com.cricket.scorer.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.cricket.scorer.R;
import com.cricket.scorer.utils.SessionManager;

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

        // Switches (preferences stored in SharedPreferences in a real app)
        SwitchCompat notificationsSwitch = findViewById(R.id.notificationsSwitch);
        SwitchCompat soundSwitch = findViewById(R.id.soundSwitch);
        SwitchCompat vibrationSwitch = findViewById(R.id.vibrationSwitch);

        notificationsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // TODO: Save notification preference
        });

        soundSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // TODO: Save sound preference
        });

        vibrationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // TODO: Save vibration preference
        });

        // Logout
        Button logoutButton = findViewById(R.id.logoutButton);
        logoutButton.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Logout", (dialog, which) -> {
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

