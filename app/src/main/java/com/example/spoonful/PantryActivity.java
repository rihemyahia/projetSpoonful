
package com.example.spoonful;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.Adapter.PantryAdapter;
import com.example.spoonful.Adapter.RecipeRecommendationAdapter;
import com.example.spoonful.Model.PantryItem;
import com.example.spoonful.Model.RecipeRecommendation;
import com.example.spoonful.persistance.PantryPersistant;
import com.example.spoonful.persistance.RecipeRecommendationPersistant;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class PantryActivity extends AppCompatActivity {

    private static final String[] PANTRY_UNITS = {
            "g", "kg", "ml", "l", "pcs",
            "tbsp", "tsp", "cloves", "cup"
    };

    private RecyclerView rvPantry;
    private RecyclerView rvReadyRecipes;
    private RecyclerView rvAlmostRecipes;

    private TextView tvEmptyPantry;
    private TextView tvReadyEmpty;
    private TextView tvAlmostEmpty;

    private PantryAdapter adapter;
    private RecipeRecommendationAdapter readyAdapter;
    private RecipeRecommendationAdapter almostAdapter;

    private PantryPersistant pantryPersistant;
    private RecipeRecommendationPersistant recommendationPersistant;

    private ArrayList<PantryItem> pantryItems;
    private ArrayList<RecipeRecommendation> readyRecipes;
    private ArrayList<RecipeRecommendation> almostRecipes;

    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantry);

        email = getIntent().getStringExtra("email");

        if (email == null || email.isEmpty()) {
            email = new SessionManager(this).getEmail();
        }

        rvPantry = findViewById(R.id.rvPantry);
        rvReadyRecipes = findViewById(R.id.rvReadyRecipes);
        rvAlmostRecipes = findViewById(R.id.rvAlmostRecipes);

        tvEmptyPantry = findViewById(R.id.tvEmptyPantry);
        tvReadyEmpty = findViewById(R.id.tvReadyEmpty);
        tvAlmostEmpty = findViewById(R.id.tvAlmostEmpty);

        MaterialButton btnAddIngredient =
                findViewById(R.id.btnAddIngredient);

        pantryPersistant = new PantryPersistant(this);
        recommendationPersistant =
                new RecipeRecommendationPersistant(this);

        pantryItems = new ArrayList<>();
        readyRecipes = new ArrayList<>();
        almostRecipes = new ArrayList<>();

        rvPantry.setLayoutManager(new LinearLayoutManager(this));
        rvReadyRecipes.setLayoutManager(new LinearLayoutManager(this));
        rvAlmostRecipes.setLayoutManager(new LinearLayoutManager(this));

        adapter = new PantryAdapter(
                pantryItems,
                this::showEditDialog,
                this::deleteIngredient
        );

        readyAdapter = new RecipeRecommendationAdapter(readyRecipes);
        almostAdapter = new RecipeRecommendationAdapter(almostRecipes);

        rvPantry.setAdapter(adapter);
        rvReadyRecipes.setAdapter(readyAdapter);
        rvAlmostRecipes.setAdapter(almostAdapter);

        btnAddIngredient.setOnClickListener(v -> showAddDialog());

        loadPantry();

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        BottomNavHelper.setupBottomNav(
                this, nav, R.id.nav_pantry, email
        );
    }

    private void loadPantry() {

        pantryItems.clear();
        pantryItems.addAll(pantryPersistant.getIngredients(email));

        adapter.notifyDataSetChanged();

        if (pantryItems.isEmpty()) {

            tvEmptyPantry.setVisibility(View.VISIBLE);
            rvPantry.setVisibility(View.GONE);

        } else {

            tvEmptyPantry.setVisibility(View.GONE);
            rvPantry.setVisibility(View.VISIBLE);
        }

        loadRecommendations();
    }

    private void loadRecommendations() {

        readyRecipes.clear();
        almostRecipes.clear();

        // No pantry ingredients: don't show recipe suggestions.
        if (pantryItems.isEmpty()) {

            rvReadyRecipes.setVisibility(View.GONE);
            rvAlmostRecipes.setVisibility(View.GONE);

            tvReadyEmpty.setVisibility(View.GONE);
            tvAlmostEmpty.setVisibility(View.GONE);

            findViewById(R.id.tvReadyTitle).setVisibility(View.GONE);
            findViewById(R.id.tvAlmostTitle).setVisibility(View.GONE);

            readyAdapter.notifyDataSetChanged();
            almostAdapter.notifyDataSetChanged();

            return;
        }

        findViewById(R.id.tvReadyTitle).setVisibility(View.VISIBLE);
        findViewById(R.id.tvAlmostTitle).setVisibility(View.VISIBLE);

        List<RecipeRecommendation> recommendations =
                recommendationPersistant.getRecommendations(email);

        for (RecipeRecommendation recommendation : recommendations) {

            if (recommendation.canCook()) {
                readyRecipes.add(recommendation);
            } else {
                almostRecipes.add(recommendation);
            }
        }

        readyAdapter.notifyDataSetChanged();
        almostAdapter.notifyDataSetChanged();

        // Ready recipes section
        if (readyRecipes.isEmpty()) {
            rvReadyRecipes.setVisibility(View.GONE);
            tvReadyEmpty.setVisibility(View.VISIBLE);
        } else {
            rvReadyRecipes.setVisibility(View.VISIBLE);
            tvReadyEmpty.setVisibility(View.GONE);
        }

        // Almost-ready recipes section
        if (almostRecipes.isEmpty()) {
            rvAlmostRecipes.setVisibility(View.GONE);
            tvAlmostEmpty.setVisibility(View.VISIBLE);
        } else {
            rvAlmostRecipes.setVisibility(View.VISIBLE);
            tvAlmostEmpty.setVisibility(View.GONE);
        }
    }

    private void showAddDialog() {

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_pantry_item, null);

        EditText etName = dialogView.findViewById(R.id.etPantryName);
        EditText etQuantity = dialogView.findViewById(R.id.etPantryQty);
        AutoCompleteTextView etUnit =
                dialogView.findViewById(R.id.etPantryUnit);

        if (etUnit != null) {
            ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_dropdown_item_1line,
                    PANTRY_UNITS
            );

            etUnit.setAdapter(unitAdapter);
            etUnit.setText(PANTRY_UNITS[0], false);
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Add ingredient")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Add", (dialog, which) -> {

                    String name = etName != null
                            ? etName.getText().toString().trim() : "";

                    String quantityText = etQuantity != null
                            ? etQuantity.getText().toString().trim() : "";

                    String unit = etUnit != null
                            ? etUnit.getText().toString().trim() : "";

                    if (name.isEmpty() || quantityText.isEmpty()
                            || unit.isEmpty()) {

                        Toast.makeText(this, "Please fill in all fields",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        double quantity = Double.parseDouble(quantityText);

                        if (quantity <= 0) {
                            Toast.makeText(this,
                                    "Quantity must be greater than zero",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        boolean inserted = pantryPersistant.addIngredient(
                                email, name, quantity, unit
                        );

                        if (inserted) {
                            loadPantry();
                        } else {
                            Toast.makeText(this, "Could not add ingredient",
                                    Toast.LENGTH_SHORT).show();
                        }

                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid quantity",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showEditDialog(PantryItem item) {

        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_pantry_item, null);

        EditText etName = dialogView.findViewById(R.id.etPantryName);
        EditText etQuantity = dialogView.findViewById(R.id.etPantryQty);
        AutoCompleteTextView etUnit =
                dialogView.findViewById(R.id.etPantryUnit);

        if (etUnit != null) {

            ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_dropdown_item_1line,
                    PANTRY_UNITS
            );

            etUnit.setAdapter(unitAdapter);

            String currentUnit = item.getUnit();

            etUnit.setText(
                    currentUnit != null && !currentUnit.trim().isEmpty()
                            ? currentUnit : PANTRY_UNITS[0],
                    false
            );
        }

        if (etName != null) {
            etName.setText(item.getIngredientName());
        }

        if (etQuantity != null) {
            etQuantity.setText(String.valueOf(item.getQuantity()));
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Edit ingredient")
                .setView(dialogView)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {

                    String name = etName != null
                            ? etName.getText().toString().trim() : "";

                    String quantityText = etQuantity != null
                            ? etQuantity.getText().toString().trim() : "";

                    String unit = etUnit != null
                            ? etUnit.getText().toString().trim() : "";

                    if (name.isEmpty() || quantityText.isEmpty()
                            || unit.isEmpty()) {

                        Toast.makeText(this, "Please fill in all fields",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        double quantity = Double.parseDouble(quantityText);

                        if (quantity <= 0) {
                            Toast.makeText(this,
                                    "Quantity must be greater than zero",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        item.setIngredientName(name);
                        item.setQuantity(quantity);
                        item.setUnit(unit);

                        boolean updated =
                                pantryPersistant.updateIngredient(email, item);

                        if (updated) {
                            loadPantry();
                        } else {
                            Toast.makeText(this, "Could not update ingredient",
                                    Toast.LENGTH_SHORT).show();
                        }

                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid quantity",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void deleteIngredient(PantryItem item) {

        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete ingredient")
                .setMessage("Remove " + item.getIngredientName()
                        + " from your pantry?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted = pantryPersistant.deleteIngredient(
                            email, item.getId()
                    );

                    if (deleted) {
                        loadPantry();
                    } else {
                        Toast.makeText(this, "Could not delete ingredient",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}
