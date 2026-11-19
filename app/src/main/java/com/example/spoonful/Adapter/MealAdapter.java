package com.example.spoonful.Adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.MealDetailsActivity;
import com.example.spoonful.Model.Meal;
import com.example.spoonful.R;

import java.util.List;

public class MealAdapter extends RecyclerView.Adapter<MealAdapter.VH> {

    private final List<Meal> meals;
    private final List<String> warnings; // same order as meals, null = safe
    private String email;

    public MealAdapter(List<Meal> meals, List<String> warnings) {
        this.meals = meals;
        this.warnings = warnings;
    }

    public MealAdapter(List<Meal> meals, List<String> warnings, String email) {
        this.meals = meals;
        this.warnings = warnings;
        this.email = email;
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView img;
        final TextView name, price, rating, warning;

        VH(View v) {
            super(v);
            img = v.findViewById(R.id.imgMeal);
            name = v.findViewById(R.id.tvName);
            price = v.findViewById(R.id.tvPrice);
            rating = v.findViewById(R.id.tvRating);
            warning = v.findViewById(R.id.tvWarning);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_meal, parent, false));
    }

    @SuppressLint("DiscouragedApi") // image names come from the database
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Context ctx = h.itemView.getContext();
        Meal meal = meals.get(position);

        h.name.setText(meal.getName());
        h.price.setText(ctx.getString(R.string.meal_price, meal.getPrice()));
        h.rating.setText(ctx.getString(R.string.meal_rating, meal.getRating()));

        int resId = ctx.getResources().getIdentifier(
                meal.getImageName(), "drawable", ctx.getPackageName());

        h.img.setImageResource(resId != 0 ? resId : R.drawable.ic_logo);

        String warning = warnings.get(position);

        if (warning != null) {
            h.warning.setText(ctx.getString(R.string.meal_warning, warning));
            h.warning.setVisibility(View.VISIBLE);
        } else {
            h.warning.setVisibility(View.GONE);
        }

        // Open the details page when the meal card is clicked
        h.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(ctx, MealDetailsActivity.class);
            intent.putExtra("email", email);
            intent.putExtra("meal_id", meal.getId());
            intent.putExtra("meal_name", meal.getName());
            intent.putExtra("meal_price", meal.getPrice());
            intent.putExtra("meal_rating", meal.getRating());
            intent.putExtra("meal_image", meal.getImageName());
            intent.putExtra("meal_ingredients", meal.getIngredients());
            intent.putExtra("meal_diet", meal.getDietType());
            intent.putExtra("meal_warning", warning);
            intent.putExtra("meal_calories", meal.getCalories());
            intent.putExtra("meal_fat", meal.getFatPercent());
            intent.putExtra("meal_protein", meal.getProteinPercent());
            intent.putExtra("meal_carb", meal.getCarbPercent());
            intent.putExtra("for_sale", meal.isForSale());
            intent.putExtra("has_recipe", meal.hasRecipe());
            intent.putExtra("original_servings", meal.getOriginalServings());

            ctx.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return meals.size();
    }
}
