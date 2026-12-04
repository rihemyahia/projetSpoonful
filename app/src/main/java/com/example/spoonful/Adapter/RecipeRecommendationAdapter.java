package com.example.spoonful.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.Model.Meal;
import com.example.spoonful.Model.RecipeRecommendation;
import com.example.spoonful.R;
import com.example.spoonful.RecipeDetailsActivity;

import java.util.List;

public class RecipeRecommendationAdapter
        extends RecyclerView.Adapter<RecipeRecommendationAdapter.RecommendationViewHolder> {

    private final List<RecipeRecommendation> recommendations;

    public RecipeRecommendationAdapter(
            List<RecipeRecommendation> recommendations) {
        this.recommendations = recommendations;
    }

    @NonNull
    @Override
    public RecommendationViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe_recommendation, parent, false);

        return new RecommendationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RecommendationViewHolder holder, int position) {

        RecipeRecommendation recommendation = recommendations.get(position);

        holder.tvRecipeName.setText(recommendation.getMeal().getName());

        if (recommendation.canCook()) {
            holder.tvRecipeStatus.setText("You have everything!");
            holder.tvMissingIngredients.setVisibility(View.GONE);
        } else {
            holder.tvRecipeStatus.setText("Ingredients missing:");

            holder.tvMissingIngredients.setVisibility(View.VISIBLE);

            StringBuilder missingText = new StringBuilder();

            for (String ingredient : recommendation.getMissingIngredients()) {
                missingText.append("• ")
                        .append(ingredient)
                        .append("\n");
            }

            holder.tvMissingIngredients.setText(
                    missingText.toString().trim()
            );
        }

        // Tap on a recommended meal to open its full recipe & cooking instructions
        holder.itemView.setOnClickListener(v -> {
            Meal meal = recommendation.getMeal();
            if (meal == null) return;
            Context ctx = holder.itemView.getContext();
            Intent intent = new Intent(ctx, RecipeDetailsActivity.class);
            intent.putExtra("from_pantry", true);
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
            intent.putExtra("original_servings", meal.getOriginalServings());

            ctx.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return recommendations.size();
    }

    static class RecommendationViewHolder extends RecyclerView.ViewHolder {

        TextView tvRecipeName;
        TextView tvRecipeStatus;
        TextView tvMissingIngredients;

        public RecommendationViewHolder(@NonNull View itemView) {
            super(itemView);

            tvRecipeName = itemView.findViewById(R.id.tvRecipeName);
            tvRecipeStatus = itemView.findViewById(R.id.tvRecipeStatus);
            tvMissingIngredients =
                    itemView.findViewById(R.id.tvMissingIngredients);
        }
    }
}
