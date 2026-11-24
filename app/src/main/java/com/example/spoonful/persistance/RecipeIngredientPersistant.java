package com.example.spoonful.persistance;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.spoonful.Model.Meal;
import com.example.spoonful.Model.RecipeIngredient;

import java.util.ArrayList;
import java.util.List;

public class RecipeIngredientPersistant {

    private final DatabaseHelper dbHelper;

    public RecipeIngredientPersistant(Context context) {
        dbHelper = new DatabaseHelper(context);
    }


    // Add an ingredient to a recipe
    public boolean addIngredient(RecipeIngredient ingredient) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("meal_id", ingredient.getMeal().getId());
        values.put("name", ingredient.getName());
        values.put("quantity", ingredient.getQuantity());
        values.put("unit", ingredient.getUnit());
        values.put("price", ingredient.getPrice());

        long result = db.insert("recipe_ingredients", null, values);

        db.close();

        return result != -1;
    }


    // Retrieve all ingredients belonging to a specific meal
    public List<RecipeIngredient> getIngredientsByMeal(Meal meal) {

        List<RecipeIngredient> ingredientList = new ArrayList<>();

        if (meal == null) {
            return ingredientList;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM recipe_ingredients WHERE meal_id = ?",
                new String[]{String.valueOf(meal.getId())}
        );

        if (cursor.moveToFirst()) {

            do {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                );

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow("name")
                );

                double quantity = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("quantity")
                );

                String unit = cursor.getString(
                        cursor.getColumnIndexOrThrow("unit")
                );

                double price = 0.0;
                try {
                    price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
                } catch (Exception ignored) {}

                if (price <= 0.0) {
                    price = getDefaultPriceForIngredient(name);
                    try {
                        ContentValues cv = new ContentValues();
                        cv.put("price", price);
                        SQLiteDatabase writeDb = dbHelper.getWritableDatabase();
                        writeDb.update("recipe_ingredients", cv, "id = ?", new String[]{String.valueOf(id)});
                        writeDb.close();
                    } catch (Exception ignored) {}
                }

                RecipeIngredient ingredient = new RecipeIngredient(
                        id,
                        meal,
                        name,
                        quantity,
                        unit,
                        price
                );

                ingredientList.add(ingredient);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return ingredientList;
    }

    private double getDefaultPriceForIngredient(String name) {
        if (name == null) return 2.00;
        String lower = name.toLowerCase();
        if (lower.contains("chicken") || lower.contains("meat") || lower.contains("beef")) return 7.50;
        if (lower.contains("cheese") || lower.contains("parmesan") || lower.contains("feta")) return 4.00;
        if (lower.contains("rice") || lower.contains("quinoa") || lower.contains("pasta")) return 3.50;
        if (lower.contains("mushroom") || lower.contains("avocado") || lower.contains("cream")) return 3.00;
        if (lower.contains("butter") || lower.contains("oil") || lower.contains("sauce")) return 2.00;
        if (lower.contains("egg") || lower.contains("tomato") || lower.contains("yogurt")) return 1.50;
        return 2.50;
    }


    // Delete all ingredients belonging to a recipe
    public void deleteIngredientsByMeal(int mealId) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.delete(
                "recipe_ingredients",
                "meal_id = ?",
                new String[]{String.valueOf(mealId)}
        );

        db.close();
    }
}
