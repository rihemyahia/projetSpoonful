package com.example.spoonful;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spoonful.Model.CartItem;
import com.example.spoonful.Model.OrderItem;
import com.example.spoonful.persistance.OrderPersistant;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class OrderDetailsActivity extends AppCompatActivity {
    String email;
    private LinearLayout layoutOrderDetails;
    private OrderPersistant orderPersistant;
    private int orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details);

        email = new SessionManager(this).getEmail();

        BottomNavigationView bottomNav =
                findViewById(R.id.bottomNavigation);

        if (bottomNav != null) {
            BottomNavHelper.setupBottomNav(
                    this,
                    bottomNav,
                    R.id.nav_orders,
                    email
            );
        }

        orderId = getIntent().getIntExtra("order_id", -1);

        layoutOrderDetails = findViewById(R.id.layoutOrderDetails);
        orderPersistant = new OrderPersistant(this);

        if (orderId != -1) {
            loadOrderDetails();
        } else {
            addText(getString(R.string.order_details_invalid), 16, true);
        }
    }

    private void loadOrderDetails() {

        List<OrderItem> meals =
                orderPersistant.getOrderItems(orderId);

        List<CartItem> ingredients =
                orderPersistant.getOrderIngredients(orderId);

        addText(
                getString(R.string.order_details_number, orderId),
                24,
                true
        );

        addText(
                getString(R.string.order_details_meals),
                20,
                true
        );

        if (meals.isEmpty()) {

            addText(
                    getString(R.string.order_details_no_meals),
                    15,
                    false
            );

        } else {

            for (OrderItem item : meals) {

                String name = item.getMealName();

                if (name == null || name.isEmpty()) {
                    name = getString(
                            R.string.order_details_meal_fallback,
                            item.getMealId()
                    );
                }

                addText(name, 16, true);

                addText(
                        getString(
                                R.string.order_details_quantity,
                                String.valueOf(item.getQuantity())
                        ),
                        14,
                        false
                );

                addText(
                        getString(
                                R.string.order_details_unit_price,
                                item.getUnitPrice()
                        ),
                        14,
                        false
                );

                addText(
                        getString(
                                R.string.order_details_subtotal,
                                item.getSubtotal()
                        ),
                        14,
                        false
                );

                addDivider();
            }
        }

        addText(
                getString(R.string.order_details_ingredients),
                20,
                true
        );

        if (ingredients.isEmpty()) {

            addText(
                    getString(R.string.order_details_no_ingredients),
                    15,
                    false
            );

        } else {

            String currentMealName = "";

            for (CartItem ingredient : ingredients) {

                String mealName = ingredient.getMealName();

                if (mealName == null || mealName.isEmpty()) {
                    mealName = getString(
                            R.string.order_details_recipe_fallback
                    );
                }

                if (!mealName.equals(currentMealName)) {

                    currentMealName = mealName;

                    addDivider();
                    addText(currentMealName, 18, true);
                }

                addText(
                        ingredient.getIngredientName(),
                        16,
                        true
                );

                addText(
                        getString(
                                R.string.order_details_quantity,
                                ingredient.getFormattedQuantityText()
                        ),
                        14,
                        false
                );

                addText(
                        getString(
                                R.string.order_details_price,
                                ingredient.getPrice()
                        ),
                        14,
                        false
                );
            }
        }
    }

    private void addText(String value, int size, boolean bold) {

        TextView textView = new TextView(this);

        textView.setText(value);
        textView.setTextSize(size);
        textView.setTextColor(
                getResources().getColor(R.color.sh_ink)
        );

        if (bold) {
            textView.setTypeface(
                    null,
                    Typeface.BOLD
            );
        }

        textView.setPadding(8, 10, 8, 10);

        layoutOrderDetails.addView(textView);
    }

    private void addDivider() {

        View divider = new View(this);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1
                );

        params.setMargins(0, 8, 0, 8);

        divider.setLayoutParams(params);
        divider.setBackgroundColor(
                getResources().getColor(R.color.sh_divider)
        );

        layoutOrderDetails.addView(divider);
    }
}
