package com.example.spoonful.persistance;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.spoonful.Model.User;
import com.example.spoonful.PasswordUtils;

public class UserPersistant {

    private final DatabaseHelper dbHelper;

    public UserPersistant(Context contexte) {
        dbHelper = new DatabaseHelper(contexte);
    }

    // Save location linked to user_email column in TABLE_SETTINGS
    public void saveUserLocation(String email, double latitude, double longitude, String adresse) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String targetEmail = (email != null && !email.trim().isEmpty()) ? email.trim().toLowerCase() : "global";

        putUserSetting(db, targetEmail, "user_latitude", String.valueOf(latitude));
        putUserSetting(db, targetEmail, "user_longitude", String.valueOf(longitude));
        putUserSetting(db, targetEmail, "user_address", adresse);

        // Also save globally as fallback
        if (!"global".equals(targetEmail)) {
            putUserSetting(db, "global", "user_latitude", String.valueOf(latitude));
            putUserSetting(db, "global", "user_longitude", String.valueOf(longitude));
            putUserSetting(db, "global", "user_address", adresse);
        }

        db.close();
    }

    public void saveUserLocation(double latitude, double longitude, String adresse) {
        saveUserLocation(null, latitude, longitude, adresse);
    }

    private void putUserSetting(SQLiteDatabase db, String userEmail, String key, String value) {
        try {
            ContentValues cv = new ContentValues();
            cv.put(DatabaseHelper.COL_SETTING_KEY, key);
            cv.put(DatabaseHelper.COL_SETTING_USER, userEmail);
            cv.put(DatabaseHelper.COL_SETTING_VALUE, value);
            db.insertWithOnConflict(DatabaseHelper.TABLE_SETTINGS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        } catch (Exception e) {
            try {
                ContentValues cv = new ContentValues();
                cv.put(DatabaseHelper.COL_SETTING_KEY, key);
                cv.put(DatabaseHelper.COL_SETTING_VALUE, value);
                db.insertWithOnConflict(DatabaseHelper.TABLE_SETTINGS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
            } catch (Exception ignored) {}
        }
    }

    public String getUserAddress(String email) {
        String val = getUserSettingValue(email, "user_address");
        return val != null ? val : getUserSettingValue("global", "user_address");
    }

    public String getUserAddress() {
        return getUserAddress(null);
    }

    public double getUserLatitude(String email) {
        String val = getUserSettingValue(email, "user_latitude");
        if (val == null) val = getUserSettingValue("global", "user_latitude");
        if (val != null) {
            try { return Double.parseDouble(val); } catch (Exception ignored) {}
        }
        return 0.0;
    }

    public double getUserLatitude() {
        return getUserLatitude(null);
    }

    public double getUserLongitude(String email) {
        String val = getUserSettingValue(email, "user_longitude");
        if (val == null) val = getUserSettingValue("global", "user_longitude");
        if (val != null) {
            try { return Double.parseDouble(val); } catch (Exception ignored) {}
        }
        return 0.0;
    }

    public double getUserLongitude() {
        return getUserLongitude(null);
    }

    private String getUserSettingValue(String email, String key) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String targetEmail = (email != null && !email.trim().isEmpty()) ? email.trim().toLowerCase() : "global";
        Cursor cursor = db.rawQuery(
                "SELECT " + DatabaseHelper.COL_SETTING_VALUE +
                        " FROM " + DatabaseHelper.TABLE_SETTINGS +
                        " WHERE " + DatabaseHelper.COL_SETTING_KEY + " = ? AND " +
                        DatabaseHelper.COL_SETTING_USER + " = ?",
                new String[]{key, targetEmail}
        );
        String value = null;
        if (cursor.moveToFirst()) {
            value = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return value;
    }

    // Find a user using email
    public User findByEmail(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + DatabaseHelper.COL_NOM + ", " +
                        DatabaseHelper.COL_PRENOM + ", " +
                        DatabaseHelper.COL_EMAIL + ", " +
                        DatabaseHelper.COL_PASSWORD +
                        " FROM " + DatabaseHelper.TABLE_USERS +
                        " WHERE " + DatabaseHelper.COL_EMAIL + " = ? LIMIT 1",
                new String[]{email}
        );

        User user = null;

        if (cursor.moveToFirst()) {
            user = new User(
                    cursor.getString(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3)
            );
        }

        cursor.close();
        db.close();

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

        long id = db.insert(DatabaseHelper.TABLE_USERS, null, cv);

        db.close();

        return id;
    }

    // Check if onboarding is completed
    public boolean isOnboardingDone() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + DatabaseHelper.COL_SETTING_VALUE +
                        " FROM " + DatabaseHelper.TABLE_SETTINGS +
                        " WHERE " + DatabaseHelper.COL_SETTING_KEY + " = ?",
                new String[]{"onboarding_done"}
        );

        boolean done = false;

        if (cursor.moveToFirst()) {
            done = "true".equals(cursor.getString(0));
        }

        cursor.close();
        db.close();

        return done;
    }

    // Save onboarding status
    public void setOnboardingDone() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues cv = new ContentValues();

        cv.put(DatabaseHelper.COL_SETTING_KEY, "onboarding_done");
        cv.put(DatabaseHelper.COL_SETTING_USER, "global");
        cv.put(DatabaseHelper.COL_SETTING_VALUE, "true");

        db.insertWithOnConflict(
                DatabaseHelper.TABLE_SETTINGS,
                null,
                cv,
                SQLiteDatabase.CONFLICT_REPLACE
        );

        db.close();
    }

    // Check if email already exists
    public boolean emailExiste(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT 1 FROM " + DatabaseHelper.TABLE_USERS +
                        " WHERE " + DatabaseHelper.COL_EMAIL + " = ? LIMIT 1",
                new String[]{email}
        );

        boolean exists = cursor.moveToFirst();

        cursor.close();
        db.close();

        return exists;
    }
    public void saveUserAllergies(String email, String allergies) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String targetEmail = (email != null && !email.trim().isEmpty()) ? email.trim().toLowerCase() : "global";
        putUserSetting(db, targetEmail, "user_allergies", allergies);
        db.close();
    }
    public void saveUserAllergies(String allergies) {
        saveUserAllergies(null, allergies);
    }

    public void saveUserDietary(String email, String dietary) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String targetEmail = (email != null && !email.trim().isEmpty()) ? email.trim().toLowerCase() : "global";
        putUserSetting(db, targetEmail, "user_dietary", dietary);
        db.close();
    }
    public void saveUserDietary(String dietary) {
        saveUserDietary(null, dietary);
    }

    public void saveUserGoals(String email, String goals) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String targetEmail = (email != null && !email.trim().isEmpty()) ? email.trim().toLowerCase() : "global";
        putUserSetting(db, targetEmail, "user_goals", goals);
        db.close();
    }
    public void saveUserGoals(String goals) {
        saveUserGoals(null, goals);
    }

    public String getUserAllergies(String email) {
        String val = getUserSettingValue(email, "user_allergies");
        return val != null ? val : getUserSettingValue("global", "user_allergies");
    }
    public String getUserAllergies() {
        return getUserAllergies(null);
    }

    public String getUserDietary(String email) {
        String val = getUserSettingValue(email, "user_dietary");
        return val != null ? val : getUserSettingValue("global", "user_dietary");
    }

    public String getUserGoals(String email) {
        String val = getUserSettingValue(email, "user_goals");
        return val != null ? val : getUserSettingValue("global", "user_goals");
    }

    public boolean isUserConfigured(String email) {
        String address = getUserAddress(email);
        String allergies = getUserAllergies(email);
        return address != null && !address.isEmpty() && allergies != null && !allergies.isEmpty();
    }

}
