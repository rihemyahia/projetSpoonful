
package com.example.spoonful;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.Adapter.OrderAdapter;
import com.example.spoonful.Model.Order;
import com.example.spoonful.persistance.OrderPersistant;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class OrderHistoryActivity extends AppCompatActivity {

    private OrderPersistant orderPersistant;
    private String email;

    private RecyclerView rvOrderHistory;
    private TextView tvEmptyOrders;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        email = getIntent().getStringExtra("email");

        orderPersistant = new OrderPersistant(this);

        rvOrderHistory = findViewById(R.id.rvOrderHistory);
        tvEmptyOrders = findViewById(R.id.tvEmptyOrders);

        rvOrderHistory.setLayoutManager(
                new LinearLayoutManager(this)
        );

        loadOrders();

        // Setup Bottom Navigation
        BottomNavigationView bottomNav =
                findViewById(R.id.bottomNavigation);

        BottomNavHelper.setupBottomNav(
                this,
                bottomNav,
                R.id.nav_orders,
                email
        );
    }

    private void loadOrders() {

        List<Order> orders = orderPersistant.getOrderHistory(email);

        if (orders.isEmpty()) {

            rvOrderHistory.setVisibility(View.GONE);
            tvEmptyOrders.setVisibility(View.VISIBLE);

        } else {

            rvOrderHistory.setVisibility(View.VISIBLE);
            tvEmptyOrders.setVisibility(View.GONE);

            OrderAdapter adapter = new OrderAdapter(orders);
            rvOrderHistory.setAdapter(adapter);
        }
    }
}
