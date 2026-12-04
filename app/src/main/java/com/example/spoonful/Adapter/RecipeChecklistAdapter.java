package com.example.spoonful.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spoonful.Model.RecipeIngredient;
import com.example.spoonful.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class RecipeChecklistAdapter extends RecyclerView.Adapter<RecipeChecklistAdapter.IngredientViewHolder> {

    private final List<RecipeIngredient> ingredients;
    private final Set<RecipeIngredient> selectedIngredients = new HashSet<>();
    private int newServings;

    public RecipeChecklistAdapter(
            List<RecipeIngredient> ingredients,
            int newServings,
            Set<RecipeIngredient> initiallySelected) {

        this.ingredients = ingredients;
        this.newServings = newServings;
        if (initiallySelected != null) {
            this.selectedIngredients.addAll(initiallySelected);
        } else if (ingredients != null) {
            this.selectedIngredients.addAll(ingredients);
        }
    }

    public RecipeChecklistAdapter(
            List<RecipeIngredient> ingredients,
            int newServings) {
        this(ingredients, newServings, null);
    }

    public List<RecipeIngredient> getSelectedIngredients() {
        List<RecipeIngredient> selected = new ArrayList<>();
        if (ingredients != null) {
            for (RecipeIngredient ing : ingredients) {
                if (selectedIngredients.contains(ing)) {
                    selected.add(ing);
                }
            }
        }
        return selected;
    }

    @NonNull
    @Override
    public IngredientViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        R.layout.item_recipe_detail_ingredient,
                        parent,
                        false
                );

        return new IngredientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull IngredientViewHolder holder,
            int position) {

        RecipeIngredient ingredient = ingredients.get(position);

        double quantity = ingredient.calculateQuantity(newServings);
        double calculatedPrice = ingredient.calculatePrice(newServings);

        String quantityText;

        if (quantity == (long) quantity) {
            quantityText = String.valueOf((long) quantity);
        } else {
            quantityText = String.format(
                    Locale.getDefault(),
                    "%.2f",
                    quantity
            );
        }

        String text;
        if (calculatedPrice > 0) {
            String priceText = String.format(Locale.getDefault(), "%.2f DT", calculatedPrice);
            text = quantityText + " " + ingredient.getUnit() + " " + ingredient.getName() + " — " + priceText;
        } else {
            text = quantityText + " " + ingredient.getUnit() + " " + ingredient.getName();
        }

        holder.checkBox.setText(text);

        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(selectedIngredients.contains(ingredient));

        holder.checkBox.setOnCheckedChangeListener(
                (buttonView, isChecked) -> {
                    if (isChecked) {
                        selectedIngredients.add(ingredient);
                    } else {
                        selectedIngredients.remove(ingredient);
                    }
                }
        );
    }

    @Override
    public int getItemCount() {
        return ingredients != null ? ingredients.size() : 0;
    }

    public void updateServings(int newServings) {
        this.newServings = newServings;
        notifyDataSetChanged();
    }

    public static class IngredientViewHolder
            extends RecyclerView.ViewHolder {

        CheckBox checkBox;

        public IngredientViewHolder(@NonNull View itemView) {
            super(itemView);

            checkBox = itemView.findViewById(
                    R.id.cbRecipeIngredient
            );
        }
    }
}
