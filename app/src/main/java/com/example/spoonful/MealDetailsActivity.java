
package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class MealDetailsActivity extends AppCompatActivity {

    private int quantity = 1;
    private double price;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_details);

        String name = getIntent().getStringExtra("meal_name");
        String imageName = getIntent().getStringExtra("meal_image");
        String ingredients = getIntent().getStringExtra("meal_ingredients");
        String diet = getIntent().getStringExtra("meal_diet");
        String warning = getIntent().getStringExtra("meal_warning");

        price = getIntent().getDoubleExtra("meal_price", 0);
        double rating = getIntent().getDoubleExtra("meal_rating", 0);

        TextView tvName = findViewById(R.id.tvDetailName);
        TextView tvDiet = findViewById(R.id.tvDetailDiet);
        TextView tvPrice = findViewById(R.id.tvDetailPrice);
        TextView tvRating = findViewById(R.id.tvDetailRating);
        TextView tvWarning = findViewById(R.id.tvDetailWarning);
        TextView tvQuantity = findViewById(R.id.tvQuantity);

        ImageView imgMeal = findViewById(R.id.imgDetailMeal);
        LinearLayout layoutIngredients = findViewById(R.id.layoutIngredients);

        tvName.setText(name);
        tvDiet.setText(diet);
        tvRating.setText("★ " + rating);

        int imageRes = getResources().getIdentifier(
                imageName, "drawable", getPackageName());

        if (imageRes == 0) {
            imageRes = R.drawable.ic_logo;
        }

        imgMeal.setImageResource(imageRes);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        BottomNavHelper.setupBottomNav(this, bottomNav, R.id.nav_home, getIntent().getStringExtra("email"));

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

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnFavorite).setOnClickListener(v ->
                Toast.makeText(this, "Favorite clicked", Toast.LENGTH_SHORT).show());
    }

    private void updateQuantity(TextView tvQuantity, TextView tvPrice) {
        tvQuantity.setText(String.valueOf(quantity));
        tvPrice.setText(String.format("%.2f dt", price * quantity));
    }
}
