
package com.example.spoonful;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.spoonful.Model.Meal;
import com.example.spoonful.Model.Order;
import com.example.spoonful.Model.OrderItem;
import com.example.spoonful.Model.CartItem;
import com.example.spoonful.persistance.MealPersistant;
import com.example.spoonful.persistance.OrderPersistant;
import com.example.spoonful.persistance.UserPersistant;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;
import java.util.Locale;
import java.util.HashSet;
import java.util.Set;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ProgressActivity extends AppCompatActivity {

    private TextView tvWeightValue;
    private TextView tvFatMass;
    private TextView tvCaloriesValue;
    private TextView tvCaloriesTarget;
    private TextView tvFatPercent;
    private TextView tvProteinPercent;
    private TextView tvCarbPercent;
    private TextView tvFatDetails;
    private TextView tvProteinDetails;
    private TextView tvCarbDetails;

    private LinearProgressIndicator progressFat;
    private LinearProgressIndicator progressProtein;
    private LinearProgressIndicator progressCarb;

    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        email = getIntent().getStringExtra("email");

        if (email == null || email.isEmpty()) {
            email = new SessionManager(this).getEmail();
        }

        tvWeightValue = findViewById(R.id.tvWeightValue);
        tvFatMass = findViewById(R.id.tvFatMass);

        tvCaloriesValue = findViewById(R.id.tvCaloriesValue);
        tvCaloriesTarget = findViewById(R.id.tvCaloriesTarget);
        tvFatPercent = findViewById(R.id.tvFatPercent);
        tvProteinPercent = findViewById(R.id.tvProteinPercent);
        tvCarbPercent = findViewById(R.id.tvCarbPercent);
        tvFatDetails = findViewById(R.id.tvFatDetails);
        tvProteinDetails = findViewById(R.id.tvProteinDetails);
        tvCarbDetails = findViewById(R.id.tvCarbDetails);

        progressFat = findViewById(R.id.progressFat);
        progressProtein = findViewById(R.id.progressProtein);
        progressCarb = findViewById(R.id.progressCarb);

        MaterialButton btnTrackWeight = findViewById(R.id.btnTrackWeight);

        loadWeightData();
        calculateDynamicProgress();

        btnTrackWeight.setOnClickListener(v -> showTrackWeightDialog());

        BottomNavigationView nav = findViewById(R.id.bottomNav);

        if (nav == null) {
            nav = findViewById(R.id.bottomNavigation);
        }

        BottomNavHelper.setupBottomNav(
                this,
                nav,
                R.id.nav_profile,
                email
        );
    }

    private void calculateDynamicProgress() {

        OrderPersistant orderPersistant = new OrderPersistant(this);
        MealPersistant mealPersistant = new MealPersistant(this);

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        List<Order> orders = orderPersistant.getOrdersForUserOnDate(email, today);

        int totalCalories = 0;
        int sumFat = 0;
        int sumProtein = 0;
        int sumCarb = 0;

        if (orders != null && !orders.isEmpty()) {

            for (Order order : orders) {

                Set<Integer> countedIngredientMeals = new HashSet<>();

                List<OrderItem> items =
                        orderPersistant.getOrderItems(order.getId());

                if (items != null) {

                    for (OrderItem item : items) {

                        Meal meal = mealPersistant.getMealById(item.getMealId());

                        if (meal != null) {

                            int quantity = item.getQuantity() > 0
                                    ? item.getQuantity() : 1;

                            totalCalories += meal.getCalories() * quantity;
                            sumFat += meal.getFatPercent() * quantity;
                            sumProtein += meal.getProteinPercent() * quantity;
                            sumCarb += meal.getCarbPercent() * quantity;

                        }
                    }
                }

                // Ingredient rows are separate per recipe ingredient. Count the
                // linked meal once per order, rather than once for every ingredient.
                List<CartItem> ingredients = orderPersistant.getOrderIngredients(order.getId());
                if (ingredients != null) {
                    for (CartItem ingredient : ingredients) {
                        int mealId = ingredient.getMealId();
                        if (mealId <= 0 || !countedIngredientMeals.add(mealId)) continue;

                        Meal meal = mealPersistant.getMealById(mealId);
                        if (meal != null) {
                            totalCalories += meal.getCalories();
                            sumFat += meal.getFatPercent();
                            sumProtein += meal.getProteinPercent();
                            sumCarb += meal.getCarbPercent();
                        }
                    }
                }
            }
        }

        double[] targets = calculateTargets();
        tvCaloriesValue.setText(String.format(Locale.getDefault(), "%,d", totalCalories));
        if (targets == null) {
            tvCaloriesTarget.setText(R.string.progress_target_unavailable);
            setMacroDisplay(tvFatPercent, tvFatDetails, progressFat, sumFat, 0);
            setMacroDisplay(tvProteinPercent, tvProteinDetails, progressProtein, sumProtein, 0);
            setMacroDisplay(tvCarbPercent, tvCarbDetails, progressCarb, sumCarb, 0);
        } else {
            int calorieTarget = (int) Math.round(targets[0]);
            String goal = getWeightGoal(usersGoals());
            tvCaloriesTarget.setText(getString(R.string.progress_calories_goal_line,
                    displayGoal(goal), calorieTarget, totalCalories, percentage(totalCalories, calorieTarget)));
            setMacroDisplay(tvFatPercent, tvFatDetails, progressFat, sumFat, (int) Math.round(targets[1]));
            setMacroDisplay(tvProteinPercent, tvProteinDetails, progressProtein, sumProtein, (int) Math.round(targets[2]));
            setMacroDisplay(tvCarbPercent, tvCarbDetails, progressCarb, sumCarb, (int) Math.round(targets[3]));
        }
    }

    private double[] calculateTargets() {
        UserPersistant users = new UserPersistant(this);
        try {
            int age = Integer.parseInt(users.getNutritionSetting(email, "nutrition_age"));
            double height = Double.parseDouble(users.getNutritionSetting(email, "nutrition_height_cm"));
            String savedWeight = getSharedPreferences("SpoonfulProgress", Context.MODE_PRIVATE)
                    .getString("weight_" + email, null);
            if (savedWeight != null) savedWeight = savedWeight.replaceAll("(?i)\\s*kg\\s*", "").trim();
            double weight = Double.parseDouble(savedWeight == null
                    ? users.getNutritionSetting(email, "nutrition_weight_kg") : savedWeight);
            String sex = users.getNutritionSetting(email, "nutrition_sex");
            String activity = users.getNutritionSetting(email, "nutrition_activity");
            String goals = users.getUserGoals(email);
            String weightGoal = getWeightGoal(goals);
            if (age < 18 || height <= 0 || weight <= 0 || sex == null || activity == null || weightGoal == null) return null;
            double multiplier;
            switch (activity) {
                case "sedentary": multiplier = 1.2; break;
                case "light": multiplier = 1.375; break;
                case "moderate": multiplier = 1.55; break;
                case "high": multiplier = 1.725; break;
                case "very_high": multiplier = 1.9; break;
                default: return null;
            }
            double bmr = 10 * weight + 6.25 * height - 5 * age + ("male".equals(sex) ? 5 : "female".equals(sex) ? -161 : 0);
            if (!"male".equals(sex) && !"female".equals(sex)) return null;
            double calories = bmr * multiplier;
            if ("Lose weight".equals(weightGoal)) calories *= 0.85;
            else if ("Gain muscle".equals(weightGoal)) calories *= 1.10;
            double protein = 1.6 * weight;
            double fat = calories * 0.25 / 9.0;
            double carbs = Math.max(0, (calories - protein * 4 - fat * 9) / 4.0);
            return new double[]{calories, fat, protein, carbs};
        } catch (Exception ignored) {
            return null;
        }
    }

    private String usersGoals() {
        return new UserPersistant(this).getUserGoals(email);
    }

    private String getWeightGoal(String goals) {
        if (goals == null) return null;
        String selected = null;
        for (String value : goals.split(",")) {
            String goal = value.trim();
            if ("Lose weight".equals(goal) || "Maintain".equals(goal) || "Gain muscle".equals(goal)) {
                if (selected != null) return null;
                selected = goal;
            }
        }
        return selected;
    }

    private String displayGoal(String goal) {
        if ("Lose weight".equals(goal)) return getString(R.string.goals_lose_weight);
        if ("Gain muscle".equals(goal)) return getString(R.string.goals_gain_muscle);
        return getString(R.string.goals_maintain);
    }

    private int percentage(int consumed, int target) {
        return target > 0 ? (int) Math.round(consumed * 100.0 / target) : 0;
    }

    private void setMacroDisplay(TextView label, TextView details,
                                 LinearProgressIndicator indicator, int consumed, int target) {
        if (target <= 0) {
            label.setText("—");
            details.setText(getString(R.string.progress_macro_no_target, consumed));
            indicator.setProgressCompat(0, false);
        } else {
            int percent = percentage(consumed, target);
            label.setText(percent + "%");
            details.setText(getString(R.string.progress_macro_compact, consumed, target));
            indicator.setProgressCompat(Math.min(percent, 100), true);
        }
    }

    private void loadWeightData() {

        SharedPreferences prefs = getSharedPreferences(
                "SpoonfulProgress",
                Context.MODE_PRIVATE
        );

        String weight = prefs.getString("weight_" + email, null);
        String fat = prefs.getString("fat_" + email, "");

        tvWeightValue.setText(weight == null ? "—" : weight);
        tvFatMass.setText(fat);
    }

    private void showTrackWeightDialog() {

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(24), dp(12), dp(24), 0);

        TextInputLayout field = new TextInputLayout(this);
        field.setHint(getString(R.string.progress_weight_input_hint));
        field.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        field.setBoxCornerRadii(dp(12), dp(12), dp(12), dp(12));
        field.setSuffixText("kg");

        TextInputEditText input = new TextInputEditText(field.getContext());
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
                | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setSingleLine(true);
        field.addView(input, new TextInputLayout.LayoutParams(
                TextInputLayout.LayoutParams.MATCH_PARENT,
                TextInputLayout.LayoutParams.WRAP_CONTENT));
        form.addView(field, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.progress_track_weight_title)
                .setView(form)
                .setPositiveButton("Save", (dialog, which) -> {

                    String newWeight = input.getText().toString().trim();

                    if (!newWeight.isEmpty()) {
                        String numericWeight = newWeight.replaceAll("(?i)\\s*kg\\s*", "").trim();
                        try {
                            if (Double.parseDouble(numericWeight) <= 0) throw new NumberFormatException();
                        } catch (NumberFormatException ex) {
                            Toast.makeText(this, R.string.progress_invalid_weight, Toast.LENGTH_SHORT).show();
                            return;
                        }
                        newWeight = numericWeight + " Kg";

                        SharedPreferences prefs = getSharedPreferences(
                                "SpoonfulProgress",
                                Context.MODE_PRIVATE
                        );

                        prefs.edit()
                                .putString("weight_" + email, newWeight)
                                .apply();

                        new UserPersistant(this).saveNutritionWeight(email, numericWeight);

                        tvWeightValue.setText(newWeight);

                        Toast.makeText(this, R.string.progress_weight_saved, Toast.LENGTH_SHORT).show();
                        calculateDynamicProgress();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
