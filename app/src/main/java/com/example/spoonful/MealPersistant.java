package com.example.spoonful;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class MealPersistant {

    private final DatabaseHelper dbHelper;
    private final UserPersistant userPersistant; // To fetch user allergies for conflict checks

    public MealPersistant(Context context) {
        this.dbHelper = new DatabaseHelper(context);
        this.userPersistant = new UserPersistant(context);
    }

    public void insertSampleMealsIfEmpty() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_MEALS, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();

        if (count == 0) {
            db.execSQL("INSERT INTO meals (name, price, rating, image_name, ingredients, diet_type) VALUES (" +
                    "'Risotto', 25.0, 4.1, 'img_risotto', 'arborio rice, parmesan cheese, butter, mushrooms, onion', 'Vegetarian')");

            db.execSQL("INSERT INTO meals (name, price, rating, image_name, ingredients, diet_type) VALUES (" +
                    "'Garden salad', 19.0, 3.7, 'img_salad', 'lettuce, cherry tomatoes, cucumber, olives, olive oil', 'Low carb,Low fat')");

            db.execSQL("INSERT INTO meals (name, price, rating, image_name, ingredients, diet_type) VALUES (" +
                    "'Hyderabadi biryani', 20.0, 4.9, 'img_biryani', 'basmati rice, chicken, yogurt, spices, fried onions', 'High protein')");
            db.execSQL("INSERT INTO meals (name, price, rating, image_name, ingredients, diet_type) VALUES (" +
                    "'Chicken Alfredo', 23.0, 4.6, 'img_alfredo', 'chicken, pasta, parmesan cheese, cream, garlic, butter', 'High protein')");
        }
        db.close();
    }

    public List<Meal> getAllMeals() {
        List<Meal> mealList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_MEALS, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_NAME));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_PRICE));
                double rating = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_RATING));
                String imageName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_IMAGE));
                String ingredients = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_INGREDIENTS));
                String dietType = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_DIET));

                mealList.add(new Meal(id, name, price, rating, imageName, ingredients, dietType));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return mealList;
    }

    // Returns a conflict warning string if the meal contains ingredients the user is allergic to, or null if safe
    public String getMealConflictWarning(Meal meal) {
        String userAllergies = userPersistant.getUserAllergies(); // Fetches user preferences from UserPersistant
        if (userAllergies == null || userAllergies.isEmpty() || userAllergies.contains("None")) {
            return null;
        }

        String ingredientsLower = meal.getIngredients().toLowerCase();
        String[] allergies = userAllergies.split(",");

        for (String allergy : allergies) {
            String cleanAllergy = allergy.trim();
            String[] triggerKeywords = getKeywordsForAllergy(cleanAllergy);

            for (String keyword : triggerKeywords) {
                if (ingredientsLower.contains(keyword)) {
                    return "Contains " + cleanAllergy + " (" + keyword + ")";
                }
            }
        }
        return null; // Safe for this user
    }

    private String[] getKeywordsForAllergy(String allergy) {
        switch (allergy.toLowerCase()) {
            case "dairy":
                return new String[]{"milk", "cheese", "parmesan", "butter", "cream", "yogurt"};
            case "gluten":
                return new String[]{"wheat", "flour", "bread", "pasta", "barley", "soy sauce"};
            case "nuts":
                return new String[]{"almond", "peanut", "walnut", "cashew", "pistachio", "hazelnut"};
            case "shellfish":
                return new String[]{"shrimp", "crab", "lobster", "prawn", "mussel", "clam"};
            case "eggs":
                return new String[]{"egg", "mayonnaise"};
            default:
                return new String[]{allergy.toLowerCase()};
        }
    }
}