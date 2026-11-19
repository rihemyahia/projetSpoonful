
package com.example.spoonful;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.Adapter.RecipeAdapter;
import com.example.spoonful.Model.Meal;
import com.example.spoonful.persistance.MealPersistant;

import java.util.ArrayList;
import java.util.List;

public class RecipeActivity extends AppCompatActivity {

    private RecyclerView rvRecipes;
    private MealPersistant mealPersistant;
    private RecipeAdapter recipeAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe);

        rvRecipes = findViewById(R.id.rvRecipes);

        rvRecipes.setLayoutManager(new LinearLayoutManager(this));

        mealPersistant = new MealPersistant(this);

        // Insert sample meals and recipe data if necessary
        mealPersistant.insertSampleMealsIfEmpty();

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

        recipeAdapter = new RecipeAdapter(this, recipes);
        rvRecipes.setAdapter(recipeAdapter);
    }
}
