package com.example.spoonful;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.core.view.GravityCompat;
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

    private List<Meal> allMeals = new ArrayList<>();
    private String currentSelectedDay = "MONDAY";
    private LinearLayout dayStrip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Calendar cal = Calendar.getInstance();
        int todayInt = cal.get(Calendar.DAY_OF_WEEK);
        currentSelectedDay = getDayNameFromCalendar(todayInt);

        loadMeals();
        buildDayStrip();

        String email = getIntent().getStringExtra("email");
        if (email == null || email.isEmpty()) {
            email = new SessionManager(this).getEmail();
        }

        final String userEmail = email;
        DrawerLayout drawer = findViewById(R.id.homeDrawer);
        findViewById(R.id.btnOpenHomeDrawer).setOnClickListener(v -> drawer.openDrawer(GravityCompat.START));
        bindDrawerItem(drawer, R.id.drawer_nav_home, R.id.nav_home, userEmail);
        bindDrawerItem(drawer, R.id.drawer_nav_recipe, R.id.nav_recipe, userEmail);
        bindDrawerItem(drawer, R.id.drawer_nav_orders, R.id.nav_orders, userEmail);
        bindDrawerItem(drawer, R.id.drawer_nav_cart, R.id.nav_cart, userEmail);
        bindDrawerItem(drawer, R.id.drawer_nav_pantry, R.id.nav_pantry, userEmail);
        bindDrawerItem(drawer, R.id.drawer_nav_progress, R.id.nav_progress, userEmail);
        bindDrawerItem(drawer, R.id.drawer_nav_profile, R.id.nav_profile, userEmail);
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

    private void bindDrawerItem(DrawerLayout drawer, int viewId, int destinationId, String email) {
        View item = findViewById(viewId);
        item.setOnClickListener(v -> {
            drawer.closeDrawer(GravityCompat.START);
            BottomNavHelper.navigateTo(this, destinationId, email);
        });
    }

    private String getDayNameFromCalendar(int calendarDayOfWeek) {
        switch (calendarDayOfWeek) {
            case Calendar.SUNDAY: return "SUNDAY";
            case Calendar.MONDAY: return "MONDAY";
            case Calendar.TUESDAY: return "TUESDAY";
            case Calendar.WEDNESDAY: return "WEDNESDAY";
            case Calendar.THURSDAY: return "THURSDAY";
            case Calendar.FRIDAY: return "FRIDAY";
            case Calendar.SATURDAY: return "SATURDAY";
            default: return "MONDAY";
        }
    }

    private void loadMeals() {
        MealPersistant mp = new MealPersistant(this);
        mp.insertSampleMealsIfEmpty();
        allMeals = mp.getAllMeals();
        displayMealsForDay(currentSelectedDay);
    }

    private void displayMealsForDay(String dayName) {
        currentSelectedDay = dayName;
        List<Meal> filtered = new ArrayList<>();
        for (Meal m : allMeals) {
            if (m.getDayOfWeek() != null && m.getDayOfWeek().equalsIgnoreCase(dayName)) {
                filtered.add(m);
            }
        }
        // Fallback if no meals found for specific day
        if (filtered.isEmpty()) {
            filtered = allMeals;
        }

        MealPersistant mp = new MealPersistant(this);
        List<String> warnings = new ArrayList<>();
        for (Meal m : filtered) warnings.add(mp.getMealConflictWarning(m));

        RecyclerView rv = findViewById(R.id.rvMeals);
        rv.setLayoutManager(new GridLayoutManager(this, 2));
        String email = getIntent().getStringExtra("email");
        if (email == null || email.isEmpty()) {
            email = new SessionManager(this).getEmail();
        }
        rv.setAdapter(new MealAdapter(filtered, warnings, email));

        updateDayStripSelection();
    }

    private void buildDayStrip() {
        dayStrip = findViewById(R.id.dayStrip);
        updateDayStripSelection();
    }

    private void updateDayStripSelection() {
        if (dayStrip == null) return;
        dayStrip.removeAllViews();
        String[] days = new DateFormatSymbols(Locale.ENGLISH).getShortWeekdays(); // index 1 = Sunday

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        Calendar now = Calendar.getInstance();
        if (calendar.after(now)) {
            calendar.add(Calendar.DAY_OF_MONTH, -7);
        }

        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        for (int i = 0; i < 7; i++) {
            final Calendar dayCal = (Calendar) calendar.clone();
            dayCal.set(Calendar.HOUR_OF_DAY, 0);
            dayCal.set(Calendar.MINUTE, 0);
            dayCal.set(Calendar.SECOND, 0);
            dayCal.set(Calendar.MILLISECOND, 0);

            int dayOfWeekInt = dayCal.get(Calendar.DAY_OF_WEEK);
            final String dayName = getDayNameFromCalendar(dayOfWeekInt);
            int dayNum = dayCal.get(Calendar.DAY_OF_MONTH);

            boolean isPast = dayCal.before(today);
            boolean selected = dayName.equalsIgnoreCase(currentSelectedDay);

            TextView tv = new TextView(this);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            tv.setGravity(Gravity.CENTER);
            tv.setText(days[dayOfWeekInt].toUpperCase(Locale.ENGLISH) + "\n" + dayNum);
            tv.setTextSize(11);
            tv.setPadding(0, dp(4), 0, dp(8));
            tv.setTypeface(tv.getTypeface(), Typeface.BOLD);

            if (selected) {
                tv.setTextColor(ContextCompat.getColor(this, android.R.color.white));
                tv.setBackgroundResource(R.drawable.bg_day_selected);
//            } else if (isPast) {
                tv.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
                tv.setAlpha(0.4f);
            } else {
                tv.setTextColor(ContextCompat.getColor(this, R.color.sh_ink_soft));
            }

            tv.setOnClickListener(v -> {
                if (isPast) {
                    Toast.makeText(this, R.string.toast_past_date, Toast.LENGTH_SHORT).show();
                    return;
                }
                displayMealsForDay(dayName);
            });

            dayStrip.addView(tv);
            calendar.add(Calendar.DAY_OF_MONTH, 1);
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
