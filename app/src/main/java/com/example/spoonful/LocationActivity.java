package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.spoonful.persistance.UserPersistant;
import com.google.android.material.button.MaterialButton;

public class LocationActivity extends AppCompatActivity {

    private MaterialButton btnLocateMe;
    private UserPersistant userPersistant;
    private String userEmail, userPrenom;

    private final ActivityResultLauncher<Intent> mapPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    double lat = data.getDoubleExtra("lat", 0.0);
                    double lng = data.getDoubleExtra("lng", 0.0);
                    String address = data.getStringExtra("address");

                    if (address != null && !address.isEmpty()) {
                        userPersistant.saveUserLocation(userEmail, lat, lng, address);
                        Toast.makeText(this, "Localisation enregistrée !", Toast.LENGTH_SHORT).show();
                        if (getIntent().getBooleanExtra("from_profile", false)) {
                            finish();
                        } else {
                            goToHome();
                        }
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location);

        userPersistant = new UserPersistant(this);

        // Get user info passed from Login/Register if needed
        userEmail = getIntent().getStringExtra("email");
        if (userEmail == null || userEmail.isEmpty()) {
            userEmail = new SessionManager(this).getEmail();
        }
        userPrenom = getIntent().getStringExtra("prenom");

        btnLocateMe = findViewById(R.id.btnLocateMe);

        btnLocateMe.setOnClickListener(v -> openMapPicker());
    }

    private void openMapPicker() {
        Intent intent = new Intent(LocationActivity.this, MapPickerActivity.class);
        mapPickerLauncher.launch(intent);
    }

    private void goToHome() {
        Intent intent = new Intent(LocationActivity.this, AllergiesActivity.class);
        intent.putExtra("prenom", userPrenom);
        intent.putExtra("email", userEmail);
        startActivity(intent);
        // Do NOT call finish() here so LocationActivity stays in backstack for Previous button
    }
}
