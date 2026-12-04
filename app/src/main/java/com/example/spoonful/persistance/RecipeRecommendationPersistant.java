
package com.example.spoonful.persistance;

import android.content.Context;

import com.example.spoonful.Model.Meal;
import com.example.spoonful.Model.PantryItem;
import com.example.spoonful.Model.RecipeIngredient;
import com.example.spoonful.Model.RecipeRecommendation;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecipeRecommendationPersistant {

    private final MealPersistant mealPersistant;
    private final PantryPersistant pantryPersistant;
    private final RecipeIngredientPersistant recipeIngredientPersistant;

    public RecipeRecommendationPersistant(Context context) {

        mealPersistant = new MealPersistant(context);
        pantryPersistant = new PantryPersistant(context);
        recipeIngredientPersistant =
                new RecipeIngredientPersistant(context);
    }

    public List<RecipeIngredient> getMissingRecipeIngredients(Meal meal, String email) {
        List<RecipeIngredient> missingIngredients = new ArrayList<>();
        if (meal == null || !meal.hasRecipe()) {
            return missingIngredients;
        }

        List<PantryItem> pantryItems = pantryPersistant.getIngredients(email);
        List<RecipeIngredient> recipeIngredients = recipeIngredientPersistant.getIngredientsByMeal(meal);

        for (RecipeIngredient required : recipeIngredients) {
            double requiredQuantity = required.getQuantity();
            double availableQuantity = getAvailableQuantity(
                    required.getName(),
                    required.getUnit(),
                    pantryItems
            );

            if (availableQuantity < requiredQuantity) {
                missingIngredients.add(required);
            }
        }

        return missingIngredients;
    }

    public List<RecipeRecommendation> getRecommendations(String email) {

        List<RecipeRecommendation> recommendations = new ArrayList<>();

        // Get ingredients owned by the current user
        List<PantryItem> pantryItems =
                pantryPersistant.getIngredients(email);

        // Get all meals from the database
        List<Meal> meals = mealPersistant.getAllMeals();

        for (Meal meal : meals) {

            // Ignore meals without recipes
            if (!meal.hasRecipe()) {
                continue;
            }

            // Get ingredients required for this recipe
            List<RecipeIngredient> recipeIngredients =
                    recipeIngredientPersistant.getIngredientsByMeal(meal);

            if (recipeIngredients.isEmpty()) {
                continue;
            }

            List<String> missingIngredients = new ArrayList<>();

            // Compare every recipe ingredient with the pantry
            for (RecipeIngredient required : recipeIngredients) {

                double requiredQuantity = required.getQuantity();

                double availableQuantity = getAvailableQuantity(
                        required.getName(),
                        required.getUnit(),
                        pantryItems
                );

                if (availableQuantity < requiredQuantity) {

                    double missingQuantity =
                            requiredQuantity - availableQuantity;

                    String missing = required.getName()
                            + ": "
                            + formatQuantity(missingQuantity)
                            + " "
                            + required.getUnit();

                    missingIngredients.add(missing);
                }
            }

            boolean canCook = missingIngredients.isEmpty();

            recommendations.add(
                    new RecipeRecommendation(
                            meal,
                            canCook,
                            missingIngredients
                    )
            );
        }

        return recommendations;
    }

    private double getAvailableQuantity(
            String ingredientName,
            String requiredUnit,
            List<PantryItem> pantryItems) {

        double totalAvailable = 0;

        for (PantryItem pantryItem : pantryItems) {

            // Compare normalized English ingredient names
            if (!normalizeName(pantryItem.getIngredientName())
                    .equals(normalizeName(ingredientName))) {
                continue;
            }

            // Convert pantry quantity to recipe unit
            double convertedQuantity = convertQuantity(
                    pantryItem.getQuantity(),
                    pantryItem.getUnit(),
                    requiredUnit
            );

            if (convertedQuantity >= 0) {
                totalAvailable += convertedQuantity;
            }
        }

        return totalAvailable;
    }

    private String normalizeName(String name) {

        if (name == null) {
            return "";
        }

        String normalized = name.toLowerCase(Locale.ROOT)
                .trim()
                .replaceAll("\\s+", " ");

        // Basic English plural handling
        if (normalized.endsWith("ies") && normalized.length() > 4) {

            normalized = normalized.substring(
                    0, normalized.length() - 3
            ) + "y";

        } else if (normalized.endsWith("s")
                && !normalized.endsWith("ss")
                && normalized.length() > 3) {

            normalized = normalized.substring(
                    0, normalized.length() - 1
            );
        }

        return normalized;
    }

    private double convertQuantity(
            double quantity,
            String fromUnit,
            String toUnit) {

        String from = normalizeUnit(fromUnit);
        String to = normalizeUnit(toUnit);

        if (from.equals(to)) {
            return quantity;
        }

        double fromFactor = getUnitFactor(from);
        double toFactor = getUnitFactor(to);

        if (fromFactor < 0 || toFactor < 0) {
            return -1;
        }

        if (!getUnitType(from).equals(getUnitType(to))) {
            return -1;
        }

        return (quantity * fromFactor) / toFactor;
    }



    private String normalizeUnit(String unit) {

        if (unit == null) {
            return "";
        }

        String normalized = unit.toLowerCase(Locale.ROOT).trim();

        switch (normalized) {

            case "grams":
                return "g";

            case "kilograms":
                return "kg";

            case "milliliters":
            case "millilitres":
                return "ml";

            case "liters":
            case "litres":
                return "l";

            case "piece":
            case "pieces":
            case "pcs":
            case "pc":
                return "pc";

            case "cloves":
            case "clove":
                return "clove";

            default:
                return normalized;
        }
    }

    private double getUnitFactor(String unit) {

        switch (unit) {

            // Weight: base unit is gram
            case "g":
                return 1;

            case "kg":
                return 1000;

            case "mg":
                return 0.001;

            // Volume: base unit is milliliter
            case "ml":
                return 1;

            case "l":
                return 1000;

            case "cup":
                return 250;

            case "tbsp":
                return 15;

            case "tsp":
                return 5;

            // Countable ingredients
            case "pc":
            case "clove":
                return 1;

            default:
                return -1;
        }
    }

    private String getUnitType(String unit) {

        switch (unit) {

            case "g":
            case "kg":
            case "mg":
                return "weight";

            case "ml":
            case "l":
            case "cup":
            case "tbsp":
            case "tsp":
                return "volume";

            case "pc":
                return "pieces";

            case "clove":
                return "cloves";

            default:
                return "unknown";
        }
    }


    private String formatQuantity(double quantity) {

        return new DecimalFormat("0.##").format(quantity);
    }
}
