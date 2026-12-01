package com.example.spoonful.persistance;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.spoonful.Model.Meal;

import java.util.ArrayList;
import java.util.List;

public class MealPersistant {

    private final DatabaseHelper dbHelper;
    private final UserPersistant userPersistant;

    public MealPersistant(Context context) {
        this.dbHelper = new DatabaseHelper(context);
        this.userPersistant = new UserPersistant(context);
    }


    public void insertSampleMealsIfEmpty() {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_MEALS,
                null
        );

        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();

        if (count == 0) {

            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Risotto', 25.0, 4.1, 'img_risotto', " +
                    "'arborio rice, parmesan cheese, butter, mushrooms, onion', " +
                    "'Vegetarian', 1284, 29, 65, 85, 1, 1, 2)");

            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Garden salad', 19.0, 3.7, 'img_salad', " +
                    "'lettuce, cherry tomatoes, cucumber, olives, olive oil', " +
                    "'Low carb,Low fat', 420, 15, 25, 30, 1, 0, 2)");

            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Hyderabadi biryani', 20.0, 4.9, 'img_biryani', " +
                    "'basmati rice, chicken, yogurt, spices, fried onions', " +
                    "'High protein', 950, 32, 75, 60, 1, 0, 1)");

            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Chicken Alfredo', 23.0, 4.6, 'img_alfredo', " +
                    "'chicken, pasta, parmesan cheese, cream, garlic, butter', " +
                    "'High protein', 1120, 40, 70, 50, 1, 0, 1)");
        }

        db.close();
    }


    public List<Meal> getAllMeals() {

        List<Meal> mealList = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + DatabaseHelper.TABLE_MEALS,
                null
        );

        if (cursor.moveToFirst()) {

            do {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_ID)
                );

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_NAME)
                );

                double price = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_PRICE)
                );

                double rating = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_RATING)
                );

                String imageName = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_IMAGE)
                );

                String ingredients = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_INGREDIENTS)
                );

                String dietType = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_DIET)
                );


                // Nutrition values
                int calories = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CALORIES)
                );

                int fat = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FAT_PERCENT)
                );

                int protein = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PROTEIN_PERCENT)
                );

                int carb = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CARB_PERCENT)
                );


                // Meal type values
                boolean forSale = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_FOR_SALE)
                ) == 1;

                boolean hasRecipe = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_HAS_RECIPE)
                ) == 1;

                int originalServings = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_SERVINGS)
                );


                // Create Meal object
                Meal meal = new Meal(
                        id,
                        name,
                        price,
                        rating,
                        imageName,
                        ingredients,
                        dietType,
                        calories,
                        fat,
                        protein,
                        carb,
                        forSale,
                        hasRecipe,
                        originalServings
                );

                mealList.add(meal);

            } while (cursor.moveToNext());
        }

        cursor.close();
        seedRisottoRecipe(db);
        db.close();

        return mealList;
    }

    private void seedRisottoRecipe(SQLiteDatabase db) {

        // Find the actual ID of Risotto
        Cursor cursor = db.rawQuery(
                "SELECT id FROM meals WHERE name = ?",
                new String[]{"Risotto"}
        );

        if (!cursor.moveToFirst()) {
            cursor.close();
            return;
        }

        int mealId = cursor.getInt(0);
        cursor.close();

        // Mark Risotto as a recipe
        ContentValues mealValues = new ContentValues();
        mealValues.put("has_recipe", 1);
        mealValues.put("original_servings", 1);

        db.update(
                "meals",
                mealValues,
                "id = ?",
                new String[]{String.valueOf(mealId)}
        );

        // Avoid inserting the same ingredients multiple times
        Cursor ingredientCursor = db.rawQuery(
                "SELECT COUNT(*) FROM recipe_ingredients WHERE meal_id = ?",
                new String[]{String.valueOf(mealId)}
        );

        ingredientCursor.moveToFirst();
        int count = ingredientCursor.getInt(0);
        ingredientCursor.close();

        if (count == 0) {

            insertRecipeIngredient(db, mealId, "Arborio rice", 200, "g", 3.50);
            insertRecipeIngredient(db, mealId, "Parmesan cheese", 50, "g", 4.00);
            insertRecipeIngredient(db, mealId, "Butter", 30, "g", 2.00);
            insertRecipeIngredient(db, mealId, "Mushrooms", 100, "g", 3.00);
            insertRecipeIngredient(db, mealId, "Water", 400, "ml", 0.00);
        }
    }

    private void insertRecipeIngredient(
            SQLiteDatabase db,
            int mealId,
            String name,
            double quantity,
            String unit,
            double price) {

        ContentValues values = new ContentValues();

        values.put("meal_id", mealId);
        values.put("name", name);
        values.put("quantity", quantity);
        values.put("unit", unit);
        values.put("price", price);

        db.insert("recipe_ingredients", null, values);
    }

    // Returns a conflict warning string if the meal contains ingredients
    // the user is allergic to, or null if safe
    public String getMealConflictWarning(Meal meal) {

        String userAllergies = userPersistant.getUserAllergies();

        if (userAllergies == null || userAllergies.isEmpty()
                || userAllergies.contains("None")) {
            return null;
        }

        if (meal.getIngredients() == null) {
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

        return null;
    }


    private String[] getKeywordsForAllergy(String allergy) {

        switch (allergy.toLowerCase()) {

            case "dairy":
                return new String[]{
                        "milk", "cheese", "parmesan", "butter", "cream", "yogurt",
                        "whey", "casein", "lactose", "ghee", "curd", "custard",
                        "mozzarella", "cheddar", "ricotta", "ice cream", "condensed milk",
                        "evaporated milk", "buttermilk", "kefir", "quark", "mascarpone"
                };

            case "gluten":
                return new String[]{
                        "wheat", "flour", "bread", "pasta", "barley", "soy sauce",
                        "rye", "malt", "spelt", "semolina", "couscous", "bulgur",
                        "cracker", "biscuit", "cake", "pastry", "noodle", "beer",
                        "panko", "breadcrumb", "seitan", "durum", "farro", "graham"
                };

            case "nuts":
                return new String[]{
                        "almond", "peanut", "walnut", "cashew", "pistachio", "hazelnut",
                        "pecan", "macadamia", "brazil nut", "pine nut", "chestnut",
                        "praline", "marzipan", "nutella", "nut butter", "nut milk",
                        "mixed nuts", "groundnut", "satay", "pesto"
                };

            case "shellfish":
                return new String[]{
                        "shrimp", "crab", "lobster", "prawn", "mussel", "clam",
                        "oyster", "scallop", "squid", "octopus", "crayfish", "crawfish",
                        "langoustine", "barnacle", "cockle", "whelk", "abalone",
                        "shellfish", "crustacean", "mollusk", "seafood"
                };

            case "eggs":
                return new String[]{
                        "egg", "mayonnaise", "albumin", "albumen", "meringue",
                        "custard", "omelette", "frittata", "quiche", "mayo",
                        "aioli", "egg white", "egg yolk", "egg powder", "egg wash",
                        "pavlova", "souffle", "hollandaise", "bearnaise"
                };

            case "fish":
                return new String[]{
                        "salmon", "tuna", "cod", "haddock", "tilapia", "sardine",
                        "anchovy", "mackerel", "trout", "bass", "halibut", "catfish",
                        "fish sauce", "worcestershire", "caesar dressing", "caviar",
                        "roe", "surimi", "fish oil", "fish stick"
                };

            case "soy":
                return new String[]{
                        "soy", "soya", "soybean", "tofu", "tempeh", "edamame",
                        "miso", "soy sauce", "tamari", "teriyaki", "natto",
                        "soy milk", "soy protein", "textured vegetable protein", "tvp"
                };

            case "sesame":
                return new String[]{
                        "sesame", "tahini", "sesame oil", "sesame seed", "hummus",
                        "halva", "za'atar", "benne", "gomashio", "sesame paste"
                };

            default:
                return new String[]{allergy.toLowerCase()};
        }
    }}
