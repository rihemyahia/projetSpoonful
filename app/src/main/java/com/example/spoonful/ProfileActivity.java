package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spoonful.Model.User;
import com.example.spoonful.persistance.UserPersistant;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvFullName, tvEmail, tvAddress, tvAllergies, tvDietary, tvGoals;
    private MaterialCardView cardAddress, cardAllergies, cardDietary, cardGoals;
    private MaterialButton btnLogout;

    private UserPersistant userPersistant;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        userPersistant = new UserPersistant(this);

        userEmail = getIntent().getStringExtra("email");
        if (userEmail == null || userEmail.isEmpty()) {
            userEmail = new SessionManager(this).getEmail();
        }

        tvFullName = findViewById(R.id.tvFullName);
        tvEmail = findViewById(R.id.tvEmail);

        tvAddress = findViewById(R.id.tvAddress);
        tvAllergies = findViewById(R.id.tvAllergies);
        tvDietary = findViewById(R.id.tvDietary);
        tvGoals = findViewById(R.id.tvGoals);

        cardAddress = findViewById(R.id.cardAddress);
        cardAllergies = findViewById(R.id.cardAllergies);
        cardDietary = findViewById(R.id.cardDietary);
        cardGoals = findViewById(R.id.cardGoals);

        btnLogout = findViewById(R.id.btnLogout);

        loadProfile();

        cardAddress.setOnClickListener(v -> {
            Intent intent = new Intent(this, LocationActivity.class);
            intent.putExtra("email", userEmail);
            intent.putExtra("from_profile", true);
            startActivity(intent);
        });

        cardAllergies.setOnClickListener(v -> {
            Intent intent = new Intent(this, AllergiesActivity.class);
            intent.putExtra("email", userEmail);
            intent.putExtra("from_profile", true);
            startActivity(intent);
        });

        cardDietary.setOnClickListener(v -> {
            Intent intent = new Intent(this, DietaryRestrictionsActivity.class);
            intent.putExtra("email", userEmail);
            intent.putExtra("from_profile", true);
            startActivity(intent);
        });

        cardGoals.setOnClickListener(v -> {
            Intent intent = new Intent(this, GoalActivity.class);
            intent.putExtra("email", userEmail);
            intent.putExtra("from_profile", true);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            new SessionManager(this).logout();

            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );
            startActivity(intent);
            finish();
        });

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        if (nav != null) {
            BottomNavHelper.setupBottomNav(
                    this, nav, R.id.nav_profile, userEmail
            );
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfile();
    }

    private void loadProfile() {
        if (userEmail == null || userEmail.isEmpty()) return;
        User user = userPersistant.findByEmail(userEmail);

        if (user != null) {
            if (tvFullName != null) {
                String fullName = (user.getPrenom() != null ? user.getPrenom() : "") + " " + (user.getNom() != null ? user.getNom() : "");
                tvFullName.setText(fullName.trim());
            }
            if (tvEmail != null) tvEmail.setText(user.getEmail());
        }

        String address = userPersistant.getUserAddress(userEmail);
        if (tvAddress != null) {
            tvAddress.setText(address != null && !address.isEmpty() ? address : "Set delivery address");
        }

        String allergies = userPersistant.getUserAllergies(userEmail);
        if (tvAllergies != null) {
            tvAllergies.setText(allergies != null && !allergies.isEmpty() ? allergies : "None");
        }

        String dietary = userPersistant.getUserDietary(userEmail);
        if (tvDietary != null) {
            tvDietary.setText(dietary != null && !dietary.isEmpty() ? dietary : "None");
        }

        String goals = userPersistant.getUserGoals(userEmail);
        if (tvGoals != null) {
            tvGoals.setText(goals != null && !goals.isEmpty() ? goals : "None");
        }
    }
}
