package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.Adapter.CartAdapter;
import com.example.spoonful.Model.CartItem;
import com.example.spoonful.Model.OrderItem;
import com.example.spoonful.persistance.CartPersistant;
import com.example.spoonful.persistance.OrderPersistant;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity {

    private CartPersistant cartPersistant;
    private CartAdapter adapter;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        email = getIntent().getStringExtra("email");

        cartPersistant = new CartPersistant(this);

        RecyclerView rvCart = findViewById(R.id.rvCart);
        if (rvCart != null) {
            rvCart.setLayoutManager(new LinearLayoutManager(this));
        }

        loadCart();

        Button btnCheckout = findViewById(R.id.btnCheckout);
        if (btnCheckout != null) {
            btnCheckout.setOnClickListener(v -> {
                if (adapter == null) return;
                List<CartItem> selected = adapter.getSelectedItems();
                if (selected.isEmpty()) {
                    Toast.makeText(this, "Please select items to order", Toast.LENGTH_SHORT).show();
                    return;
                }

                List<OrderItem> orderItems = new ArrayList<>();
                for (CartItem ci : selected) {
                    if (ci.isIngredient()) {
                        String desc = ci.getMealName() + " — " + ci.getName() + " (" + ci.getFormattedQuantityText() + ")";
                        orderItems.add(new OrderItem(-1, ci.getMealId(), 1, ci.getPrice(), desc));
                    } else {
                        orderItems.add(new OrderItem(-1, ci.getMealId(), ci.getQuantity(), ci.getPrice(), ci.getName()));
                    }
                }

                OrderPersistant orderPersistant = new OrderPersistant(this);
                long orderId = orderPersistant.insertOrder(email, orderItems);

                if (orderId != -1) {
                    for (CartItem ci : selected) {
                        cartPersistant.removeFromCart(ci.getId());
                    }

                    Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_LONG).show();

                    Intent intent = new Intent(CartActivity.this, OrderHistoryActivity.class);
                    intent.putExtra("email", email);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Failed to place order. Try again.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Setup Bottom Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (bottomNav != null) {
            BottomNavHelper.setupBottomNav(this, bottomNav, R.id.nav_cart, email);
        }
    }

    private void loadCart() {
        List<CartItem> cartItems = cartPersistant.getCartItems(email);
        adapter = new CartAdapter(cartItems, email);

        RecyclerView rvCart = findViewById(R.id.rvCart);
        if (rvCart != null) {
            rvCart.setAdapter(adapter);
        }
    }
}
