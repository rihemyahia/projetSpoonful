
package com.example.spoonful.persistance;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.spoonful.Model.User;
import com.example.spoonful.PasswordUtils;
import com.example.spoonful.SessionManager;

import java.util.Locale;

public class UserPersistant {

    private final DatabaseHelper dbHelper;
    private final Context context;

    public UserPersistant(Context context) {
        dbHelper = new DatabaseHelper(context);
        this.context = context;
    }

    // Get the real user ID using the email
    private int getUserId(String email) {

        if (email == null || email.trim().isEmpty()) {
            SessionManager sm = new SessionManager(context);
            email = sm.getEmail();
        }

        if (email == null || email.trim().isEmpty()) {
            return -1;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        int userId = -1;

        try {
            cursor = db.rawQuery(
                    "SELECT " + DatabaseHelper.COL_ID +
                            " FROM " + DatabaseHelper.TABLE_USERS +
                            " WHERE LOWER(" + DatabaseHelper.COL_EMAIL + ") = ? LIMIT 1",
                    new String[]{email.trim().toLowerCase(Locale.ROOT)}
            );

            if (cursor.moveToFirst()) {
                userId = cursor.getInt(0);
            }

        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return userId;
    }

    // Save a setting linked to a user ID
    private void putUserSetting(SQLiteDatabase db, int userId,
                                String key, String value) {

        if (userId == -1) {
            return;
        }

        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.COL_SETTING_KEY, key);
        cv.put(DatabaseHelper.COL_SETTING_USER, userId);
        cv.put(DatabaseHelper.COL_SETTING_VALUE, value);

        db.insertWithOnConflict(
                DatabaseHelper.TABLE_SETTINGS,
                null,
                cv,
                SQLiteDatabase.CONFLICT_REPLACE
        );
    }

    // Retrieve a setting belonging to a user
    private String getUserSettingValue(String email, String key) {

        int userId = getUserId(email);

        if (userId == -1) {
            return null;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        String value = null;

        try {
            cursor = db.rawQuery(
                    "SELECT " + DatabaseHelper.COL_SETTING_VALUE +
                            " FROM " + DatabaseHelper.TABLE_SETTINGS +
                            " WHERE " + DatabaseHelper.COL_SETTING_KEY + " = ? AND " +
                            DatabaseHelper.COL_SETTING_USER + " = ?",
                    new String[]{key, String.valueOf(userId)}
            );

            if (cursor.moveToFirst()) {
                value = cursor.getString(0);
            }

        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return value;
    }

    // Save user location
    public void saveUserLocation(String email, double latitude,
                                 double longitude, String adresse) {

        int userId = getUserId(email);

        if (userId == -1) {
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            putUserSetting(db, userId, "user_latitude",
                    String.valueOf(latitude));

            putUserSetting(db, userId, "user_longitude",
                    String.valueOf(longitude));

            putUserSetting(db, userId, "user_address", adresse);

        } finally {
            db.close();
        }
    }

    public void saveUserLocation(double latitude, double longitude,
                                 String adresse) {
        saveUserLocation(null, latitude, longitude, adresse);
    }

    public String getUserAddress(String email) {
        return getUserSettingValue(email, "user_address");
    }

    public String getUserAddress() {
        return getUserAddress(null);
    }

    public double getUserLatitude(String email) {
        String value = getUserSettingValue(email, "user_latitude");

        if (value != null) {
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException ignored) {
            }
        }

        return 0.0;
    }

    public double getUserLatitude() {
        return getUserLatitude(null);
    }

    public double getUserLongitude(String email) {
        String value = getUserSettingValue(email, "user_longitude");

        if (value != null) {
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException ignored) {
            }
        }

        return 0.0;
    }

    public double getUserLongitude() {
        return getUserLongitude(null);
    }

    // Find a user using email
    public User findByEmail(String email) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        User user = null;

        try {
            cursor = db.rawQuery(
                    "SELECT " + DatabaseHelper.COL_NOM + ", " +
                            DatabaseHelper.COL_PRENOM + ", " +
                            DatabaseHelper.COL_EMAIL + ", " +
                            DatabaseHelper.COL_PASSWORD +
                            " FROM " + DatabaseHelper.TABLE_USERS +
                            " WHERE LOWER(" + DatabaseHelper.COL_EMAIL +
                            ") = ? LIMIT 1",
                    new String[]{email.trim().toLowerCase(Locale.ROOT)}
            );

            if (cursor.moveToFirst()) {
                user = new User(
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3)
                );
            }

        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return user;
    }

    // Add a user
    public long ajouterUser(User user) {

        ContentValues cv = new ContentValues();

        cv.put(DatabaseHelper.COL_NOM, user.getNom());
        cv.put(DatabaseHelper.COL_PRENOM, user.getPrenom());
        cv.put(DatabaseHelper.COL_EMAIL, user.getEmail());

        String hashedPassword =
                PasswordUtils.hashPassword(user.getPassword());

        cv.put(DatabaseHelper.COL_PASSWORD, hashedPassword);

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            return db.insert(DatabaseHelper.TABLE_USERS, null, cv);
        } finally {
            db.close();
        }
    }

    // Check if onboarding is completed
    public boolean isOnboardingDone(String email) {
        String value = getUserSettingValue(email, "onboarding_done");
        return "true".equals(value);
    }

    public boolean isOnboardingDone() {
        return isOnboardingDone(null);
    }

    // Save onboarding status
    public void setOnboardingDone(String email) {

        int userId = getUserId(email);

        if (userId == -1) {
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            putUserSetting(db, userId, "onboarding_done", "true");
        } finally {
            db.close();
        }
    }

    public void setOnboardingDone() {
        setOnboardingDone(null);
    }

    // Check if email already exists
    public boolean emailExiste(String email) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        boolean exists = false;

        try {
            cursor = db.rawQuery(
                    "SELECT 1 FROM " + DatabaseHelper.TABLE_USERS +
                            " WHERE LOWER(" + DatabaseHelper.COL_EMAIL +
                            ") = ? LIMIT 1",
                    new String[]{email.trim().toLowerCase(Locale.ROOT)}
            );

            exists = cursor.moveToFirst();

        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return exists;
    }

    // Save allergies
    public void saveUserAllergies(String email, String allergies) {

        int userId = getUserId(email);

        if (userId == -1) return;

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            putUserSetting(db, userId, "user_allergies", allergies);
        } finally {
            db.close();
        }
    }

    public void saveUserAllergies(String allergies) {
        saveUserAllergies(null, allergies);
    }

    // Save dietary preferences
    public void saveUserDietary(String email, String dietary) {

        int userId = getUserId(email);

        if (userId == -1) return;

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            putUserSetting(db, userId, "user_dietary", dietary);
        } finally {
            db.close();
        }
    }

    public void saveUserDietary(String dietary) {
        saveUserDietary(null, dietary);
    }

    // Save user goals
    public void saveUserGoals(String email, String goals) {

        int userId = getUserId(email);

        if (userId == -1) return;

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        try {
            putUserSetting(db, userId, "user_goals", goals);
        } finally {
            db.close();
        }
    }

    public void saveUserGoals(String goals) {
        saveUserGoals(null, goals);
    }

    // Retrieve allergies
    public String getUserAllergies(String email) {
        return getUserSettingValue(email, "user_allergies");
    }

    public String getUserAllergies() {
        return getUserAllergies(null);
    }

    // Retrieve dietary preferences
    public String getUserDietary(String email) {
        return getUserSettingValue(email, "user_dietary");
    }

    public String getUserDietary() {
        return getUserDietary(null);
    }

    // Retrieve user goals
    public String getUserGoals(String email) {
        return getUserSettingValue(email, "user_goals");
    }

    public String getUserGoals() {
        return getUserGoals(null);
    }

    public void saveNutritionProfile(String email, String age, String sex,
                                     String heightCm, String weightKg,
                                     String activityLevel) {
        int userId = getUserId(email);
        if (userId == -1) return;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            putUserSetting(db, userId, "nutrition_age", age);
            putUserSetting(db, userId, "nutrition_sex", sex);
            putUserSetting(db, userId, "nutrition_height_cm", heightCm);
            putUserSetting(db, userId, "nutrition_weight_kg", weightKg);
            putUserSetting(db, userId, "nutrition_activity", activityLevel);
        } finally {
            db.close();
        }
    }

    public void saveNutritionWeight(String email, String weightKg) {
        int userId = getUserId(email);
        if (userId == -1) return;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            putUserSetting(db, userId, "nutrition_weight_kg", weightKg);
        } finally {
            db.close();
        }
    }

    public String getNutritionSetting(String email, String key) {
        return getUserSettingValue(email, key);
    }

    // Check whether the user has completed their profile
    public boolean isUserConfigured(String email) {

        String address = getUserAddress(email);
        String allergies = getUserAllergies(email);

        return address != null && !address.isEmpty()
                && allergies != null && !allergies.isEmpty();
    }
}
