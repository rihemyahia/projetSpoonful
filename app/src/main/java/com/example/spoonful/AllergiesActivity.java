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

public class AllergiesActivity extends AppCompatActivity {

    private MaterialButton btnNone, btnGluten, btnDairy, btnNuts, btnShellfish, btnEggs, btnOther;
    private MaterialButton btnPrevious, btnNext;
    private UserPersistant userPersistant;
    private String userEmail, userPrenom;
    private boolean fromProfile = false;

    // Track selected options
    private final HashSet<String> selectedAllergies = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_allergies);

        userPersistant = new UserPersistant(this);

        userEmail = getIntent().getStringExtra("email");
        if (userEmail == null || userEmail.isEmpty()) {
            userEmail = new SessionManager(this).getEmail();
        }
        userPrenom = getIntent().getStringExtra("prenom");
        fromProfile = getIntent().getBooleanExtra("from_profile", false);

        btnNone = findViewById(R.id.btnNone);
        btnGluten = findViewById(R.id.btnGluten);
        btnDairy = findViewById(R.id.btnDairy);
        btnNuts = findViewById(R.id.btnNuts);
        btnShellfish = findViewById(R.id.btnShellfish);
        btnEggs = findViewById(R.id.btnEggs);
        btnOther = findViewById(R.id.btnOther);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);

        if (fromProfile && btnNext != null) {
            btnNext.setText("Save");
        }

        // Load existing saved allergies
        String savedAllergies = userPersistant.getUserAllergies(userEmail);
        if (savedAllergies != null && !savedAllergies.isEmpty()) {
            for (String p : savedAllergies.split(",")) {
                selectedAllergies.add(p.trim());
            }
        }

        // Pre-highlight buttons
        preselectButton(btnNone, "None");
        preselectButton(btnGluten, "Gluten");
        preselectButton(btnDairy, "Dairy");
        preselectButton(btnNuts, "Nuts");
        preselectButton(btnShellfish, "Shellfish");
        preselectButton(btnEggs, "Eggs");
        preselectButton(btnOther, "Other");

        // Setup click listeners for toggleable selection chips
        setupToggle(btnNone, "None");
        setupToggle(btnGluten, "Gluten");
        setupToggle(btnDairy, "Dairy");
        setupToggle(btnNuts, "Nuts");
        setupToggle(btnShellfish, "Shellfish");
        setupToggle(btnEggs, "Eggs");
        setupToggle(btnOther, "Other");

        btnPrevious.setOnClickListener(v -> finish());

        btnNext.setOnClickListener(v -> {
            StringBuilder sb = new StringBuilder();
            for (String allergy : selectedAllergies) {
                if (sb.length() > 0) sb.append(",");
                sb.append(allergy);
            }
            userPersistant.saveUserAllergies(userEmail, sb.toString());
            Toast.makeText(this, "Allergies saved!", Toast.LENGTH_SHORT).show();

            if (fromProfile) {
                finish();
            } else {
                Intent intent = new Intent(AllergiesActivity.this, DietaryRestrictionsActivity.class);
                intent.putExtra("email", userEmail);
                intent.putExtra("prenom", userPrenom);
                intent.putExtra("from_profile", false);
                startActivity(intent);
                // Do NOT call finish() here so AllergiesActivity stays in backstack for Previous button
            }
        });
    }

    private void preselectButton(MaterialButton button, String tag) {
        if (button != null && selectedAllergies.contains(tag)) {
            int primaryColor = ContextCompat.getColor(this, R.color.sh_primary);
            button.setBackgroundTintList(ColorStateList.valueOf(primaryColor));
            button.setTextColor(Color.WHITE);
            button.setStrokeColor(ColorStateList.valueOf(primaryColor));
        }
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
                // Select (Primary color matching your app theme)
                selectedAllergies.add(tag);
                int primaryColor = ContextCompat.getColor(this, R.color.sh_primary);
                button.setBackgroundTintList(ColorStateList.valueOf(primaryColor));
                button.setTextColor(Color.WHITE);
                button.setStrokeColor(ColorStateList.valueOf(primaryColor));
            }
        });
    }
}
