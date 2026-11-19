package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

import com.example.spoonful.persistance.UserPersistant;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Optional: setContentView(R.layout.activity_splash); if you have a logo

        UserPersistant userPersistant = new UserPersistant(this);

        // Small delay so the app doesn't flash instantly
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (userPersistant.isOnboardingDone()) {
                // Already saw intro -> go straight to Login
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            } else {
                // First time -> show the wheel intro
                startActivity(new Intent(SplashActivity.this, IntroActivity.class));
            }
            finish(); // Close splash so back button doesn't return here
        }, 500);
    }
}