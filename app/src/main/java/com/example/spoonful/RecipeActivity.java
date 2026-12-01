package com.example.spoonful;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.Adapter.RecipeAdapter;
import com.example.spoonful.Model.Meal;
import com.example.spoonful.persistance.MealPersistant;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class RecipeActivity extends AppCompatActivity {

    private String email;
    private RecyclerView rvRecipes;
    private MealPersistant mealPersistant;
    private RecipeAdapter recipeAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe);

        rvRecipes = findViewById(R.id.rvRecipes);
        if (rvRecipes != null) {
            rvRecipes.setLayoutManager(new LinearLayoutManager(this));
        }

        mealPersistant = new MealPersistant(this);
        mealPersistant.insertSampleMealsIfEmpty();

        email = getIntent().getStringExtra("email");
        if (email == null || email.isEmpty()) {
            email = new SessionManager(this).getEmail();
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav == null) {
            bottomNav = findViewById(R.id.bottomNavigation);
        }

        if (bottomNav != null) {
            BottomNavHelper.setupBottomNav(
                    this,
                    bottomNav,
                    R.id.nav_recipe,
                    email
            );
        }

        loadRecipes();
    }

    private void loadRecipes() {

        List<Meal> allMeals = mealPersistant.getAllMeals();
        List<Meal> recipes = new ArrayList<>();

        for (Meal meal : allMeals) {

            if (meal.hasRecipe()) {
                recipes.add(meal);
            }
        }

        if (recipes.isEmpty()) {
            Toast.makeText(
                    this,
                    "No recipes available",
                    Toast.LENGTH_SHORT
            ).show();
        }

        recipeAdapter = new RecipeAdapter(this, recipes, email);
        if (rvRecipes != null) {
            rvRecipes.setAdapter(recipeAdapter);
        }
    }
}
