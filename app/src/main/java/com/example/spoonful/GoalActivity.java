package com.example.spoonful;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spoonful.persistance.UserPersistant;
import com.google.android.material.button.MaterialButton;

import java.util.HashSet;

public class GoalActivity extends AppCompatActivity {

    private MaterialButton btnLoseWeight, btnMaintain, btnGainMuscle, btnEatHealthy;
    private MaterialButton btnPreviousGoal, btnFinish;
    private UserPersistant userPersistant;
    private final HashSet<String> selectedGoals = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goal);

        userPersistant = new UserPersistant(this);

        btnLoseWeight = findViewById(R.id.btnLoseWeight);
        btnMaintain = findViewById(R.id.btnMaintain);
        btnGainMuscle = findViewById(R.id.btnGainMuscle);
        btnEatHealthy = findViewById(R.id.btnEatHealthy);
        btnPreviousGoal = findViewById(R.id.btnPreviousGoal);
        btnFinish = findViewById(R.id.btnFinish);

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

            userPersistant.saveUserGoals(sb.toString());

            // Mark the entire onboarding flow as done!
            userPersistant.setOnboardingDone();

            Toast.makeText(this, "Welcome to Spoonful!", Toast.LENGTH_SHORT).show();

            // Navigate to HomeActivity and clear onboarding history so user can't press back into it
            Intent intent = new Intent(GoalActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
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
                button.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
                button.setTextColor(Color.WHITE);
                button.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
            }
        });
    }
}