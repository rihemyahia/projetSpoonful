
package com.example.spoonful.persistance;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.spoonful.Model.PantryItem;

import java.util.ArrayList;

public class PantryPersistant {

    private final DatabaseHelper dbHelper;

    public PantryPersistant(Context context) {
        dbHelper = new DatabaseHelper(context);
    }


    // Find the database ID of the user using their email
    private int getUserId(SQLiteDatabase db, String email) {

        if (email == null || email.trim().isEmpty()) {
            return -1;
        }

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                new String[]{DatabaseHelper.COL_ID},
                "LOWER(" + DatabaseHelper.COL_EMAIL + ") = ?",
                new String[]{email.trim().toLowerCase()},
                null,
                null,
                null
        );

        int userId = -1;

        try {
            if (cursor.moveToFirst()) {
                userId = cursor.getInt(0);
            }
        } finally {
            cursor.close();
        }

        return userId;
    }


    // Add an ingredient to the user's pantry
    public boolean addIngredient(String email, String name,
                                 double quantity, String unit) {

        if (name == null || name.trim().isEmpty()
                || unit == null || unit.trim().isEmpty()
                || quantity <= 0) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            int userId = getUserId(db, email);

            if (userId == -1) {
                return false;
            }

            ContentValues values = new ContentValues();

            values.put(DatabaseHelper.COL_PANTRY_USER_ID, userId);
            values.put(DatabaseHelper.COL_PANTRY_INGREDIENT_NAME,
                    name.trim());
            values.put(DatabaseHelper.COL_PANTRY_QUANTITY, quantity);
            values.put(DatabaseHelper.COL_PANTRY_UNIT, unit.trim());

            long result = db.insert(
                    DatabaseHelper.TABLE_USER_PANTRY,
                    null,
                    values
            );

            return result != -1;

        } finally {
            db.close();
        }
    }


    // Get all ingredients belonging to a specific user
    public ArrayList<PantryItem> getIngredients(String email) {

        ArrayList<PantryItem> ingredients = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        try {
            int userId = getUserId(db, email);

            if (userId == -1) {
                return ingredients;
            }

            Cursor cursor = db.query(
                    DatabaseHelper.TABLE_USER_PANTRY,
                    null,
                    DatabaseHelper.COL_PANTRY_USER_ID + " = ?",
                    new String[]{String.valueOf(userId)},
                    null,
                    null,
                    DatabaseHelper.COL_PANTRY_INGREDIENT_NAME + " ASC"
            );

            try {
                while (cursor.moveToNext()) {

                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_PANTRY_ID
                            )
                    );

                    String name = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_PANTRY_INGREDIENT_NAME
                            )
                    );

                    double quantity = cursor.getDouble(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_PANTRY_QUANTITY
                            )
                    );

                    String unit = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_PANTRY_UNIT
                            )
                    );

                    PantryItem item = new PantryItem(
                            id, name, quantity, unit
                    );

                    ingredients.add(item);
                }

            } finally {
                cursor.close();
            }

            return ingredients;

        } finally {
            db.close();
        }
    }


    // Update an existing pantry ingredient
    public boolean updateIngredient(String email, PantryItem item) {

        if (item == null
                || item.getId() <= 0
                || item.getIngredientName() == null
                || item.getIngredientName().trim().isEmpty()
                || item.getUnit() == null
                || item.getUnit().trim().isEmpty()
                || item.getQuantity() <= 0) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            int userId = getUserId(db, email);

            if (userId == -1) {
                return false;
            }

            ContentValues values = new ContentValues();

            values.put(DatabaseHelper.COL_PANTRY_INGREDIENT_NAME,
                    item.getIngredientName().trim());

            values.put(DatabaseHelper.COL_PANTRY_QUANTITY,
                    item.getQuantity());

            values.put(DatabaseHelper.COL_PANTRY_UNIT,
                    item.getUnit().trim());

            int rowsUpdated = db.update(
                    DatabaseHelper.TABLE_USER_PANTRY,
                    values,
                    DatabaseHelper.COL_PANTRY_ID + " = ? AND " +
                            DatabaseHelper.COL_PANTRY_USER_ID + " = ?",
                    new String[]{
                            String.valueOf(item.getId()),
                            String.valueOf(userId)
                    }
            );

            return rowsUpdated > 0;

        } finally {
            db.close();
        }
    }


    // Delete an ingredient from the user's pantry
    public boolean deleteIngredient(String email, int ingredientId) {

        if (ingredientId <= 0) {
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            int userId = getUserId(db, email);

            if (userId == -1) {
                return false;
            }

            int rowsDeleted = db.delete(
                    DatabaseHelper.TABLE_USER_PANTRY,
                    DatabaseHelper.COL_PANTRY_ID + " = ? AND " +
                            DatabaseHelper.COL_PANTRY_USER_ID + " = ?",
                    new String[]{
                            String.valueOf(ingredientId),
                            String.valueOf(userId)
                    }
            );

            return rowsDeleted > 0;

        } finally {
            db.close();
        }
    }
}
