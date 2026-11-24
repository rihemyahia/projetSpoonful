package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.Adapter.MealAdapter;
import com.example.spoonful.Model.Meal;
import com.example.spoonful.persistance.MealPersistant;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.DateFormatSymbols;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        buildDayStrip();
        loadMeals();

        String email = getIntent().getStringExtra("email");
        if (email == null || email.isEmpty()) {
            email = new SessionManager(this).getEmail();
        }

        final String userEmail = email;
        findViewById(R.id.btnEditDelivery).setOnClickListener(v ->
                startActivity(new Intent(this, LocationActivity.class)
                        .putExtra("prenom", getIntent().getStringExtra("prenom"))
                        .putExtra("email", userEmail)));

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        if (nav == null) {
            nav = findViewById(R.id.bottomNavigation);
        }
        BottomNavHelper.setupBottomNav(this, nav, R.id.nav_home, userEmail);
    }

    private void loadMeals() {
        MealPersistant mp = new MealPersistant(this);
        mp.insertSampleMealsIfEmpty();
        List<Meal> meals = mp.getAllMeals();

        List<String> warnings = new ArrayList<>();
        for (Meal m : meals) warnings.add(mp.getMealConflictWarning(m));

        RecyclerView rv = findViewById(R.id.rvMeals);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        String email = getIntent().getStringExtra("email");
        rv.setAdapter(new MealAdapter(meals, warnings, email));    }

    private void buildDayStrip() {
        LinearLayout strip = findViewById(R.id.dayStrip);
        String[] days = new DateFormatSymbols(Locale.ENGLISH).getShortWeekdays(); // index 1 = Sunday
        int today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);

        for (int d = Calendar.SUNDAY; d <= Calendar.SATURDAY; d++) {
            TextView tv = new TextView(this);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            tv.setGravity(Gravity.CENTER);
            tv.setText(days[d].toUpperCase(Locale.ENGLISH));
            tv.setTextSize(11);
            tv.setPadding(0, 0, 0, dp(10));
            tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD_ITALIC);
            boolean selected = d == today;
            tv.setTextColor(ContextCompat.getColor(this,
                    selected ? android.R.color.white : R.color.sh_ink_soft));            if (selected) tv.setBackgroundResource(R.drawable.bg_day_selected);
            strip.addView(tv);
        }
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Log out?")
                .setPositiveButton("Log out", (d, w) -> {
                    Intent i = new Intent(this, LoginActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
}