
package com.example.spoonful.Model;

import java.util.List;

public class RecipeRecommendation {

    private final Meal meal;
    private final boolean canCook;
    private final List<String> missingIngredients;

    public RecipeRecommendation(
            Meal meal,
            boolean canCook,
            List<String> missingIngredients) {

        this.meal = meal;
        this.canCook = canCook;
        this.missingIngredients = missingIngredients;
    }

    public Meal getMeal() {
        return meal;
    }

    public boolean canCook() {
        return canCook;
    }

    public List<String> getMissingIngredients() {
        return missingIngredients;
    }
}
