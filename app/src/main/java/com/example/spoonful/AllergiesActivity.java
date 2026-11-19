package com.example.spoonful;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spoonful.persistance.UserPersistant;
import com.google.android.material.button.MaterialButton;

import java.util.HashSet;

public class AllergiesActivity extends AppCompatActivity {

    private MaterialButton btnNone, btnGluten, btnDairy, btnNuts, btnShellfish, btnEggs, btnOther;
    private MaterialButton btnPrevious, btnNext;
    private UserPersistant userPersistant;
    private String userEmail, userPrenom;

    // Track selected options
    private final HashSet<String> selectedAllergies = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_allergies);

        userPersistant = new UserPersistant(this);

        userEmail = getIntent().getStringExtra("email");
        userPrenom = getIntent().getStringExtra("prenom");

        btnNone = findViewById(R.id.btnNone);
        btnGluten = findViewById(R.id.btnGluten);
        btnDairy = findViewById(R.id.btnDairy);
        btnNuts = findViewById(R.id.btnNuts);
        btnShellfish = findViewById(R.id.btnShellfish);
        btnEggs = findViewById(R.id.btnEggs);
        btnOther = findViewById(R.id.btnOther);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);

        // Setup click listeners for toggleable selection chips
        setupToggle(btnNone, "None");
        setupToggle(btnGluten, "Gluten");
        setupToggle(btnDairy, "Dairy");
        setupToggle(btnNuts, "Nuts");
        setupToggle(btnShellfish, "Shellfish");
        setupToggle(btnEggs, "Eggs");
        setupToggle(btnOther, "Other");

        btnPrevious.setOnClickListener(v -> finish()); // Go back to location or previous screen

        btnNext.setOnClickListener(v -> {
            StringBuilder sb = new StringBuilder();
            for (String allergy : selectedAllergies) {
                if (sb.length() > 0) sb.append(",");
                sb.append(allergy);
            }
            userPersistant.saveUserAllergies(userEmail, sb.toString());

            // Go to Step 2: Dietary Restrictions
            Intent intent = new Intent(AllergiesActivity.this, DietaryRestrictionsActivity.class);
            intent.putExtra("email", userEmail);
            intent.putExtra("prenom", userPrenom);
            startActivity(intent);
        });
    }

    private void setupToggle(MaterialButton button, String tag) {
        button.setOnClickListener(v -> {
            if (selectedAllergies.contains(tag)) {
                // Deselect
                selectedAllergies.remove(tag);
                button.setBackgroundTintList(ColorStateList.valueOf(Color.TRANSPARENT));
                button.setTextColor(Color.BLACK);
                button.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#CCCCCC")));
            } else {
                // Select (Green color matching your app theme)
                selectedAllergies.add(tag);
                button.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
                button.setTextColor(Color.WHITE);
                button.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
            }
        });
    }
}
