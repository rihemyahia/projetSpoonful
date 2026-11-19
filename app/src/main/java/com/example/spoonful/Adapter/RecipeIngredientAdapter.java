
package com.example.spoonful.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.example.spoonful.R;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.Model.RecipeIngredient;

import java.util.List;
import java.util.Locale;

public class RecipeIngredientAdapter extends RecyclerView.Adapter<RecipeIngredientAdapter.IngredientViewHolder> {

    private List<RecipeIngredient> ingredients;
    private int newServings;

    public RecipeIngredientAdapter(List<RecipeIngredient> ingredients, int newServings) {
        this.ingredients = ingredients;
        this.newServings = newServings;
    }

    @NonNull
    @Override
    public IngredientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe_ingredient, parent, false);

        return new IngredientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IngredientViewHolder holder, int position) {

        RecipeIngredient ingredient = ingredients.get(position);

        holder.tvIngredientName.setText(ingredient.getName());

        double calculatedQuantity = ingredient.calculateQuantity(newServings);

        String quantityText = String.format(
                Locale.getDefault(),
                "%s %s",
                formatQuantity(calculatedQuantity),
                ingredient.getUnit()
        );

        holder.tvIngredientQuantity.setText(quantityText);
    }

    @Override
    public int getItemCount() {
        return ingredients.size();
    }

    // Update quantities when the number of servings changes
    public void updateServings(int newServings) {
        this.newServings = newServings;
        notifyDataSetChanged();
    }

    private String formatQuantity(double quantity) {
        if (quantity == (long) quantity) {
            return String.valueOf((long) quantity);
        }

        return String.format(Locale.getDefault(), "%.2f", quantity);
    }

    public static class IngredientViewHolder extends RecyclerView.ViewHolder {

        TextView tvIngredientName;
        TextView tvIngredientQuantity;

        public IngredientViewHolder(@NonNull View itemView) {
            super(itemView);

            tvIngredientName = itemView.findViewById(R.id.tvIngredientName);
            tvIngredientQuantity = itemView.findViewById(R.id.tvIngredientQuantity);
        }
    }
}
