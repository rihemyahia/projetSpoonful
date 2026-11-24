
package com.example.spoonful;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spoonful.Model.CartItem;
import com.example.spoonful.Model.OrderItem;
import com.example.spoonful.persistance.OrderPersistant;

import java.util.List;
import java.util.Locale;

public class OrderDetailsActivity extends AppCompatActivity {

    private LinearLayout layoutOrderDetails;
    private OrderPersistant orderPersistant;
    private int orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details);

        orderId = getIntent().getIntExtra("order_id", -1);

        layoutOrderDetails = findViewById(R.id.layoutOrderDetails);
        orderPersistant = new OrderPersistant(this);

        if (orderId != -1) {
            loadOrderDetails();
        } else {
            addText("Invalid order.", 16, true);
        }
    }

    private void loadOrderDetails() {

        List<OrderItem> meals =
                orderPersistant.getOrderItems(orderId);

        List<CartItem> ingredients =
                orderPersistant.getOrderIngredients(orderId);

        addText("Order #" + orderId, 24, true);

        addText("Meals", 20, true);

        if (meals.isEmpty()) {
            addText("No meals in this order.", 15, false);
        } else {
            for (OrderItem item : meals) {

                String name = item.getMealName();

                if (name == null || name.isEmpty()) {
                    name = "Meal #" + item.getMealId();
                }

                addText(name, 16, true);

                addText(
                        "Quantity: " + item.getQuantity(),
                        14,
                        false
                );

                addText(
                        String.format(
                                Locale.getDefault(),
                                "Unit price: %.2f DT",
                                item.getUnitPrice()
                        ),
                        14,
                        false
                );

                addText(
                        String.format(
                                Locale.getDefault(),
                                "Subtotal: %.2f DT",
                                item.getSubtotal()
                        ),
                        14,
                        false
                );

                addDivider();
            }
        }

        addText("Recipe Ingredients", 20, true);

        if (ingredients.isEmpty()) {
            addText("No recipe ingredients in this order.", 15, false);
        } else {

            String currentMealName = "";

            for (CartItem ingredient : ingredients) {

                String mealName = ingredient.getMealName();

                if (mealName == null) {
                    mealName = "Recipe";
                }

                if (!mealName.equals(currentMealName)) {
                    currentMealName = mealName;
                    addDivider();
                    addText(currentMealName, 18, true);
                }

                addText(ingredient.getIngredientName(), 16, true);
                addText(
                        "Quantity: " + ingredient.getFormattedQuantityText(),
                        14,
                        false
                );

                addText(
                        String.format(
                                Locale.getDefault(),
                                "Price: %.2f DT",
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
                getResources().getColor(android.R.color.black)
        );

        if (bold) {
            textView.setTypeface(null, android.graphics.Typeface.BOLD);
        }

        textView.setPadding(8, 10, 8, 10);

        layoutOrderDetails.addView(textView);
    }

    private void addDivider() {

        android.view.View divider = new android.view.View(this);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1
                );

        params.setMargins(0, 8, 0, 8);

        divider.setLayoutParams(params);
        divider.setBackgroundColor(0xFFCCCCCC);

        layoutOrderDetails.addView(divider);
    }
}
