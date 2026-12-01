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

public class DietaryRestrictionsActivity extends AppCompatActivity {

    private MaterialButton btnDietNone, btnLowCarb, btnDietDairy, btnLowSugar, btnLowFat, btnHighProtein, btnDietOther;
    private MaterialButton btnPreviousDiet, btnNextDiet;
    private UserPersistant userPersistant;
    private String userEmail;
    private boolean fromProfile = false;
    private final HashSet<String> selectedDiet = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dietary_restrictions);

        userPersistant = new UserPersistant(this);
        userEmail = getIntent().getStringExtra("email");
        if (userEmail == null || userEmail.isEmpty()) {
            userEmail = new SessionManager(this).getEmail();
        }
        fromProfile = getIntent().getBooleanExtra("from_profile", false);

        btnDietNone = findViewById(R.id.btnDietNone);
        btnLowCarb = findViewById(R.id.btnLowCarb);
        btnDietDairy = findViewById(R.id.btnDietDairy);
        btnLowSugar = findViewById(R.id.btnLowSugar);
        btnLowFat = findViewById(R.id.btnLowFat);
        btnHighProtein = findViewById(R.id.btnHighProtein);
        btnDietOther = findViewById(R.id.btnDietOther);
        btnPreviousDiet = findViewById(R.id.btnPreviousDiet);
        btnNextDiet = findViewById(R.id.btnNextDiet);

        if (fromProfile && btnNextDiet != null) {
            btnNextDiet.setText("Save");
        }

        // Load existing saved dietary preferences
        String savedDiet = userPersistant.getUserDietary(userEmail);
        if (savedDiet != null && !savedDiet.isEmpty()) {
            for (String p : savedDiet.split(",")) {
                selectedDiet.add(p.trim());
            }
        }

        preselectButton(btnDietNone, "None");
        preselectButton(btnLowCarb, "Low carb");
        preselectButton(btnDietDairy, "Dairy");
        preselectButton(btnLowSugar, "Low sugar");
        preselectButton(btnLowFat, "Low fat");
        preselectButton(btnHighProtein, "High protein");
        preselectButton(btnDietOther, "Other");

        setupToggle(btnDietNone, "None");
        setupToggle(btnLowCarb, "Low carb");
        setupToggle(btnDietDairy, "Dairy");
        setupToggle(btnLowSugar, "Low sugar");
        setupToggle(btnLowFat, "Low fat");
        setupToggle(btnHighProtein, "High protein");
        setupToggle(btnDietOther, "Other");

        btnPreviousDiet.setOnClickListener(v -> finish());

        btnNextDiet.setOnClickListener(v -> {
            StringBuilder sb = new StringBuilder();
            for (String diet : selectedDiet) {
                if (sb.length() > 0) sb.append(",");
                sb.append(diet);
            }

            userPersistant.saveUserDietary(userEmail, sb.toString());
            Toast.makeText(this, "Dietary restrictions saved!", Toast.LENGTH_SHORT).show();

            if (fromProfile) {
                finish();
            } else {
                Intent intent = new Intent(DietaryRestrictionsActivity.this, GoalActivity.class);
                intent.putExtra("email", userEmail);
                intent.putExtra("from_profile", false);
                startActivity(intent);
                finish();
            }
        });
    }

    private void preselectButton(MaterialButton button, String tag) {
        if (button != null && selectedDiet.contains(tag)) {
            int primaryColor = ContextCompat.getColor(this, R.color.sh_primary);
            button.setBackgroundTintList(ColorStateList.valueOf(primaryColor));
            button.setTextColor(Color.WHITE);
            button.setStrokeColor(ColorStateList.valueOf(primaryColor));
        }
    }

    private void setupToggle(MaterialButton button, String tag) {
        button.setOnClickListener(v -> {
            if (selectedDiet.contains(tag)) {
                selectedDiet.remove(tag);
                button.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
                button.setTextColor(Color.BLACK);
                button.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#CCCCCC")));
            } else {
                selectedDiet.add(tag);
                int primaryColor = ContextCompat.getColor(this, R.color.sh_primary);
                button.setBackgroundTintList(ColorStateList.valueOf(primaryColor));
                button.setTextColor(Color.WHITE);
                button.setStrokeColor(ColorStateList.valueOf(primaryColor));
            }
        });
    }
}
