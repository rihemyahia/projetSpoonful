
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

        UserPersistant userPersistant = new UserPersistant(this);
        SessionManager sessionManager = new SessionManager(this);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            if (!userPersistant.isOnboardingDone()) {

                startActivity(new Intent(
                        SplashActivity.this,
                        IntroActivity.class
                ));

            } else if (sessionManager.isLoggedIn()) {

                String email = sessionManager.getEmail();

                Intent intent = new Intent(
                        SplashActivity.this,
                        HomeActivity.class
                );

                intent.putExtra("email", email);
                startActivity(intent);

            } else {

                startActivity(new Intent(
                        SplashActivity.this,
                        LoginActivity.class
                ));
            }

            finish();

        }, 500);
    }
}
