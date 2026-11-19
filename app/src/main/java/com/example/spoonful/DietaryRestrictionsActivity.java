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

public class DietaryRestrictionsActivity extends AppCompatActivity {

    private MaterialButton btnDietNone, btnLowCarb, btnDietDairy, btnLowSugar, btnLowFat, btnHighProtein, btnDietOther;
    private MaterialButton btnPreviousDiet, btnNextDiet;
    private UserPersistant userPersistant;
    private final HashSet<String> selectedDiet = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dietary_restrictions);

        userPersistant = new UserPersistant(this);

        btnDietNone = findViewById(R.id.btnDietNone);
        btnLowCarb = findViewById(R.id.btnLowCarb);
        btnDietDairy = findViewById(R.id.btnDietDairy);
        btnLowSugar = findViewById(R.id.btnLowSugar);
        btnLowFat = findViewById(R.id.btnLowFat);
        btnHighProtein = findViewById(R.id.btnHighProtein);
        btnDietOther = findViewById(R.id.btnDietOther);
        btnPreviousDiet = findViewById(R.id.btnPreviousDiet);
        btnNextDiet = findViewById(R.id.btnNextDiet);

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

            userPersistant.saveUserDietary(sb.toString());

            Toast.makeText(this, "Dietary restrictions saved!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(DietaryRestrictionsActivity.this, GoalActivity.class);
            startActivity(intent);
        });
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
                button.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
                button.setTextColor(Color.WHITE);
                button.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
            }
        });
    }
}