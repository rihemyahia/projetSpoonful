package com.example.spoonful.persistance;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database
    public static final String DB_NAME = "spooneful.db";
    public static final int DB_VERSION = 24;

    // Tables
    public static final String TABLE_RECIPE_INGREDIENTS = "recipe_ingredients";
    public static final String TABLE_CART = "cart";
    public static final String TABLE_USERS = "users";
    public static final String TABLE_SUBJECTS = "subjects";
    public static final String TABLE_SETTINGS = "settings";
    public static final String TABLE_MEALS = "meals";
    public static final String TABLE_USER_ORDERS = "user_orders";
    public static final String TABLE_ORDER_ITEMS = "order_items";
    public static final String TABLE_ORDER_INGREDIENTS = "order_ingredients";
    public static final String TABLE_USER_PANTRY = "pantry";

    // Recipe ingredients columns
    public static final String COL_RECIPE_INGREDIENT_ID = "id";
    public static final String COL_RECIPE_INGREDIENT_MEAL_ID = "meal_id";
    public static final String COL_RECIPE_INGREDIENT_NAME = "name";
    public static final String COL_RECIPE_INGREDIENT_QUANTITY = "quantity";
    public static final String COL_RECIPE_INGREDIENT_UNIT = "unit";
    public static final String COL_RECIPE_INGREDIENT_PRICE = "price";

    // General columns
    public static final String COL_ID = "id";

    // Settings columns (linked via user_id foreign key to users.id)
    public static final String COL_SETTING_KEY = "setting_key";
    public static final String COL_SETTING_USER = "user_id";
    public static final String COL_SETTING_VALUE = "setting_value";

    // Cart columns (linked via user_id foreign key to users.id)
    public static final String COL_CART_ID = "id";
    public static final String COL_CART_MEAL_ID = "meal_id";
    public static final String COL_CART_MEAL_NAME = "meal_name";
    public static final String COL_CART_PRICE = "price";
    public static final String COL_CART_IMAGE = "image_name";
    public static final String COL_CART_QUANTITY = "quantity";
    public static final String COL_CART_USER = "user_id";
    public static final String COL_CART_IS_INGREDIENT = "is_ingredient";
    public static final String COL_CART_INGREDIENT_NAME = "ingredient_name";
    public static final String COL_CART_INGREDIENT_QTY = "ingredient_qty";
    public static final String COL_CART_UNIT = "unit";

    // Pantry columns
    public static final String COL_PANTRY_ID = "id";
    public static final String COL_PANTRY_USER_ID = "user_id";
    public static final String COL_PANTRY_INGREDIENT_NAME = "ingredient_name";
    public static final String COL_PANTRY_QUANTITY = "quantity";
    public static final String COL_PANTRY_UNIT = "unit";

    // Meal columns
    public static final String COL_MEAL_ID = "id";
    public static final String COL_MEAL_NAME = "name";
    public static final String COL_MEAL_PRICE = "price";
    public static final String COL_MEAL_RATING = "rating";
    public static final String COL_MEAL_IMAGE = "image_name";
    public static final String COL_MEAL_INGREDIENTS = "ingredients";
    public static final String COL_MEAL_DIET = "diet_type";
    public static final String COL_MEAL_DAY = "day_of_week";
    public static final String COL_MEAL_DATE = "date_str";
    public static final String COL_MEAL_INSTRUCTIONS = "cooking_steps";

    // Meal type columns
    public static final String COL_MEAL_FOR_SALE = "for_sale";
    public static final String COL_MEAL_HAS_RECIPE = "has_recipe";
    public static final String COL_MEAL_SERVINGS = "original_servings";

    // Nutrition columns
    public static final String COL_CALORIES = "calories";
    public static final String COL_FAT_PERCENT = "fat_percent";
    public static final String COL_PROTEIN_PERCENT = "protein_percent";
    public static final String COL_CARB_PERCENT = "carb_percent";

    // Subjects columns
    public static final String COL_SUBJECTS_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_CODE = "code";
    public static final String COL_TEACHER = "teacher";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_USER_ID = "user_id";

    // Users columns
    public static final String COL_NOM = "nom";
    public static final String COL_PRENOM = "prenom";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";

    // Order columns (linked via user_id foreign key to users.id)
    public static final String COL_ORDER_ID = "id";
    public static final String COL_ORDER_USER = "user_id";
    public static final String COL_ORDER_DATE = "order_date";
    public static final String COL_ORDER_TOTAL = "total_price";
    public static final String COL_ORDER_STATUS = "status";

    // Order items columns
    public static final String COL_ORDER_ITEM_ID = "id";
    public static final String COL_ORDER_ITEM_ORDER_ID = "order_id";
    public static final String COL_ORDER_ITEM_MEAL_ID = "meal_id";
    public static final String COL_ORDER_ITEM_QUANTITY = "quantity";
    public static final String COL_ORDER_ITEM_PRICE = "unit_price";

    // Order ingredients columns
    public static final String COL_ORDER_INGREDIENT_ID = "id";
    public static final String COL_ORDER_INGREDIENT_ORDER_ID = "order_id";
    public static final String COL_ORDER_INGREDIENT_MEAL_ID = "meal_id";
    public static final String COL_ORDER_INGREDIENT_MEAL_NAME = "meal_name";
    public static final String COL_ORDER_INGREDIENT_NAME = "ingredient_name";
    public static final String COL_ORDER_INGREDIENT_QUANTITY = "quantity";
    public static final String COL_ORDER_INGREDIENT_UNIT = "unit";
    public static final String COL_ORDER_INGREDIENT_PRICE = "price";


    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }


    // Enable foreign keys
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }


    // Create recipe ingredients table
    private void createRecipeIngredientsTable(SQLiteDatabase db) {

        String sql = "CREATE TABLE IF NOT EXISTS " +
                TABLE_RECIPE_INGREDIENTS + " (" +
                COL_RECIPE_INGREDIENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_RECIPE_INGREDIENT_MEAL_ID + " INTEGER NOT NULL, " +
                COL_RECIPE_INGREDIENT_NAME + " TEXT NOT NULL, " +
                COL_RECIPE_INGREDIENT_QUANTITY + " REAL NOT NULL, " +
                COL_RECIPE_INGREDIENT_UNIT + " TEXT NOT NULL, " +
                COL_RECIPE_INGREDIENT_PRICE + " REAL DEFAULT 0.0, " +
                "FOREIGN KEY(" + COL_RECIPE_INGREDIENT_MEAL_ID + ") REFERENCES " +
                TABLE_MEALS + "(" + COL_MEAL_ID + ") ON DELETE CASCADE)";

        db.execSQL(sql);
    }

    // Create settings table linked via user_id foreign key
    private void createSettingsTable(SQLiteDatabase db) {
        String sqlSettings = "CREATE TABLE IF NOT EXISTS " + TABLE_SETTINGS + " (" +
                COL_SETTING_KEY + " TEXT NOT NULL, " +
                COL_SETTING_USER + " INTEGER NOT NULL DEFAULT 1, " +
                COL_SETTING_VALUE + " TEXT, " +
                "PRIMARY KEY(" + COL_SETTING_KEY + ", " +
                COL_SETTING_USER + "), " +
                "FOREIGN KEY(" + COL_SETTING_USER + ") REFERENCES " +
                TABLE_USERS + "(" + COL_ID + ") ON DELETE CASCADE)";

        db.execSQL(sqlSettings);
    }

    // Create pantry table linked via user_id foreign key
    private void createPantryTable(SQLiteDatabase db) {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_USER_PANTRY + " (" +
                COL_PANTRY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_PANTRY_USER_ID + " INTEGER NOT NULL, " +
                COL_PANTRY_INGREDIENT_NAME + " TEXT NOT NULL, " +
                COL_PANTRY_QUANTITY + " REAL NOT NULL, " +
                COL_PANTRY_UNIT + " TEXT NOT NULL, " +
                "FOREIGN KEY(" + COL_PANTRY_USER_ID + ") REFERENCES " +
                TABLE_USERS + "(" + COL_ID + ") ON DELETE CASCADE)";
        db.execSQL(sql);
    }


    @Override
    public void onCreate(SQLiteDatabase db) {

        // 1. Table users
        String sqlUsers = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOM + " TEXT NOT NULL, " +
                COL_PRENOM + " TEXT NOT NULL, " +
                COL_EMAIL + " TEXT NOT NULL UNIQUE, " +
                COL_PASSWORD + " TEXT NOT NULL)";

        db.execSQL(sqlUsers);

        // 2. Table settings
        createSettingsTable(db);

        // 3. Table subjects
        String sqlSubjects = "CREATE TABLE " + TABLE_SUBJECTS + " (" +
                COL_SUBJECTS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT NOT NULL, " +
                COL_CODE + " TEXT NOT NULL, " +
                COL_TEACHER + " TEXT, " +
                COL_DESCRIPTION + " TEXT, " +
                COL_USER_ID + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COL_USER_ID + ") REFERENCES " +
                TABLE_USERS + "(" + COL_ID + "))";

        db.execSQL(sqlSubjects);

        // 4. Table meals
        createMealsTable(db);

        // 5. Table recipe ingredients
        createRecipeIngredientsTable(db);

        // 6. Table cart
        createCartTable(db);

        // 7. Table user_orders
        createOrdersTable(db);

        // 8. Table order_items
        createOrderItemsTable(db);

        // 9. Table order ingredients
        createOrderIngredientsTable(db);

        // 10. Table pantry
        createPantryTable(db);
    }


    // Create meals table
    private void createMealsTable(SQLiteDatabase db) {

        String sqlMeals = "CREATE TABLE IF NOT EXISTS " + TABLE_MEALS + " (" +
                COL_MEAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MEAL_NAME + " TEXT, " +
                COL_MEAL_PRICE + " REAL, " +
                COL_MEAL_RATING + " REAL, " +
                COL_MEAL_IMAGE + " TEXT, " +
                COL_MEAL_INGREDIENTS + " TEXT, " +
                COL_MEAL_DIET + " TEXT, " +
                COL_MEAL_DAY + " TEXT DEFAULT 'MONDAY', " +
                COL_MEAL_DATE + " TEXT DEFAULT '', " +
                COL_MEAL_INSTRUCTIONS + " TEXT DEFAULT '', " +
                COL_CALORIES + " INTEGER DEFAULT 1284, " +
                COL_FAT_PERCENT + " INTEGER DEFAULT 29, " +
                COL_PROTEIN_PERCENT + " INTEGER DEFAULT 65, " +
                COL_CARB_PERCENT + " INTEGER DEFAULT 85, " +
                COL_MEAL_FOR_SALE + " INTEGER NOT NULL DEFAULT 1, " +
                COL_MEAL_HAS_RECIPE + " INTEGER NOT NULL DEFAULT 0, " +
                COL_MEAL_SERVINGS + " INTEGER NOT NULL DEFAULT 1)";

        db.execSQL(sqlMeals);
    }


    // Create cart table linked via user_id foreign key
    private void createCartTable(SQLiteDatabase db) {

        String sqlCart = "CREATE TABLE IF NOT EXISTS " + TABLE_CART + " (" +
                COL_CART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CART_USER + " INTEGER NOT NULL DEFAULT 1, " +
                COL_CART_MEAL_ID + " INTEGER DEFAULT 0, " +
                COL_CART_MEAL_NAME + " TEXT NOT NULL, " +
                COL_CART_PRICE + " REAL NOT NULL DEFAULT 0, " +
                COL_CART_IMAGE + " TEXT, " +
                COL_CART_QUANTITY + " INTEGER NOT NULL DEFAULT 1, " +
                COL_CART_IS_INGREDIENT + " INTEGER DEFAULT 0, " +
                COL_CART_INGREDIENT_NAME + " TEXT, " +
                COL_CART_INGREDIENT_QTY + " REAL DEFAULT 0, " +
                COL_CART_UNIT + " TEXT, " +
                "FOREIGN KEY(" + COL_CART_USER + ") REFERENCES " +
                TABLE_USERS + "(" + COL_ID + ") ON DELETE CASCADE)";

        db.execSQL(sqlCart);
    }


    // Create orders table linked via user_id foreign key
    private void createOrdersTable(SQLiteDatabase db) {

        String sqlOrders = "CREATE TABLE IF NOT EXISTS " +
                TABLE_USER_ORDERS + " (" +
                COL_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ORDER_USER + " INTEGER NOT NULL DEFAULT 1, " +
                COL_ORDER_DATE + " TEXT NOT NULL, " +
                COL_ORDER_TOTAL + " REAL NOT NULL, " +
                COL_ORDER_STATUS + " TEXT NOT NULL DEFAULT 'Pending', " +
                "FOREIGN KEY(" + COL_ORDER_USER + ") REFERENCES " +
                TABLE_USERS + "(" + COL_ID + ") ON DELETE CASCADE)";

        db.execSQL(sqlOrders);
    }


    // Create order items table
    private void createOrderItemsTable(SQLiteDatabase db) {

        String sqlOrderItems = "CREATE TABLE IF NOT EXISTS " +
                TABLE_ORDER_ITEMS + " (" +
                COL_ORDER_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ORDER_ITEM_ORDER_ID + " INTEGER NOT NULL, " +
                COL_ORDER_ITEM_MEAL_ID + " INTEGER NOT NULL, " +
                COL_ORDER_ITEM_QUANTITY + " INTEGER NOT NULL, " +
                COL_ORDER_ITEM_PRICE + " REAL NOT NULL, " +
                "FOREIGN KEY(" + COL_ORDER_ITEM_ORDER_ID + ") REFERENCES " +
                TABLE_USER_ORDERS + "(" + COL_ORDER_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY(" + COL_ORDER_ITEM_MEAL_ID + ") REFERENCES " +
                TABLE_MEALS + "(" + COL_MEAL_ID + "))";

        db.execSQL(sqlOrderItems);
    }


    // Create order ingredients table
    private void createOrderIngredientsTable(SQLiteDatabase db) {

        String sql = "CREATE TABLE IF NOT EXISTS " +
                TABLE_ORDER_INGREDIENTS + " (" +
                COL_ORDER_INGREDIENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_ORDER_INGREDIENT_ORDER_ID + " INTEGER NOT NULL, " +
                COL_ORDER_INGREDIENT_MEAL_ID + " INTEGER NOT NULL, " +
                COL_ORDER_INGREDIENT_MEAL_NAME + " TEXT NOT NULL, " +
                COL_ORDER_INGREDIENT_NAME + " TEXT NOT NULL, " +
                COL_ORDER_INGREDIENT_QUANTITY + " REAL NOT NULL, " +
                COL_ORDER_INGREDIENT_UNIT + " TEXT NOT NULL, " +
                COL_ORDER_INGREDIENT_PRICE + " REAL NOT NULL, " +
                "FOREIGN KEY(" + COL_ORDER_INGREDIENT_ORDER_ID + ") REFERENCES " +
                TABLE_USER_ORDERS + "(" + COL_ORDER_ID + ") ON DELETE CASCADE)";

        db.execSQL(sql);
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        // Version 1 -> Version 2: Create subjects table
        if (oldVersion < 2) {

            String sqlSubjects = "CREATE TABLE IF NOT EXISTS " +
                    TABLE_SUBJECTS + " (" +
                    COL_SUBJECTS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_NAME + " TEXT NOT NULL, " +
                    COL_CODE + " TEXT NOT NULL, " +
                    COL_TEACHER + " TEXT, " +
                    COL_DESCRIPTION + " TEXT, " +
                    COL_USER_ID + " INTEGER NOT NULL, " +
                    "FOREIGN KEY(" + COL_USER_ID + ") REFERENCES " +
                    TABLE_USERS + "(" + COL_ID + "))";

            db.execSQL(sqlSubjects);
        }

        // Version 2 -> Version 3: Create settings table
        if (oldVersion < 3) {

            String sqlSettings = "CREATE TABLE IF NOT EXISTS " +
                    TABLE_SETTINGS + " (" +
                    COL_SETTING_KEY + " TEXT PRIMARY KEY, " +
                    COL_SETTING_VALUE + " TEXT)";

            db.execSQL(sqlSettings);
        }

        // Version 3 -> Version 4: Add user_email column
        if (oldVersion < 4) {

            try {
                db.execSQL("ALTER TABLE " + TABLE_SETTINGS +
                        " ADD COLUMN " + COL_SETTING_USER +
                        " TEXT NOT NULL DEFAULT 'global'");
            } catch (Exception ignored) {
            }
        }

        // Version 4 -> Version 5: Create meals table
        if (oldVersion < 5) {
            createMealsTable(db);
        }

        // Version 5 -> Version 6: Create cart table
        if (oldVersion < 6) {
            createCartTable(db);
        }

        // Version 7 -> Version 8: Add nutrition columns
        if (oldVersion < 8) {

            try {
                db.execSQL("ALTER TABLE " + TABLE_MEALS +
                        " ADD COLUMN " + COL_CALORIES +
                        " INTEGER DEFAULT 1284");
            } catch (Exception ignored) {
            }

            try {
                db.execSQL("ALTER TABLE " + TABLE_MEALS +
                        " ADD COLUMN " + COL_FAT_PERCENT +
                        " INTEGER DEFAULT 29");
            } catch (Exception ignored) {
            }

            try {
                db.execSQL("ALTER TABLE " + TABLE_MEALS +
                        " ADD COLUMN " + COL_PROTEIN_PERCENT +
                        " INTEGER DEFAULT 65");
            } catch (Exception ignored) {
            }

            try {
                db.execSQL("ALTER TABLE " + TABLE_MEALS +
                        " ADD COLUMN " + COL_CARB_PERCENT +
                        " INTEGER DEFAULT 85");
            } catch (Exception ignored) {
            }
        }

        // Version 8 -> Version 9: Create orders tables
        if (oldVersion < 9) {
            createOrdersTable(db);
            createOrderItemsTable(db);
        }

        // Version 9 -> Version 10: Add meal_id to cart table
        if (oldVersion < 10) {

            try {
                db.execSQL("ALTER TABLE " + TABLE_CART +
                        " ADD COLUMN " + COL_CART_MEAL_ID +
                        " INTEGER DEFAULT 0");
            } catch (Exception ignored) {
            }
        }

        // Version 11 -> Version 12: Add meal type columns
        if (oldVersion < 12) {

            try {
                db.execSQL("ALTER TABLE " + TABLE_MEALS +
                        " ADD COLUMN " + COL_MEAL_FOR_SALE +
                        " INTEGER NOT NULL DEFAULT 1");
            } catch (Exception ignored) {
            }

            try {
                db.execSQL("ALTER TABLE " + TABLE_MEALS +
                        " ADD COLUMN " + COL_MEAL_HAS_RECIPE +
                        " INTEGER NOT NULL DEFAULT 0");
            } catch (Exception ignored) {
            }

            try {
                db.execSQL("ALTER TABLE " + TABLE_MEALS +
                        " ADD COLUMN " + COL_MEAL_SERVINGS +
                        " INTEGER NOT NULL DEFAULT 2");
            } catch (Exception ignored) {
            }
        }

        // Version 14 -> Version 15: Ensure recipe ingredients table exists
        if (oldVersion < 15) {
            createRecipeIngredientsTable(db);
        }

        // Version 15 -> Version 16: Add recipe ingredient cart columns
        if (oldVersion < 16) {

            try {
                db.execSQL("ALTER TABLE " + TABLE_CART +
                        " ADD COLUMN " + COL_CART_IS_INGREDIENT +
                        " INTEGER DEFAULT 0");
            } catch (Exception ignored) {
            }

            try {
                db.execSQL("ALTER TABLE " + TABLE_CART +
                        " ADD COLUMN " + COL_CART_INGREDIENT_NAME +
                        " TEXT");
            } catch (Exception ignored) {
            }

            try {
                db.execSQL("ALTER TABLE " + TABLE_CART +
                        " ADD COLUMN " + COL_CART_INGREDIENT_QTY +
                        " REAL DEFAULT 0");
            } catch (Exception ignored) {
            }

            try {
                db.execSQL("ALTER TABLE " + TABLE_CART +
                        " ADD COLUMN " + COL_CART_UNIT +
                        " TEXT");
            } catch (Exception ignored) {
            }
        }

        // Version 16 -> Version 17: Add price to recipe_ingredients table
        if (oldVersion < 17) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_RECIPE_INGREDIENTS +
                        " ADD COLUMN " + COL_RECIPE_INGREDIENT_PRICE +
                        " REAL DEFAULT 0.0");
            } catch (Exception ignored) {
            }
        }

        // Version 17 -> Version 18: Create order ingredients table
        if (oldVersion < 18) {
            createOrderIngredientsTable(db);
        }

        // Version 18 -> Version 19: Migrate settings table to use user_id foreign key
        if (oldVersion < 19) {
            try {
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_SETTINGS);
            } catch (Exception ignored) {}
            createSettingsTable(db);
        }

        // Version 19 -> Version 20: Migrate cart and user_orders tables to use user_id foreign key
        if (oldVersion < 20) {
            try {
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
            } catch (Exception ignored) {}
            createCartTable(db);
            try {
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_ORDERS);
            } catch (Exception ignored) {}
            createOrdersTable(db);
        }

        // Version 20 -> Version 21: Add day_of_week to meals table
        if (oldVersion < 21) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_MEALS +
                        " ADD COLUMN " + COL_MEAL_DAY +
                        " TEXT DEFAULT 'MONDAY'");
            } catch (Exception ignored) {}
        }

        // Version 21 -> Version 22: Add date_str to meals table
        if (oldVersion < 22) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_MEALS +
                        " ADD COLUMN " + COL_MEAL_DATE +
                        " TEXT DEFAULT ''");
            } catch (Exception ignored) {}
        }

        // Version 22 -> Version 23: Add cooking_steps to meals table & pantry table
        if (oldVersion < 23) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_MEALS +
                        " ADD COLUMN " + COL_MEAL_INSTRUCTIONS +
                        " TEXT DEFAULT ''");
            } catch (Exception ignored) {}
            createPantryTable(db);
        }

        // Version 23 -> Version 24: Create pantry table
        if (oldVersion < 24) {
            createPantryTable(db);
        }
    }
}
