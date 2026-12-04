package com.example.spoonful;

import android.app.Activity;
import android.content.Intent;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BottomNavHelper {

    public static void setupBottomNav(
            Activity activity,
            BottomNavigationView nav,
            int currentItemId,
            String email) {

        if (nav == null || activity == null) return;

        if (nav.getMenu().findItem(currentItemId) != null) {
            nav.setSelectedItemId(currentItemId);
        }

        nav.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == currentItemId) {
                return true;
            }

            navigateTo(activity, id, email);
            return true;
        });
    }

    public static void navigateTo(Activity activity, int id, String email) {
        Intent intent;

        if (id == R.id.nav_home) {
            intent = new Intent(activity, HomeActivity.class);

        } else if (id == R.id.nav_recipe) {
            intent = new Intent(activity, RecipeActivity.class);

        } else if (id == R.id.nav_progress) {
            intent = new Intent(activity, ProgressActivity.class);

        } else if (id == R.id.nav_cart) {
            intent = new Intent(activity, CartActivity.class);

        } else if (id == R.id.nav_pantry) {
            intent = new Intent(activity, PantryActivity.class);

        } else if (id == R.id.nav_orders) {
            intent = new Intent(activity, OrderHistoryActivity.class);

        } else if (id == R.id.nav_profile) {
            intent = new Intent(activity, ProfileActivity.class);

        } else {
            return;
        }

        intent.putExtra("email", email);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        activity.startActivity(intent);

        if (!(activity instanceof HomeActivity && id == R.id.nav_home)
                && !(activity instanceof RecipeActivity && id == R.id.nav_recipe)
                && !(activity instanceof ProgressActivity && id == R.id.nav_progress)
                && !(activity instanceof CartActivity && id == R.id.nav_cart)
                && !(activity instanceof PantryActivity && id == R.id.nav_pantry)
                && !(activity instanceof OrderHistoryActivity && id == R.id.nav_orders)
                && !(activity instanceof ProfileActivity && id == R.id.nav_profile)) {

            activity.finish();
        }
    }
}
