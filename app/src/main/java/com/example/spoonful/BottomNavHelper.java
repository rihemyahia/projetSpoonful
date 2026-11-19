package com.example.spoonful;

import android.app.Activity;
import android.content.Intent;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BottomNavHelper {

    public static void setupBottomNav(Activity activity, BottomNavigationView nav, int currentItemId, String email) {
        if (nav == null) return;

        nav.setSelectedItemId(currentItemId);

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == currentItemId) {
                return true; // Already on this screen
            }

            if (id == R.id.nav_home) {
                Intent intent = new Intent(activity, HomeActivity.class);
                intent.putExtra("email", email);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
                if (!(activity instanceof HomeActivity)) {
                    activity.finish();
                }
                return true;
            } else if (id == R.id.nav_cart) {
                Intent intent = new Intent(activity, CartActivity.class);
                intent.putExtra("email", email);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
                if (!(activity instanceof CartActivity)) {
                    activity.finish();
                }
                return true;
            } else if (id == R.id.nav_search) {
                Intent intent = new Intent(activity, RecipeActivity.class);
                intent.putExtra("email", email);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
                if (!(activity instanceof CartActivity)) {
                    activity.finish();
                }

                Toast.makeText(activity, "Search clicked", Toast.LENGTH_SHORT).show();
                return true;
            } else if (id == R.id.nav_profile) {
                if (activity instanceof HomeActivity) {
                    // Trigger logout dialog in HomeActivity
                    // Or launch profile screen
                }
                Toast.makeText(activity, "Profile clicked", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });
    }
}
