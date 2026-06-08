package com.cricket.scorer.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import com.cricket.scorer.R;
import com.cricket.scorer.database.CricketScorerDatabase;
import com.cricket.scorer.models.User;
import com.cricket.scorer.network.FirestoreSyncManager;
import com.cricket.scorer.utils.SessionManager;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

public class LoginActivity extends AppCompatActivity {
    private static final String TAG = "LoginActivity";

    // Step 1 views
    private EditText countryCodeEditText;
    private EditText phoneEditText;
    private Button sendOtpButton;
    private View step1Layout;

    // Step 2 views
    private EditText otpEditText;
    private Button verifyOtpButton;
    private TextView resendOtpText;
    private View changeNumberText;
    private TextView otpSentToText;
    private View step2Layout;

    // Step indicators
    private View stepIndicator1;
    private View stepIndicator2;

    // Header
    private TextView loginHeaderTitle;
    private TextView loginHeaderSubtitle;

    // Firebase
    private FirebaseAuth firebaseAuth;
    private String verificationId;
    private PhoneAuthProvider.ForceResendingToken resendToken;
    private String fullPhoneNumber;

    // Session
    private SessionManager sessionManager;

    // Resend timer
    private CountDownTimer resendTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        firebaseAuth = FirebaseAuth.getInstance();
        sessionManager = new SessionManager(this);

        // Skip login if already authenticated
        if (sessionManager.isLoggedIn() && firebaseAuth.getCurrentUser() != null) {
            navigateToMain();
            return;
        }

        setContentView(R.layout.activity_login);
        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        // Step 1
        step1Layout = findViewById(R.id.step1Layout);
        countryCodeEditText = findViewById(R.id.countryCodeEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        sendOtpButton = findViewById(R.id.sendOtpButton);

        // Step 2
        step2Layout = findViewById(R.id.step2Layout);
        otpEditText = findViewById(R.id.otpEditText);
        verifyOtpButton = findViewById(R.id.verifyOtpButton);
        resendOtpText = findViewById(R.id.resendOtpText);
        changeNumberText = findViewById(R.id.changeNumberText);
        otpSentToText = findViewById(R.id.otpSentToText);

        // Indicators & header
        stepIndicator1 = findViewById(R.id.stepIndicator1);
        stepIndicator2 = findViewById(R.id.stepIndicator2);
        loginHeaderTitle = findViewById(R.id.loginHeaderTitle);
        loginHeaderSubtitle = findViewById(R.id.loginHeaderSubtitle);
    }

    private void setupClickListeners() {
        sendOtpButton.setOnClickListener(v -> sendOtp());

        verifyOtpButton.setOnClickListener(v -> verifyOtp());

        changeNumberText.setOnClickListener(v -> showStep1());

        resendOtpText.setOnClickListener(v -> {
            if (resendOtpText.isEnabled()) {
                resendOtp();
            }
        });
    }

    // ==========================================
    // STEP 1: Send OTP
    // ==========================================
    private void sendOtp() {
        String countryCode = countryCodeEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();

        if (countryCode.isEmpty()) {
            countryCodeEditText.setError("Required");
            return;
        }
        if (phone.length() < 10) {
            phoneEditText.setError("Enter a valid 10-digit mobile number");
            phoneEditText.requestFocus();
            return;
        }

        fullPhoneNumber = countryCode + phone;
        sendOtpButton.setEnabled(false);
        sendOtpButton.setText("Sending...");

        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(fullPhoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(phoneAuthCallbacks)
                .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void resendOtp() {
        if (resendToken == null || fullPhoneNumber == null) return;

        resendOtpText.setEnabled(false);
        resendOtpText.setText("Sending...");

        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(firebaseAuth)
                .setPhoneNumber(fullPhoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(this)
                .setCallbacks(phoneAuthCallbacks)
                .setForceResendingToken(resendToken)
                .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private final PhoneAuthProvider.OnVerificationStateChangedCallbacks phoneAuthCallbacks =
            new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                @Override
                public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                    // Auto-verification (instant verify or auto-retrieval)
                    Log.d(TAG, "onVerificationCompleted: auto-verified");
                    String code = credential.getSmsCode();
                    if (code != null) {
                        otpEditText.setText(code);
                    }
                    signInWithCredential(credential);
                }

                @Override
                public void onVerificationFailed(@NonNull FirebaseException e) {
                    Log.e(TAG, "onVerificationFailed", e);
                    sendOtpButton.setEnabled(true);
                    sendOtpButton.setText(R.string.login_send_otp);
                    Toast.makeText(LoginActivity.this,
                            "Verification failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }

                @Override
                public void onCodeSent(@NonNull String verId,
                                       @NonNull PhoneAuthProvider.ForceResendingToken token) {
                    Log.d(TAG, "onCodeSent: " + verId);
                    verificationId = verId;
                    resendToken = token;

                    sendOtpButton.setEnabled(true);
                    sendOtpButton.setText(R.string.login_send_otp);

                    Toast.makeText(LoginActivity.this, "OTP sent!", Toast.LENGTH_SHORT).show();
                    showStep2();
                }
            };

    // ==========================================
    // STEP 2: Verify OTP
    // ==========================================
    private void verifyOtp() {
        String otp = otpEditText.getText().toString().trim();
        if (otp.length() != 6) {
            showSimpleAlert("Please enter the 6-digit verification code.");
            otpEditText.requestFocus();
            return;
        }

        if (verificationId == null) {
            Toast.makeText(this, "Please request OTP first", Toast.LENGTH_SHORT).show();
            return;
        }

        verifyOtpButton.setEnabled(false);
        verifyOtpButton.setText("Verifying...");

        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, otp);
        signInWithCredential(credential);
    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = task.getResult().getUser();
                        if (firebaseUser != null) {
                            Log.d(TAG, "Phone auth success: " + firebaseUser.getUid());
                            saveUserAndNavigate(firebaseUser);
                        }
                    } else {
                        Log.e(TAG, "signInWithCredential failed", task.getException());
                        verifyOtpButton.setEnabled(true);
                        verifyOtpButton.setText(R.string.login_verify_otp);
                        showSimpleAlert("Invalid verification code. Please check and try again.");
                    }
                });
    }

    private void showSimpleAlert(String message) {
        // Inflate custom dialog layout
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_error_otp, null);
        TextView messageText = dialogView.findViewById(R.id.dialogMessage);
        messageText.setText(message);

        // Create styled dialog
        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .setCancelable(true)
                .show();
    }

    private void saveUserAndNavigate(FirebaseUser firebaseUser) {
        String uid = firebaseUser.getUid();
        String phone = firebaseUser.getPhoneNumber() != null
                ? firebaseUser.getPhoneNumber() : fullPhoneNumber;

        FirestoreSyncManager.getInstance().fetchUserFromCloud(uid, new FirestoreSyncManager.UserCallback() {
            @Override
            public void onUserLoaded(User cloudUser) {
                persistUserAndNavigate(firebaseUser, uid, phone, cloudUser);
            }

            @Override
            public void onError(String error) {
                Log.w(TAG, "Cloud profile load failed: " + error);
                persistUserAndNavigate(firebaseUser, uid, phone, null);
            }
        });
    }

    private void persistUserAndNavigate(FirebaseUser firebaseUser, String uid, String phone, User cloudUser) {
        new Thread(() -> {
            try {
                CricketScorerDatabase database = CricketScorerDatabase.getDatabase(getApplicationContext());
                User localUser = cloudUser != null ? cloudUser : database.userDao().getUserByPhone(phone);

                if (localUser == null) {
                    localUser = new User("", phone, firebaseUser.getDisplayName() != null
                            ? firebaseUser.getDisplayName() : "Player");
                    localUser.loginMethod = "phone";
                    localUser.isAdmin = false;
                    localUser.createdAt = System.currentTimeMillis();
                }

                localUser.phoneNumber = phone;
                localUser.token = uid;
                localUser.loginMethod = "phone";
                localUser.lastLogin = System.currentTimeMillis();

                if (localUser.name == null || localUser.name.trim().isEmpty()) {
                    localUser.name = "Player";
                }

                if (cloudUser == null) {
                    long userId = database.userDao().insertUser(localUser);
                    if (userId > 0) localUser.id = (int) userId;
                } else {
                    User existingUser = database.userDao().getUserByPhone(phone);
                    if (existingUser != null) {
                        localUser.id = existingUser.id;
                        database.userDao().updateUser(localUser);
                    } else {
                        long userId = database.userDao().insertUser(localUser);
                        if (userId > 0) localUser.id = (int) userId;
                    }
                }

                FirestoreSyncManager.getInstance().syncUserToCloud(localUser, uid);

                final User finalUser = localUser;
                runOnUiThread(() -> {
                    sessionManager.createSession(
                            finalUser.id,
                            uid,
                            finalUser.email != null ? finalUser.email : "",
                            finalUser.phoneNumber != null ? finalUser.phoneNumber : phone,
                            finalUser.name,
                            finalUser.isAdmin
                    );
                    navigateToMain();
                });
            } catch (Exception e) {
                Log.e(TAG, "User restore failed", e);
                runOnUiThread(() -> {
                    sessionManager.createSession(0, uid, "", phone, "Player", false);
                    navigateToMain();
                });
            }
        }).start();
    }

    // ==========================================
    // UI Step Switching
    // ==========================================
    private void showStep1() {
        step1Layout.setVisibility(View.VISIBLE);
        step2Layout.setVisibility(View.GONE);
        stepIndicator1.setBackgroundColor(getColor(R.color.green_500));
        stepIndicator2.setBackgroundColor(getColor(R.color.gray_200));
        loginHeaderTitle.setText(R.string.login_sign_in);
        loginHeaderSubtitle.setText(R.string.login_title);
        if (resendTimer != null) resendTimer.cancel();
    }

    private void showStep2() {
        step1Layout.setVisibility(View.GONE);
        step2Layout.setVisibility(View.VISIBLE);
        stepIndicator1.setBackgroundColor(getColor(R.color.green_500));
        stepIndicator2.setBackgroundColor(getColor(R.color.green_500));
        loginHeaderTitle.setText(R.string.login_verify_title);
        loginHeaderSubtitle.setText(R.string.otp_sent_subtitle);

        otpSentToText.setText(getString(R.string.otp_sent_to, fullPhoneNumber));
        otpEditText.setText("");
        otpEditText.requestFocus();
        verifyOtpButton.setEnabled(true);
        verifyOtpButton.setText(R.string.login_verify_otp);

        startResendTimer();
    }

    private void startResendTimer() {
        resendOtpText.setEnabled(false);
        if (resendTimer != null) resendTimer.cancel();

        resendTimer = new CountDownTimer(60000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                resendOtpText.setText(getString(R.string.resend_otp_timer,
                        (int) (millisUntilFinished / 1000)));
                resendOtpText.setTextColor(getColor(R.color.gray_400));
            }

            @Override
            public void onFinish() {
                resendOtpText.setEnabled(true);
                resendOtpText.setText(R.string.login_resend_otp);
                resendOtpText.setTextColor(getColor(R.color.green_600));
            }
        }.start();
    }

    private void navigateToMain() {
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finish();
    }

    @Override
    public void onBackPressed() {
        if (step2Layout.getVisibility() == View.VISIBLE) {
            showStep1();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (resendTimer != null) resendTimer.cancel();
    }
}
