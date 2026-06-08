package com.cricket.scorer.ui.activities;

import android.os.Bundle;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.cricket.scorer.R;
import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.User;
import com.cricket.scorer.network.FirestoreSyncManager;
import com.cricket.scorer.utils.SessionManager;

public class ProfileActivity extends AppCompatActivity {
    private EditText nameEditText;
    private EditText emailEditText;
    private EditText phoneEditText;
    private Button saveButton;
    private ImageView backButton;
    
    private SessionManager sessionManager;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new SessionManager(this);
        initializeViews();
        loadUserData();
        setupClickListeners();
    }

    private void initializeViews() {
        nameEditText = findViewById(R.id.profileNameEditText);
        emailEditText = findViewById(R.id.profileEmailEditText);
        phoneEditText = findViewById(R.id.profilePhoneEditText);
        saveButton = findViewById(R.id.profileSaveButton);
        backButton = findViewById(R.id.profileBackButton);
    }

    private void loadUserData() {
        new Thread(() -> {
            try {
                CricketScorerDatabase database = CricketScorerDatabase.getDatabase(getApplicationContext());
                int userId = sessionManager.getUserId();
                currentUser = userId > 0 ? database.userDao().getUserById(userId) : null;

                if (currentUser == null) {
                    String phone = sessionManager.getUserPhone();
                    if (phone != null && !phone.isEmpty()) {
                        currentUser = database.userDao().getUserByPhone(phone);
                    }
                }

                if (currentUser != null) {
                    runOnUiThread(() -> {
                        nameEditText.setText(currentUser.name != null ? currentUser.name : "");
                        emailEditText.setText(currentUser.email != null ? currentUser.email : "");
                        phoneEditText.setText(currentUser.phoneNumber != null ? currentUser.phoneNumber : "");
                        // Disable phone field - it cannot be edited
                        phoneEditText.setEnabled(false);
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(ProfileActivity.this, 
                        "Failed to load profile", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> finish());

        saveButton.setOnClickListener(v -> saveUserData());
    }

    private void saveUserData() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();

        if (name.isEmpty()) {
            nameEditText.setError("Name is required");
            nameEditText.requestFocus();
            return;
        }

        if (currentUser == null) {
            Toast.makeText(this, "Error loading profile", Toast.LENGTH_SHORT).show();
            return;
        }

        currentUser.name = name;
        currentUser.email = email;
        currentUser.phoneNumber = phone;

        saveButton.setEnabled(false);
        saveButton.setText("Saving...");

        new Thread(() -> {
            try {
                CricketScorerDatabase database = CricketScorerDatabase.getDatabase(getApplicationContext());
                database.userDao().updateUser(currentUser);
                FirestoreSyncManager.getInstance().syncUserToCloud(currentUser, sessionManager.getToken());

                // Update session manager with new name
                if (!name.equals(sessionManager.getUserName())) {
                    sessionManager.updateUserName(name);
                }
                if (!email.equals(sessionManager.getUserEmail())) {
                    sessionManager.updateUserEmail(email);
                }
                if (!phone.equals(sessionManager.getUserPhone())) {
                    sessionManager.updateUserPhone(phone);
                }

                runOnUiThread(() -> {
                    // Hide keyboard
                    hideKeyboard();
                    
                    // Remove focus and cursor from fields
                    nameEditText.clearFocus();
                    emailEditText.clearFocus();
                    phoneEditText.clearFocus();
                    
                    saveButton.setEnabled(true);
                    saveButton.setText("Save Changes");
                    Toast.makeText(ProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    
                    // Fields remain editable for future changes
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    saveButton.setEnabled(true);
                    saveButton.setText("Save Changes");
                    Toast.makeText(ProfileActivity.this, "Failed to save profile", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }
}
