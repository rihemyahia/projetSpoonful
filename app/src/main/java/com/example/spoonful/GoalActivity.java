package com.example.spoonful;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.spoonful.persistance.UserPersistant;
import com.google.android.material.button.MaterialButton;

import java.util.HashSet;

public class GoalActivity extends AppCompatActivity {

    private MaterialButton btnLoseWeight, btnMaintain, btnGainMuscle, btnEatHealthy;
    private MaterialButton btnPreviousGoal, btnFinish;
    private UserPersistant userPersistant;
    private String userEmail;
    private boolean fromProfile = false;
    private final HashSet<String> selectedGoals = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goal);

        userPersistant = new UserPersistant(this);
        userEmail = getIntent().getStringExtra("email");
        if (userEmail == null || userEmail.isEmpty()) {
            userEmail = new SessionManager(this).getEmail();
        }
        fromProfile = getIntent().getBooleanExtra("from_profile", false);

        btnLoseWeight = findViewById(R.id.btnLoseWeight);
        btnMaintain = findViewById(R.id.btnMaintain);
        btnGainMuscle = findViewById(R.id.btnGainMuscle);
        btnEatHealthy = findViewById(R.id.btnEatHealthy);
        btnPreviousGoal = findViewById(R.id.btnPreviousGoal);
        btnFinish = findViewById(R.id.btnFinish);

        if (fromProfile && btnFinish != null) {
            btnFinish.setText("Save");
        }

        // Load existing saved goals
        String savedGoals = userPersistant.getUserGoals(userEmail);
        if (savedGoals != null && !savedGoals.isEmpty()) {
            for (String p : savedGoals.split(",")) {
                selectedGoals.add(p.trim());
            }
        }

        preselectButton(btnLoseWeight, "Lose weight");
        preselectButton(btnMaintain, "Maintain");
        preselectButton(btnGainMuscle, "Gain muscle");
        preselectButton(btnEatHealthy, "Eat healthier");

        setupToggle(btnLoseWeight, "Lose weight");
        setupToggle(btnMaintain, "Maintain");
        setupToggle(btnGainMuscle, "Gain muscle");
        setupToggle(btnEatHealthy, "Eat healthier");

        btnPreviousGoal.setOnClickListener(v -> finish());

        btnFinish.setOnClickListener(v -> {
            // Convert goals to string and save them
            StringBuilder sb = new StringBuilder();
            for (String goal : selectedGoals) {
                if (sb.length() > 0) sb.append(",");
                sb.append(goal);
            }

            userPersistant.saveUserGoals(userEmail, sb.toString());
            Toast.makeText(this, "Goals saved!", Toast.LENGTH_SHORT).show();

            if (fromProfile) {
                finish();
            } else {
                // Mark the entire onboarding flow as done!
                userPersistant.setOnboardingDone(userEmail);

                Toast.makeText(this, "Welcome to Spoonful!", Toast.LENGTH_SHORT).show();

                // Navigate to HomeActivity and clear onboarding history so user can't press back into it
                Intent intent = new Intent(GoalActivity.this, HomeActivity.class);
                intent.putExtra("email", userEmail);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    private void preselectButton(MaterialButton button, String tag) {
        if (button != null && selectedGoals.contains(tag)) {
            int primaryColor = ContextCompat.getColor(this, R.color.sh_primary);
            button.setBackgroundTintList(ColorStateList.valueOf(primaryColor));
            button.setTextColor(Color.WHITE);
            button.setStrokeColor(ColorStateList.valueOf(primaryColor));
        }
    }

    private void setupToggle(MaterialButton button, String tag) {
        button.setOnClickListener(v -> {
            if (selectedGoals.contains(tag)) {
                selectedGoals.remove(tag);
                button.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
                button.setTextColor(Color.BLACK);
                button.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#CCCCCC")));
            } else {
                selectedGoals.add(tag);
                int primaryColor = ContextCompat.getColor(this, R.color.sh_primary);
                button.setBackgroundTintList(ColorStateList.valueOf(primaryColor));
                button.setTextColor(Color.WHITE);
                button.setStrokeColor(ColorStateList.valueOf(primaryColor));
            }
        });
    }
}
