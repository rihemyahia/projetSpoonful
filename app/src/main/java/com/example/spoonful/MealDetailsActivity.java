
package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.Adapter.RecipeIngredientAdapter;
import com.example.spoonful.Model.Meal;
import com.example.spoonful.Model.RecipeIngredient;
import com.example.spoonful.persistance.CartPersistant;
import com.example.spoonful.persistance.RecipeIngredientPersistant;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class MealDetailsActivity extends AppCompatActivity {

    private int quantity = 1;
    private double price;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_details);

        // Get meal information
        String name = getIntent().getStringExtra("meal_name");
        String imageName = getIntent().getStringExtra("meal_image");
        String ingredients = getIntent().getStringExtra("meal_ingredients");
        String diet = getIntent().getStringExtra("meal_diet");
        String warning = getIntent().getStringExtra("meal_warning");
        int mealId = getIntent().getIntExtra("meal_id", 0);

        int calories = getIntent().getIntExtra("meal_calories", 1284);
        int fat = getIntent().getIntExtra("meal_fat", 29);
        int protein = getIntent().getIntExtra("meal_protein", 65);
        int carb = getIntent().getIntExtra("meal_carb", 85);

        price = getIntent().getDoubleExtra("meal_price", 0);
        double rating = getIntent().getDoubleExtra("meal_rating", 0);

        // Get sale and recipe information
        boolean forSale = getIntent().getBooleanExtra("for_sale", true);
        boolean hasRecipe = getIntent().getBooleanExtra("has_recipe", false);
        int originalServings = getIntent().getIntExtra("original_servings", 2);

        if (originalServings < 1) {
            originalServings = 2;
        }

        // Find views
        TextView tvName = findViewById(R.id.tvDetailName);
        TextView tvDiet = findViewById(R.id.tvDetailDiet);
        TextView tvPrice = findViewById(R.id.tvDetailPrice);
        TextView tvRating = findViewById(R.id.tvDetailRating);
        TextView tvWarning = findViewById(R.id.tvDetailWarning);
        TextView tvQuantity = findViewById(R.id.tvQuantity);
        TextView tvCalories = findViewById(R.id.tvCalories);
        TextView tvMacros = findViewById(R.id.tvMacros);

        ImageView imgMeal = findViewById(R.id.imgDetailMeal);
        LinearLayout layoutIngredients = findViewById(R.id.layoutIngredients);

        // Recipe calculator views
        LinearLayout layoutRecipeSection = findViewById(R.id.layoutRecipeSection);
        LinearLayout layoutCartActions = findViewById(R.id.layoutCartActions);

        TextView tvOriginalServings = findViewById(R.id.tvOriginalServings);
        TextView tvRecipeServings = findViewById(R.id.tvRecipeServings);

        Button btnRecipeMinus = findViewById(R.id.btnRecipeMinus);
        Button btnRecipePlus = findViewById(R.id.btnRecipePlus);

        RecyclerView recyclerRecipeIngredients =
                findViewById(R.id.recyclerRecipeIngredients);

        // Display meal information
        tvName.setText(name);
        tvDiet.setText(diet);
        tvRating.setText("★ " + rating);

        if (tvCalories != null) {
            tvCalories.setText("🔥 " + calories);
        }

        if (tvMacros != null) {
            tvMacros.setText(
                    fat + "% Fat  •  " +
                            protein + "% Pro  •  " +
                            carb + "% Carb"
            );
        }

        // Display meal image
        int imageRes = getResources().getIdentifier(
                imageName,
                "drawable",
                getPackageName()
        );

        if (imageRes == 0) {
            imageRes = R.drawable.ic_logo;
        }

        imgMeal.setImageResource(imageRes);

        // Bottom navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);

        BottomNavHelper.setupBottomNav(
                this,
                bottomNav,
                R.id.nav_home,
                getIntent().getStringExtra("email")
        );

        // Tap the meal image to open it full-screen
        final int selectedImage = imageRes;

        imgMeal.setOnClickListener(v -> {
            Intent intent = new Intent(this, FullScreenImageActivity.class);
            intent.putExtra("image_resource", selectedImage);
            startActivity(intent);
        });

        // Display ingredients
        if (ingredients != null && !ingredients.isEmpty()) {

            String[] items = ingredients.split(",");

            for (String ingredient : items) {

                TextView tv = new TextView(this);
                tv.setText(ingredient.trim());
                tv.setTextSize(15);
                tv.setTextColor(0xFF222222);
                tv.setPadding(0, 6, 0, 6);

                layoutIngredients.addView(tv);
            }
        }

        // Allergy warning
        if (warning != null && !warning.isEmpty()) {

            tvWarning.setText("⚠ " + warning);
            tvWarning.setVisibility(View.VISIBLE);

        } else {

            tvWarning.setVisibility(View.GONE);
        }

        // Show or hide cart section
        layoutCartActions.setVisibility(
                forSale ? View.VISIBLE : View.GONE
        );

        // Show or hide recipe calculator
        layoutRecipeSection.setVisibility(
                hasRecipe ? View.VISIBLE : View.GONE
        );

        // Display original recipe servings
        tvOriginalServings.setText("Serves " + originalServings);

        tvOriginalServings.setVisibility(
                hasRecipe ? View.VISIBLE : View.GONE
        );

        // ------------------------------------
        // RECIPE CALCULATOR
        // ------------------------------------

        if (hasRecipe) {

            // Create a Meal object using the information received from Intent
            Meal meal = new Meal(
                    mealId,
                    name,
                    price,
                    rating,
                    imageName,
                    ingredients,
                    diet,
                    calories,
                    fat,
                    protein,
                    carb,
                    forSale,
                    hasRecipe,
                    originalServings
            );

            // Retrieve recipe ingredients from SQLite
            RecipeIngredientPersistant recipePersistant =
                    new RecipeIngredientPersistant(this);

            List<RecipeIngredient> recipeIngredients =
                    recipePersistant.getIngredientsByMeal(meal);

            // Configure RecyclerView
            recyclerRecipeIngredients.setLayoutManager(
                    new LinearLayoutManager(this)
            );

            RecipeIngredientAdapter recipeAdapter =
                    new RecipeIngredientAdapter(
                            recipeIngredients,
                            originalServings
                    );

            recyclerRecipeIngredients.setAdapter(recipeAdapter);

            // Current number of people
            final int[] servings = {originalServings};

            tvRecipeServings.setText(String.valueOf(servings[0]));

            // Decrease number of people
            btnRecipeMinus.setOnClickListener(v -> {

                if (servings[0] > 1) {

                    servings[0]--;

                    tvRecipeServings.setText(
                            String.valueOf(servings[0])
                    );

                    recipeAdapter.updateServings(servings[0]);
                }
            });

            // Increase number of people
            btnRecipePlus.setOnClickListener(v -> {

                servings[0]++;

                tvRecipeServings.setText(
                        String.valueOf(servings[0])
                );

                recipeAdapter.updateServings(servings[0]);
            });
        }

        // ------------------------------------
        // SHOPPING CART
        // ------------------------------------

        Button btnMinus = findViewById(R.id.btnMinus);
        Button btnPlus = findViewById(R.id.btnPlus);
        Button btnAdd = findViewById(R.id.btnAdd);

        updateQuantity(tvQuantity, tvPrice);

        btnMinus.setOnClickListener(v -> {

            if (quantity > 1) {

                quantity--;

                updateQuantity(tvQuantity, tvPrice);
            }
        });

        btnPlus.setOnClickListener(v -> {

            quantity++;

            updateQuantity(tvQuantity, tvPrice);
        });

        btnAdd.setOnClickListener(v -> {

            String email = getIntent().getStringExtra("email");

            CartPersistant cartPersistant = new CartPersistant(this);

            cartPersistant.addToCart(
                    email,
                    mealId,
                    name,
                    price,
                    imageName,
                    quantity
            );

            new MaterialAlertDialogBuilder(this)
                    .setTitle("Meal added to cart!")
                    .setMessage("Your meal has been added successfully.")
                    .setPositiveButton("Go to Cart", (dialog, which) -> {

                        Intent intent = new Intent(this, CartActivity.class);
                        intent.putExtra("email", email);
                        startActivity(intent);

                    })
                    .setNegativeButton("Continue Shopping", (dialog, which) -> {
                        finish();
                    })
                    .show();
        });

        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Favorite button
        findViewById(R.id.btnFavorite).setOnClickListener(v ->
                Toast.makeText(
                        this,
                        "Favorite clicked",
                        Toast.LENGTH_SHORT
                ).show()
        );
    }

    // Update shopping quantity and total price
    private void updateQuantity(TextView tvQuantity, TextView tvPrice) {

        tvQuantity.setText(String.valueOf(quantity));

        tvPrice.setText(
                String.format("%.2f dt", price * quantity)
        );
    }
}
