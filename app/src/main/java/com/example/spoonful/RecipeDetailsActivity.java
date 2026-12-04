package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.Adapter.RecipeChecklistAdapter;
import com.example.spoonful.Model.Meal;
import com.example.spoonful.Model.RecipeIngredient;
import com.example.spoonful.persistance.CartPersistant;
import com.example.spoonful.persistance.RecipeIngredientPersistant;
import com.example.spoonful.persistance.RecipeRecommendationPersistant;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RecipeDetailsActivity extends AppCompatActivity {

    private ImageView ivRecipeDetailImage;
    private TextView tvRecipeDetailName;
    private TextView tvRecipeDescription;
    private TextView tvServings;
    private TextView tvInstructionsTitle;
    private TextView tvRecipeInstructions;

    private ImageButton btnBack;
    private ImageButton btnMinus;
    private ImageButton btnPlus;
    private Button btnAddToCart;

    private RecyclerView rvRecipeIngredients;

    private RecipeChecklistAdapter adapter;

    private Meal meal;
    private int originalServings;
    private int currentServings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_details);

        initializeViews();
        receiveMealData();
        displayMeal();
        loadIngredients();
        setupButtons();
    }

    private void initializeViews() {

        ivRecipeDetailImage = findViewById(R.id.ivRecipeDetailImage);
        tvRecipeDetailName = findViewById(R.id.tvRecipeDetailName);
        tvRecipeDescription = findViewById(R.id.tvRecipeDescription);
        tvServings = findViewById(R.id.tvServings);
        tvInstructionsTitle = findViewById(R.id.tvInstructionsTitle);
        tvRecipeInstructions = findViewById(R.id.tvRecipeInstructions);

        btnBack = findViewById(R.id.btnBack);
        btnMinus = findViewById(R.id.btnMinus);
        btnPlus = findViewById(R.id.btnPlus);
        btnAddToCart = findViewById(R.id.btnAddToCart);

        rvRecipeIngredients = findViewById(R.id.rvRecipeIngredients);

        rvRecipeIngredients.setLayoutManager(
                new LinearLayoutManager(this)
        );
    }

    private void receiveMealData() {

        int id = getIntent().getIntExtra("meal_id", -1);

        String name = getIntent().getStringExtra("meal_name");
        String image = getIntent().getStringExtra("meal_image");
        String ingredients = getIntent().getStringExtra("meal_ingredients");
        String diet = getIntent().getStringExtra("meal_diet");
        String instructions = getIntent().getStringExtra("meal_instructions");

        double price = getIntent().getDoubleExtra("meal_price", 0);
        double rating = getIntent().getDoubleExtra("meal_rating", 0);

        int calories = getIntent().getIntExtra("calories", 0);
        int fat = getIntent().getIntExtra("fat", 0);
        int protein = getIntent().getIntExtra("protein", 0);
        int carb = getIntent().getIntExtra("carb", 0);

        boolean forSale = getIntent().getBooleanExtra("for_sale", false);
        boolean hasRecipe = getIntent().getBooleanExtra("has_recipe", true);

        originalServings = getIntent().getIntExtra("original_servings", 1);

        if (originalServings <= 0) {
            originalServings = 1;
        }

        currentServings = originalServings;

        meal = new Meal(
                id,
                name,
                price,
                rating,
                image,
                ingredients,
                diet,
                "MONDAY",
                "",
                instructions,
                calories,
                fat,
                protein,
                carb,
                forSale,
                hasRecipe,
                originalServings
        );
    }

    private void displayMeal() {

        if (meal == null) return;

        if (tvRecipeDetailName != null) tvRecipeDetailName.setText(meal.getName());

        if (tvRecipeDescription != null) tvRecipeDescription.setText(meal.getIngredients());

        String instructions = meal.getInstructions();
        if (instructions != null && !instructions.trim().isEmpty()) {
            if (tvInstructionsTitle != null) tvInstructionsTitle.setVisibility(View.VISIBLE);
            if (tvRecipeInstructions != null) {
                tvRecipeInstructions.setText(instructions);
                tvRecipeInstructions.setVisibility(View.VISIBLE);
            }
        } else {
            if (tvInstructionsTitle != null) tvInstructionsTitle.setVisibility(View.GONE);
            if (tvRecipeInstructions != null) tvRecipeInstructions.setVisibility(View.GONE);
        }

        int imageResource = getResources().getIdentifier(
                meal.getImageName(),
                "drawable",
                getPackageName()
        );

        if (imageResource != 0 && ivRecipeDetailImage != null) {
            ivRecipeDetailImage.setImageResource(imageResource);
        }

        updateServingsText();
    }

    private void loadIngredients() {

        RecipeIngredientPersistant persistant =
                new RecipeIngredientPersistant(this);

        List<RecipeIngredient> ingredients =
                persistant.getIngredientsByMeal(meal);

        boolean fromPantry = getIntent().getBooleanExtra("from_pantry", false);
        Set<RecipeIngredient> initiallySelected = new HashSet<>();

        if (fromPantry && meal != null) {
            String email = getIntent().getStringExtra("email");
            if (email == null || email.trim().isEmpty()) {
                email = new SessionManager(this).getEmail();
            }
            if (email == null || email.trim().isEmpty()) {
                email = "global";
            }

            RecipeRecommendationPersistant recPersistant =
                    new RecipeRecommendationPersistant(this);
            List<RecipeIngredient> missingIngredients =
                    recPersistant.getMissingRecipeIngredients(meal, email);
            initiallySelected.addAll(missingIngredients);
        } else if (ingredients != null) {
            initiallySelected.addAll(ingredients);
        }

        adapter = new RecipeChecklistAdapter(
                ingredients,
                currentServings,
                initiallySelected
        );

        rvRecipeIngredients.setAdapter(adapter);
    }

    private void setupButtons() {

        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        if (btnMinus != null) {
            btnMinus.setOnClickListener(v -> {
                if (currentServings > 1) {
                    currentServings--;
                    updateServingsText();
                    if (adapter != null) adapter.updateServings(currentServings);
                }
            });
        }

        if (btnPlus != null) {
            btnPlus.setOnClickListener(v -> {
                currentServings++;
                updateServingsText();
                if (adapter != null) adapter.updateServings(currentServings);
            });
        }

        if (btnAddToCart != null) {
            btnAddToCart.setOnClickListener(v -> {
                try {
                    if (adapter == null) return;
                    List<RecipeIngredient> selected = adapter.getSelectedIngredients();

                    if (selected == null || selected.isEmpty()) {
                        Toast.makeText(this, "Please select at least one ingredient", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String email = getIntent().getStringExtra("email");
                    if (email == null || email.trim().isEmpty()) {
                        email = new SessionManager(this).getEmail();
                    }
                    if (email == null || email.trim().isEmpty()) {
                        email = "global";
                    }

                    CartPersistant cartPersistant = new CartPersistant(this);
                    int mealId = (meal != null) ? meal.getId() : 0;
                    String mealName = (meal != null && meal.getName() != null) ? meal.getName() : "Recipe";
                    String imageName = (meal != null && meal.getImageName() != null) ? meal.getImageName() : "ic_logo";

                    for (RecipeIngredient ing : selected) {
                        if (ing == null) continue;
                        double scaledQty = ing.calculateQuantity(currentServings);
                        double scaledPrice = ing.calculatePrice(currentServings);
                        String ingName = ing.getName() != null ? ing.getName() : "Ingredient";
                        String ingUnit = ing.getUnit() != null ? ing.getUnit() : "";

                        cartPersistant.addIngredientToCart(
                                email,
                                mealId,
                                mealName,
                                ingName,
                                scaledQty,
                                ingUnit,
                                scaledPrice,
                                imageName
                        );
                    }

                    final String userEmail = email;
                    new MaterialAlertDialogBuilder(this)
                            .setTitle("Ingredients Added!")
                            .setMessage(selected.size() + " ingredient(s) added to cart for " + mealName + ".")
                            .setPositiveButton("Go to Cart", (dialog, which) -> {
                                Intent intent = new Intent(this, CartActivity.class);
                                intent.putExtra("email", userEmail);
                                startActivity(intent);
                            })
                            .setNegativeButton("Continue", null)
                            .show();
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Failed to add ingredients to cart: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void updateServingsText() {
        if (tvServings != null) {
            tvServings.setText(String.valueOf(currentServings));
        }
    }
}
