package com.cricket.scorer.ui.activities;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.cricket.scorer.R;
import com.cricket.scorer.utils.SessionManager;
import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY = 2000; // 2 seconds like web

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Animate elements like web's motion/react animations
        animateSplash();

        // Navigate after delay (matches web: setTimeout 2000ms)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager sessionManager = new SessionManager(SplashActivity.this);

            Intent intent;
            // User must be logged in BOTH locally AND with Firebase Auth
            boolean localLoggedIn = sessionManager.isLoggedIn();
            boolean firebaseLoggedIn = FirebaseAuth.getInstance().getCurrentUser() != null;

            if (localLoggedIn && firebaseLoggedIn) {
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                // Clear stale local session if Firebase session expired
                if (localLoggedIn && !firebaseLoggedIn) {
                    sessionManager.logout();
                }
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }

            startActivity(intent);
            finish();
        }, SPLASH_DELAY);
    }

    private void animateSplash() {
        View splashIcon = findViewById(R.id.splashIcon);
        TextView splashTitle = findViewById(R.id.splashTitle);
        TextView splashTagline = findViewById(R.id.splashTagline);
        View loadingDots = findViewById(R.id.loadingDots);
        View dot1 = findViewById(R.id.dot1);
        View dot2 = findViewById(R.id.dot2);
        View dot3 = findViewById(R.id.dot3);

        // Initial state - hidden
        splashIcon.setScaleX(0f);
        splashIcon.setScaleY(0f);
        splashIcon.setRotation(-180f);
        splashTitle.setAlpha(0f);
        splashTitle.setTranslationY(20f);
        splashTagline.setAlpha(0f);
        loadingDots.setAlpha(0f);

        // Icon: scale + rotate in (matches web: scale 0→1, rotate -180→0, 0.8s)
        ObjectAnimator iconScaleX = ObjectAnimator.ofFloat(splashIcon, "scaleX", 0f, 1f);
        ObjectAnimator iconScaleY = ObjectAnimator.ofFloat(splashIcon, "scaleY", 0f, 1f);
        ObjectAnimator iconRotate = ObjectAnimator.ofFloat(splashIcon, "rotation", -180f, 0f);
        AnimatorSet iconAnim = new AnimatorSet();
        iconAnim.playTogether(iconScaleX, iconScaleY, iconRotate);
        iconAnim.setDuration(800);
        iconAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        iconAnim.start();

        // Title: fade + slide up (matches web: delay 0.3s, 0.6s)
        ObjectAnimator titleAlpha = ObjectAnimator.ofFloat(splashTitle, "alpha", 0f, 1f);
        ObjectAnimator titleTranslate = ObjectAnimator.ofFloat(splashTitle, "translationY", 20f, 0f);
        AnimatorSet titleAnim = new AnimatorSet();
        titleAnim.playTogether(titleAlpha, titleTranslate);
        titleAnim.setDuration(600);
        titleAnim.setStartDelay(300);
        titleAnim.start();

        // Tagline: fade in (matches web: delay 0.6s, 0.6s)
        ObjectAnimator taglineAlpha = ObjectAnimator.ofFloat(splashTagline, "alpha", 0f, 1f);
        taglineAlpha.setDuration(600);
        taglineAlpha.setStartDelay(600);
        taglineAlpha.start();

        // Loading dots: fade in (matches web: delay 0.9s, 0.6s)
        ObjectAnimator dotsAlpha = ObjectAnimator.ofFloat(loadingDots, "alpha", 0f, 1f);
        dotsAlpha.setDuration(600);
        dotsAlpha.setStartDelay(900);
        dotsAlpha.start();

        // Small wave loader: subtle vertical motion + staggered timing
        animateDot(dot1, 0, 1.05f, 2.5f);
        animateDot(dot2, 120, 1.18f, 4f);
        animateDot(dot3, 240, 1.05f, 2.5f);
    }

    private void animateDot(View dot, long startDelay, float peakScale, float liftDp) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(dot, View.SCALE_X, 0.8f, peakScale);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(dot, View.SCALE_Y, 0.8f, peakScale);
        ObjectAnimator alpha = ObjectAnimator.ofFloat(dot, View.ALPHA, 0.5f, 1f);
        ObjectAnimator translationY = ObjectAnimator.ofFloat(dot, View.TRANSLATION_Y, 0f, -dpToPx(liftDp));

        scaleX.setDuration(700);
        scaleY.setDuration(700);
        alpha.setDuration(700);
        translationY.setDuration(700);

        scaleX.setRepeatCount(ObjectAnimator.INFINITE);
        scaleY.setRepeatCount(ObjectAnimator.INFINITE);
        alpha.setRepeatCount(ObjectAnimator.INFINITE);
        translationY.setRepeatCount(ObjectAnimator.INFINITE);

        scaleX.setRepeatMode(ObjectAnimator.REVERSE);
        scaleY.setRepeatMode(ObjectAnimator.REVERSE);
        alpha.setRepeatMode(ObjectAnimator.REVERSE);
        translationY.setRepeatMode(ObjectAnimator.REVERSE);

        scaleX.setStartDelay(startDelay);
        scaleY.setStartDelay(startDelay);
        alpha.setStartDelay(startDelay);
        translationY.setStartDelay(startDelay);

        AnimatorSet pulse = new AnimatorSet();
        pulse.playTogether(scaleX, scaleY, alpha, translationY);
        pulse.setInterpolator(new AccelerateDecelerateInterpolator());
        pulse.start();
    }

    private float dpToPx(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }
}

