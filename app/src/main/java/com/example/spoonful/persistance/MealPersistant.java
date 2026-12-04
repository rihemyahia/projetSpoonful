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

    private void ensureColumnExists(SQLiteDatabase db, String tableName, String columnName, String columnDefinition) {
        try {
            db.execSQL("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + columnDefinition);
        } catch (Exception ignored) {}
    }


    public void insertSampleMealsIfEmpty() {

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ensureColumnExists(db, DatabaseHelper.TABLE_MEALS, DatabaseHelper.COL_MEAL_INSTRUCTIONS, "TEXT DEFAULT ''");
        ensureColumnExists(db, DatabaseHelper.TABLE_MEALS, DatabaseHelper.COL_MEAL_DAY, "TEXT DEFAULT 'MONDAY'");
        ensureColumnExists(db, DatabaseHelper.TABLE_MEALS, DatabaseHelper.COL_MEAL_DATE, "TEXT DEFAULT ''");

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_MEALS,
                null
        );

        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();

        if (count == 0) {

            // MONDAY
            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Risotto', 25.0, 4.1, 'img_risotto', " +
                    "'arborio rice, parmesan cheese, butter, mushrooms, onion', " +
                    "'Vegetarian', 'MONDAY', 1284, 29, 65, 85, 1, 1, 1)");

            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Garden salad', 19.0, 3.7, 'img_salad', " +
                    "'lettuce, cherry tomatoes, cucumber, olives, olive oil', " +
                    "'Low carb,Low fat', 'MONDAY', 420, 15, 25, 30, 1, 0, 1)");

            // TUESDAY
            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Chicken Alfredo', 23.0, 4.6, 'img_alfredo', " +
                    "'chicken, pasta, parmesan cheese, cream, garlic, butter', " +
                    "'High protein', 'TUESDAY', 1120, 40, 70, 50, 1, 1, 1)");

            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Hyderabadi biryani', 20.0, 4.9, 'img_biryani', " +
                    "'basmati rice, chicken, yogurt, spices, fried onions', " +
                    "'High protein', 'TUESDAY', 950, 32, 75, 60, 1, 0, 1)");

            // WEDNESDAY
            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Pasta Carbonara', 22.0, 4.5, 'img_alfredo', " +
                    "'pasta, pancetta, egg yolk, parmesan cheese, black pepper', " +
                    "'High protein', 'WEDNESDAY', 1050, 35, 60, 70, 1, 1, 1)");

            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Falafel Bowl', 22.0, 4.6, 'falefel_bawl', " +
                    "'falafel, chickpeas, tahini sauce, cucumber, pita bread', " +
                    "'Vegan,Vegetarian', 'WEDNESDAY', 650, 25, 45, 60, 1, 1, 1)");

            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Avocado Toast', 15.0, 4.2, 'img_salad', " +
                    "'bread, avocado, lemon juice, chili flakes, olive oil', " +
                    "'Vegetarian', 'WEDNESDAY', 380, 18, 12, 45, 1, 0, 1)");

            // THURSDAY
            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Grilled Salmon', 28.0, 4.8, 'img_risotto', " +
                    "'salmon fillet, lemon, garlic, olive oil, asparagus', " +
                    "'High protein', 'THURSDAY', 820, 22, 80, 20, 1, 1, 1)");

            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Quinoa Salad', 18.5, 4.5, 'ic_quinoa_salad', " +
                    "'quinoa, bell peppers, cherry tomatoes, feta cheese, lemon dressing', " +
                    "'Low carb,Vegetarian', 'THURSDAY', 480, 20, 35, 40, 1, 1, 1)");

            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Greek Salad', 17.0, 4.0, 'img_salad', " +
                    "'cucumber, tomatoes, feta cheese, kalamata olives, red onion', " +
                    "'Vegetarian', 'THURSDAY', 350, 25, 10, 15, 1, 0, 1)");

            // FRIDAY
            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Steak Frites', 30.0, 4.7, 'img_alfredo', " +
                    "'beef steak, potatoes, butter, garlic, rosemary', " +
                    "'High protein', 'FRIDAY', 1350, 45, 85, 40, 1, 1, 1)");

            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Tofu Bowl', 24.0, 4.7, 'tofu', " +
                    "'firm tofu, brown rice, edamame, soy sauce, sesame seeds, broccoli', " +
                    "'Vegan,High protein', 'FRIDAY', 580, 22, 55, 50, 1, 1, 1)");

            // SATURDAY
            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Margherita Pizza', 21.0, 4.4, 'img_risotto', " +
                    "'pizza dough, tomato sauce, mozzarella cheese, fresh basil', " +
                    "'Vegetarian', 'SATURDAY', 980, 30, 40, 90, 1, 1, 1)");

            // SUNDAY
            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'Roast Chicken', 26.0, 4.8, 'img_biryani', " +
                    "'whole chicken, rosemary, garlic, potatoes, carrots', " +
                    "'High protein', 'SUNDAY', 1150, 38, 90, 35, 1, 1, 1)");
        } else {
            ensureNewMealsInserted(db);
        }

        seedAllRecipes(db);
        db.close();
    }

    private void ensureNewMealsInserted(SQLiteDatabase db) {
        ensureColumnExists(db, DatabaseHelper.TABLE_MEALS, DatabaseHelper.COL_MEAL_INSTRUCTIONS, "TEXT DEFAULT ''");
        ensureColumnExists(db, DatabaseHelper.TABLE_MEALS, DatabaseHelper.COL_MEAL_DAY, "TEXT DEFAULT 'MONDAY'");
        ensureColumnExists(db, DatabaseHelper.TABLE_MEALS, DatabaseHelper.COL_MEAL_DATE, "TEXT DEFAULT ''");

        insertMealIfNotExists(db, "Falafel Bowl", 22.0, 4.6, "falefel_bawl",
                "falafel, chickpeas, tahini sauce, cucumber, pita bread",
                "Vegan,Vegetarian", "WEDNESDAY", 650, 25, 45, 60, 1, 1, 1);

        insertMealIfNotExists(db, "Quinoa Salad", 18.5, 4.5, "ic_quinoa_salad",
                "quinoa, bell peppers, cherry tomatoes, feta cheese, lemon dressing",
                "Low carb,Vegetarian", "THURSDAY", 480, 20, 35, 40, 1, 1, 1);

        insertMealIfNotExists(db, "Tofu Bowl", 24.0, 4.7, "tofu",
                "firm tofu, brown rice, edamame, soy sauce, sesame seeds, broccoli",
                "Vegan,High protein", "FRIDAY", 580, 22, 55, 50, 1, 1, 1);
    }

    private void insertMealIfNotExists(SQLiteDatabase db, String name, double price, double rating,
                                       String imageName, String ingredients, String dietType,
                                       String dayOfWeek, int calories, int fat, int protein,
                                       int carb, int forSale, int hasRecipe, int servings) {
        Cursor cursor = db.rawQuery("SELECT id FROM meals WHERE name = ?", new String[]{name});
        if (!cursor.moveToFirst()) {
            db.execSQL("INSERT INTO meals " +
                    "(name, price, rating, image_name, ingredients, diet_type, day_of_week, " +
                    "calories, fat_percent, protein_percent, carb_percent, " +
                    "for_sale, has_recipe, original_servings) VALUES (" +
                    "'" + name + "', " + price + ", " + rating + ", '" + imageName + "', " +
                    "'" + ingredients + "', '" + dietType + "', '" + dayOfWeek + "', " +
                    calories + ", " + fat + ", " + protein + ", " + carb + ", " +
                    forSale + ", " + hasRecipe + ", " + servings + ")");
        }
        cursor.close();
    }


    public List<Meal> getAllMeals() {

        List<Meal> mealList = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        ensureColumnExists(db, DatabaseHelper.TABLE_MEALS, DatabaseHelper.COL_MEAL_INSTRUCTIONS, "TEXT DEFAULT ''");
        ensureColumnExists(db, DatabaseHelper.TABLE_MEALS, DatabaseHelper.COL_MEAL_DAY, "TEXT DEFAULT 'MONDAY'");
        ensureColumnExists(db, DatabaseHelper.TABLE_MEALS, DatabaseHelper.COL_MEAL_DATE, "TEXT DEFAULT ''");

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

                String dayOfWeek = "MONDAY";
                try {
                    dayOfWeek = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_DAY)
                    );
                } catch (Exception ignored) {}

                String instructions = "";
                try {
                    instructions = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEAL_INSTRUCTIONS)
                    );
                } catch (Exception ignored) {}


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
                        dayOfWeek,
                        "",
                        instructions,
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
        seedAllRecipes(db);
        db.close();

        return mealList;
    }

    public Meal getMealById(int mealId) {
        List<Meal> meals = getAllMeals();
        if (meals != null) {
            for (Meal m : meals) {
                if (m.getId() == mealId) {
                    return m;
                }
            }
        }
        return null;
    }


    private void seedAllRecipes(SQLiteDatabase db) {
        ensureColumnExists(db, DatabaseHelper.TABLE_MEALS, DatabaseHelper.COL_MEAL_INSTRUCTIONS, "TEXT DEFAULT ''");

        seedRecipeForMeal(db, "Risotto",
                "1. Heat butter in a pan and sauté chopped onions and sliced mushrooms until tender.\n2. Add Arborio rice and toast for 2 minutes.\n3. Slowly pour in hot water or broth, stirring continuously until absorbed.\n4. Stir in grated Parmesan cheese and serve creamy and hot.",
                new String[][]{
                {"Arborio rice", "200", "g", "3.50"},
                {"Parmesan cheese", "50", "g", "4.00"},
                {"Butter", "30", "g", "2.00"},
                {"Mushrooms", "100", "g", "3.00"},
                {"Water", "400", "ml", "0.00"}
        });

        seedRecipeForMeal(db, "Chicken Alfredo",
                "1. Season chicken breasts and sear in a pan until golden and cooked through.\n2. Slice chicken into strips.\n3. Boil pasta in salted water until al dente.\n4. Melt butter with minced garlic, add heavy cream and Parmesan cheese to form a smooth sauce.\n5. Combine pasta, sauce, and chicken strips.",
                new String[][]{
                {"Chicken breast", "250", "g", "5.00"},
                {"Pasta", "200", "g", "2.50"},
                {"Parmesan cheese", "60", "g", "4.00"},
                {"Heavy cream", "150", "ml", "3.00"},
                {"Garlic", "2", "cloves", "0.50"}
        });

        seedRecipeForMeal(db, "Pasta Carbonara",
                "1. Boil spaghetti in salted water.\n2. Crisp pancetta in a pan over medium heat.\n3. Whisk egg yolks with grated Parmesan cheese.\n4. Toss hot pasta with pancetta, then quickly mix in egg mixture off the heat to create a silky sauce.",
                new String[][]{
                {"Spaghetti", "200", "g", "2.50"},
                {"Pancetta", "100", "g", "4.50"},
                {"Egg yolk", "2", "pcs", "1.50"},
                {"Parmesan cheese", "50", "g", "3.50"}
        });

        seedRecipeForMeal(db, "Falafel Bowl",
                "1. Bake or fry falafel balls until crispy and golden.\n2. Warm pita bread and slice fresh cucumber.\n3. Arrange chickpeas, falafel, and cucumber in a bowl.\n4. Drizzle generously with creamy tahini sauce.",
                new String[][]{
                {"Falafel balls", "4", "pcs", "4.00"},
                {"Tahini sauce", "50", "ml", "2.00"},
                {"Cucumber", "1", "pc", "1.00"},
                {"Pita bread", "1", "pc", "1.50"},
                {"Chickpeas", "100", "g", "2.50"}
        });

        seedRecipeForMeal(db, "Grilled Salmon",
                "1. Season salmon fillet with salt, pepper, garlic, and fresh lemon juice.\n2. Grill or pan-sear salmon for 4-5 minutes per side until flaky.\n3. Sauté asparagus in olive oil.\n4. Serve salmon with asparagus and fresh lemon wedges.",
                new String[][]{
                {"Salmon fillet", "300", "g", "9.00"},
                {"Lemon", "1", "pcs", "0.75"},
                {"Garlic", "2", "cloves", "0.50"},
                {"Asparagus", "150", "g", "3.50"}
        });

        seedRecipeForMeal(db, "Quinoa Salad",
                "1. Rinse and cook quinoa in boiling water for 15 minutes, then cool.\n2. Dice bell peppers, cherry tomatoes, and red onion.\n3. Toss quinoa with fresh vegetables and crumbled feta cheese.\n4. Whisk lemon dressing and pour over salad.",
                new String[][]{
                {"Quinoa", "150", "g", "3.50"},
                {"Bell peppers", "1", "pc", "1.50"},
                {"Cherry tomatoes", "80", "g", "2.00"},
                {"Feta cheese", "40", "g", "3.00"},
                {"Lemon dressing", "30", "ml", "1.50"}
        });

        seedRecipeForMeal(db, "Steak Frites",
                "1. Cut potatoes into fries and bake or fry until crispy.\n2. Season beef steak with salt, pepper, garlic, and rosemary.\n3. Sear steak in a hot skillet with melted butter to desired doneness.\n4. Serve steak alongside crispy fries.",
                new String[][]{
                {"Beef steak", "350", "g", "12.00"},
                {"Potatoes", "300", "g", "1.50"},
                {"Butter", "40", "g", "2.00"},
                {"Garlic", "2", "cloves", "0.50"}
        });

        seedRecipeForMeal(db, "Tofu Bowl",
                "1. Press firm tofu, dice into cubes, and toss in soy sauce and sesame seeds.\n2. Pan-fry tofu cubes until crispy on all sides.\n3. Steam broccoli and cook brown rice.\n4. Assemble rice, edamame, broccoli, and crispy tofu in a bowl.",
                new String[][]{
                {"Firm tofu", "200", "g", "4.50"},
                {"Brown rice", "150", "g", "2.50"},
                {"Edamame", "80", "g", "3.00"},
                {"Soy sauce", "30", "ml", "1.00"},
                {"Broccoli", "100", "g", "2.00"}
        });

        seedRecipeForMeal(db, "Margherita Pizza",
                "1. Roll out pizza dough onto a baking tray.\n2. Spread tomato sauce evenly over dough and top with fresh mozzarella cheese slices.\n3. Bake at high heat until crust is golden and cheese is bubbly.\n4. Garnish with fresh basil leaves.",
                new String[][]{
                {"Pizza dough", "1", "pc", "3.00"},
                {"Tomato sauce", "100", "ml", "1.50"},
                {"Mozzarella cheese", "150", "g", "4.00"},
                {"Fresh basil", "10", "g", "1.00"}
        });

        seedRecipeForMeal(db, "Roast Chicken",
                "1. Season whole chicken with rosemary, garlic, salt, and olive oil.\n2. Chop potatoes and carrots and place around chicken in a roasting pan.\n3. Roast in oven at 200°C for 1 hour until chicken is cooked through and skin is crispy.",
                new String[][]{
                {"Whole chicken", "1", "pc", "8.00"},
                {"Potatoes", "400", "g", "2.00"},
                {"Carrots", "200", "g", "1.50"},
                {"Rosemary", "15", "g", "1.00"}
        });
    }

    private void seedRecipeForMeal(SQLiteDatabase db, String mealName, String instructions, String[][] ingredientsData) {
        Cursor cursor = db.rawQuery(
                "SELECT id FROM meals WHERE name = ?",
                new String[]{mealName}
        );

        if (!cursor.moveToFirst()) {
            cursor.close();
            return;
        }

        int mealId = cursor.getInt(0);
        cursor.close();

        // Ensure meal has_recipe is 1 and set cooking_steps
        ContentValues mealValues = new ContentValues();
        mealValues.put("has_recipe", 1);
        if (instructions != null && !instructions.isEmpty()) {
            mealValues.put("cooking_steps", instructions);
        }
        db.update("meals", mealValues, "id = ?", new String[]{String.valueOf(mealId)});

        // Check if ingredients already exist
        Cursor ingredientCursor = db.rawQuery(
                "SELECT COUNT(*) FROM recipe_ingredients WHERE meal_id = ?",
                new String[]{String.valueOf(mealId)}
        );
        ingredientCursor.moveToFirst();
        int count = ingredientCursor.getInt(0);
        ingredientCursor.close();

        if (count == 0) {
            for (String[] ing : ingredientsData) {
                insertRecipeIngredient(db, mealId, ing[0], Double.parseDouble(ing[1]), ing[2], Double.parseDouble(ing[3]));
            }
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
                        "egg", "mayonnaise", "albumin", "globulin", "livetin",
                        "lysozyme", "mayo", "hollandaise", "béarnaise", "meringue",
                        "custard", "ovalbumin", "ovomucin", "vitellin"
                };

            default:
                return new String[]{allergy.toLowerCase()};
        }
    }
}
