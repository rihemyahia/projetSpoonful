package com.example.spoonful.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.Model.Meal;
import com.example.spoonful.R;
import com.example.spoonful.RecipeDetailsActivity;

import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private final Context context;
    private final List<Meal> recipes;
    private String email;

    public RecipeAdapter(Context context, List<Meal> recipes) {
        this.context = context;
        this.recipes = recipes;
    }

    public RecipeAdapter(Context context, List<Meal> recipes, String email) {
        this.context = context;
        this.recipes = recipes;
        this.email = email;
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_recipe, parent, false);

        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RecipeViewHolder holder,
            int position) {

        Meal meal = recipes.get(position);

        holder.tvRecipeName.setText(meal.getName());

        holder.tvRecipeDescription.setText(
                meal.getIngredients() == null
                        ? ""
                        : meal.getIngredients()
        );

        // Load image using its drawable resource name
        int imageResource = context.getResources().getIdentifier(
                meal.getImageName(),
                "drawable",
                context.getPackageName()
        );

        if (imageResource != 0) {
            holder.ivRecipeImage.setImageResource(imageResource);
        }

        holder.itemView.setOnClickListener(v -> {

            Intent intent = new Intent(
                    context,
                    RecipeDetailsActivity.class
            );

            intent.putExtra("email", email);
            intent.putExtra("meal_id", meal.getId());
            intent.putExtra("meal_name", meal.getName());
            intent.putExtra("meal_image", meal.getImageName());
            intent.putExtra("meal_ingredients", meal.getIngredients());
            intent.putExtra("meal_diet", meal.getDietType());
            intent.putExtra("meal_instructions", meal.getInstructions());

            intent.putExtra("meal_price", meal.getPrice());
            intent.putExtra("meal_rating", meal.getRating());

            intent.putExtra("calories", meal.getCalories());
            intent.putExtra("fat", meal.getFatPercent());
            intent.putExtra("protein", meal.getProteinPercent());
            intent.putExtra("carb", meal.getCarbPercent());

            intent.putExtra("for_sale", meal.isForSale());
            intent.putExtra("has_recipe", meal.hasRecipe());
            intent.putExtra(
                    "original_servings",
                    meal.getOriginalServings()
            );

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    public static class RecipeViewHolder extends RecyclerView.ViewHolder {

        ImageView ivRecipeImage;
        TextView tvRecipeName;
        TextView tvRecipeDescription;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);

            ivRecipeImage = itemView.findViewById(R.id.ivRecipeImage);
            tvRecipeName = itemView.findViewById(R.id.tvRecipeName);
            tvRecipeDescription =
                    itemView.findViewById(R.id.tvRecipeDescription);
        }
    }
}
