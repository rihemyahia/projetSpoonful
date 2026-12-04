package com.example.spoonful;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Toast;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.content.SharedPreferences;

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
    private EditText inputAge, inputHeight, inputWeight;
    private Spinner spinnerSex, spinnerActivity;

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
        inputAge = findViewById(R.id.inputAge);
        inputHeight = findViewById(R.id.inputHeight);
        inputWeight = findViewById(R.id.inputWeight);
        spinnerSex = findViewById(R.id.spinnerSex);
        spinnerActivity = findViewById(R.id.spinnerActivity);
        spinnerSex.setAdapter(ArrayAdapter.createFromResource(this, R.array.nutrition_sex_options,
                android.R.layout.simple_spinner_dropdown_item));
        spinnerActivity.setAdapter(ArrayAdapter.createFromResource(this, R.array.nutrition_activity_options,
                android.R.layout.simple_spinner_dropdown_item));

        inputAge.setText(userPersistant.getNutritionSetting(userEmail, "nutrition_age"));
        inputHeight.setText(userPersistant.getNutritionSetting(userEmail, "nutrition_height_cm"));
        SharedPreferences progressPrefs = getSharedPreferences("SpoonfulProgress", MODE_PRIVATE);
        String trackedWeight = progressPrefs.getString("weight_" + userEmail, null);
        String savedWeight = trackedWeight == null ? userPersistant.getNutritionSetting(userEmail, "nutrition_weight_kg")
                : trackedWeight.replaceAll("(?i)\\s*kg\\s*", "").trim();
        inputWeight.setText(savedWeight);
        selectSpinnerValue(spinnerSex, userPersistant.getNutritionSetting(userEmail, "nutrition_sex"),
                new String[]{"", "male", "female"});
        selectSpinnerValue(spinnerActivity, userPersistant.getNutritionSetting(userEmail, "nutrition_activity"),
                new String[]{"", "sedentary", "light", "moderate", "high", "very_high"});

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
            String age = inputAge.getText().toString().trim();
            String height = inputHeight.getText().toString().trim();
            String weight = inputWeight.getText().toString().trim();
            int weightGoalCount = 0;
            for (String goal : new String[]{"Lose weight", "Maintain", "Gain muscle"}) {
                if (selectedGoals.contains(goal)) weightGoalCount++;
            }
            boolean nutritionComplete = !age.isEmpty() && !height.isEmpty() && !weight.isEmpty()
                    && spinnerSex.getSelectedItemPosition() != 0
                    && spinnerActivity.getSelectedItemPosition() != 0;
            if ((!fromProfile && (!nutritionComplete || weightGoalCount != 1))
                    || (fromProfile && weightGoalCount != 1)) {
                Toast.makeText(this, R.string.nutrition_missing, Toast.LENGTH_LONG).show();
                return;
            }
            if (nutritionComplete) {
                try {
                    if (Integer.parseInt(age) <= 0 || Double.parseDouble(height) <= 0
                            || Double.parseDouble(weight) <= 0) throw new NumberFormatException();
                } catch (NumberFormatException ex) {
                    Toast.makeText(this, R.string.nutrition_missing, Toast.LENGTH_LONG).show();
                    return;
                }
            }
            // Convert goals to string and save them
            StringBuilder sb = new StringBuilder();
            for (String goal : selectedGoals) {
                if (sb.length() > 0) sb.append(",");
                sb.append(goal);
            }

            userPersistant.saveUserGoals(userEmail, sb.toString());
            if (nutritionComplete) {
                String sex = spinnerSex.getSelectedItemPosition() == 1 ? "male" : "female";
                String activity = new String[]{"", "sedentary", "light", "moderate", "high", "very_high"}[
                        spinnerActivity.getSelectedItemPosition()];
                userPersistant.saveNutritionProfile(userEmail, age, sex, height, weight, activity);
                getSharedPreferences("SpoonfulProgress", MODE_PRIVATE).edit()
                        .putString("weight_" + userEmail, weight + " Kg").apply();
            }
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

    private void selectSpinnerValue(Spinner spinner, String saved, String[] values) {
        if (saved == null) return;
        for (int i = 1; i < values.length; i++) {
            if (values[i].equals(saved)) {
                spinner.setSelection(i);
                return;
            }
        }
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
