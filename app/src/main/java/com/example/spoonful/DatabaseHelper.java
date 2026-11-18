
package com.example.spoonful;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "gestion_comptes.db";
    public static final int DB_VERSION = 6;

    // Tables
    public static final String TABLE_CART = "cart";
    public static final String TABLE_USERS = "users";
    public static final String TABLE_SUBJECTS = "subjects";
    public static final String TABLE_SETTINGS = "settings";
    public static final String TABLE_MEALS = "meals";

    // General columns
    public static final String COL_ID = "id";

    // Settings columns
    public static final String COL_SETTING_KEY = "setting_key";
    public static final String COL_SETTING_USER = "user_email";
    public static final String COL_SETTING_VALUE = "setting_value";

    // Cart columns
    public static final String COL_CART_ID = "id";
    public static final String COL_CART_MEAL_NAME = "meal_name";
    public static final String COL_CART_PRICE = "price";
    public static final String COL_CART_IMAGE = "image_name";
    public static final String COL_CART_QUANTITY = "quantity";
    public static final String COL_CART_USER = "user_email";

    // Meal columns
    public static final String COL_MEAL_ID = "id";
    public static final String COL_MEAL_NAME = "name";
    public static final String COL_MEAL_PRICE = "price";
    public static final String COL_MEAL_RATING = "rating";
    public static final String COL_MEAL_IMAGE = "image_name";
    public static final String COL_MEAL_INGREDIENTS = "ingredients";
    public static final String COL_MEAL_DIET = "diet_type";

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

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // Table settings
        String sqlSettings = "CREATE TABLE " + TABLE_SETTINGS + " (" +
                COL_SETTING_KEY + " TEXT NOT NULL, " +
                COL_SETTING_USER + " TEXT NOT NULL DEFAULT 'global', " +
                COL_SETTING_VALUE + " TEXT, " +
                "PRIMARY KEY(" + COL_SETTING_KEY + ", " + COL_SETTING_USER + "))";

        db.execSQL(sqlSettings);

        // Table users
        String sql = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOM + " TEXT NOT NULL, " +
                COL_PRENOM + " TEXT NOT NULL, " +
                COL_EMAIL + " TEXT NOT NULL UNIQUE, " +
                COL_PASSWORD + " TEXT NOT NULL)";

        db.execSQL(sql);

        // Table subjects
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

        // Table meals
        createMealsTable(db);

        // Table cart
        createCartTable(db);
    }

    private void createMealsTable(SQLiteDatabase db) {

        String sqlMeals = "CREATE TABLE IF NOT EXISTS " + TABLE_MEALS + " (" +
                COL_MEAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MEAL_NAME + " TEXT, " +
                COL_MEAL_PRICE + " REAL, " +
                COL_MEAL_RATING + " REAL, " +
                COL_MEAL_IMAGE + " TEXT, " +
                COL_MEAL_INGREDIENTS + " TEXT, " +
                COL_MEAL_DIET + " TEXT)";

        db.execSQL(sqlMeals);
    }

    // Create cart table
    private void createCartTable(SQLiteDatabase db) {

        String sqlCart = "CREATE TABLE IF NOT EXISTS " + TABLE_CART + " (" +
                COL_CART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CART_USER + " TEXT NOT NULL, " +
                COL_CART_MEAL_NAME + " TEXT NOT NULL, " +
                COL_CART_PRICE + " REAL NOT NULL, " +
                COL_CART_IMAGE + " TEXT, " +
                COL_CART_QUANTITY + " INTEGER NOT NULL)";

        db.execSQL(sqlCart);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        // Version 1 -> Version 2: Create subjects table
        if (oldVersion < 2) {

            String sqlSubjects = "CREATE TABLE IF NOT EXISTS " + TABLE_SUBJECTS + " (" +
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

            String sqlSettings = "CREATE TABLE IF NOT EXISTS " + TABLE_SETTINGS + " (" +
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
    }
}
