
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

        long result = db.insert("recipe_ingredients", null, values);

        db.close();

        return result != -1;
    }


    // Retrieve all ingredients belonging to a specific meal
    public List<RecipeIngredient> getIngredientsByMeal(Meal meal) {

        List<RecipeIngredient> ingredientList = new ArrayList<>();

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

                RecipeIngredient ingredient = new RecipeIngredient(
                        id,
                        meal,
                        name,
                        quantity,
                        unit
                );

                ingredientList.add(ingredient);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return ingredientList;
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
