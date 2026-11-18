package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class CartActivity extends AppCompatActivity {

    private CartPersistant cartPersistant;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        email = getIntent().getStringExtra("email");

        cartPersistant = new CartPersistant(this);

        RecyclerView rvCart = findViewById(R.id.rvCart);
        rvCart.setLayoutManager(new LinearLayoutManager(this));

        loadCart();

        // Setup Bottom Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        BottomNavHelper.setupBottomNav(this, bottomNav, R.id.nav_cart, email);
    }

    private void loadCart() {
        List<CartItem> cartItems = cartPersistant.getCartItems(email);
        CartAdapter adapter = new CartAdapter(cartItems);

        RecyclerView rvCart = findViewById(R.id.rvCart);
        rvCart.setAdapter(adapter);
    }
}
