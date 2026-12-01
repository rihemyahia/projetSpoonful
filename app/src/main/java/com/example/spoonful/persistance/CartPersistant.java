package com.example.spoonful.persistance;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.spoonful.Model.CartItem;
import com.example.spoonful.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class CartPersistant {

    private final DatabaseHelper dbHelper;
    private final Context context;

    public CartPersistant(Context context) {
        this.dbHelper = new DatabaseHelper(context);
        this.context = context;
    }

    private int getUserId(SQLiteDatabase db, String email) {
        if (email == null || email.trim().isEmpty()) {
            if (context != null) {
                try {
                    SessionManager sm = new SessionManager(context);
                    email = sm.getEmail();
                } catch (Exception ignored) {}
            }
        }
        if (email == null || email.trim().isEmpty()) {
            return 1;
        }
        Cursor cursor = db.rawQuery(
                "SELECT " + DatabaseHelper.COL_ID +
                        " FROM " + DatabaseHelper.TABLE_USERS +
                        " WHERE " + DatabaseHelper.COL_EMAIL + " = ? LIMIT 1",
                new String[]{email.trim().toLowerCase()}
        );
        int userId = 1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }
        cursor.close();
        return userId;
    }

    // Add a regular meal to the user's cart (increment quantity if already exists)
    public void addToCart(String email, int mealId, String name, double price,
                          String imageName, int quantity) {

        if (name == null) name = "Meal";
        if (imageName == null) imageName = "ic_logo";

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int userId = getUserId(db, email);

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_CART,
                new String[]{DatabaseHelper.COL_CART_ID, DatabaseHelper.COL_CART_QUANTITY},
                DatabaseHelper.COL_CART_USER + " = ? AND " + DatabaseHelper.COL_CART_MEAL_ID + " = ? AND (" +
                        DatabaseHelper.COL_CART_IS_INGREDIENT + " = 0 OR " + DatabaseHelper.COL_CART_IS_INGREDIENT + " IS NULL)",
                new String[]{String.valueOf(userId), String.valueOf(mealId)},
                null, null, null
        );

        if (cursor.moveToFirst()) {
            int existingId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_ID));
            int existingQuantity = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_QUANTITY));
            cursor.close();

            int newQuantity = existingQuantity + quantity;
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COL_CART_QUANTITY, newQuantity);
            db.update(
                    DatabaseHelper.TABLE_CART,
                    values,
                    DatabaseHelper.COL_CART_ID + " = ?",
                    new String[]{String.valueOf(existingId)}
            );
        } else {
            cursor.close();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.COL_CART_USER, userId);
            values.put(DatabaseHelper.COL_CART_MEAL_ID, mealId);
            values.put(DatabaseHelper.COL_CART_MEAL_NAME, name);
            values.put(DatabaseHelper.COL_CART_PRICE, price);
            values.put(DatabaseHelper.COL_CART_IMAGE, imageName);
            values.put(DatabaseHelper.COL_CART_QUANTITY, quantity);
            values.put(DatabaseHelper.COL_CART_IS_INGREDIENT, 0);

            db.insert(DatabaseHelper.TABLE_CART, null, values);
        }

        db.close();
    }

    // Add a recipe ingredient to the user's cart (grouping by recipe / mealName)
    public void addIngredientToCart(String email, int mealId, String mealName,
                                   String ingredientName, double qty, String unit,
                                   double price, String imageName) {

        if (mealName == null) mealName = "Recipe";
        if (ingredientName == null) ingredientName = "Ingredient";
        if (imageName == null) imageName = "ic_logo";

        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            int userId = getUserId(db, email);

            Cursor cursor = db.query(
                    DatabaseHelper.TABLE_CART,
                    new String[]{DatabaseHelper.COL_CART_ID, DatabaseHelper.COL_CART_INGREDIENT_QTY, DatabaseHelper.COL_CART_PRICE},
                    DatabaseHelper.COL_CART_USER + " = ? AND " +
                            DatabaseHelper.COL_CART_MEAL_ID + " = ? AND " +
                            DatabaseHelper.COL_CART_INGREDIENT_NAME + " = ? AND " +
                            DatabaseHelper.COL_CART_IS_INGREDIENT + " = 1",
                    new String[]{String.valueOf(userId), String.valueOf(mealId), ingredientName},
                    null, null, null
            );

            if (cursor.moveToFirst()) {
                int existingId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_ID));
                double existingQty = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_INGREDIENT_QTY));
                double existingPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_PRICE));
                cursor.close();

                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COL_CART_INGREDIENT_QTY, existingQty + qty);
                values.put(DatabaseHelper.COL_CART_PRICE, existingPrice + price);
                db.update(
                        DatabaseHelper.TABLE_CART,
                        values,
                        DatabaseHelper.COL_CART_ID + " = ?",
                        new String[]{String.valueOf(existingId)}
                );
            } else {
                cursor.close();
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COL_CART_USER, userId);
                values.put(DatabaseHelper.COL_CART_MEAL_ID, mealId);
                values.put(DatabaseHelper.COL_CART_MEAL_NAME, mealName);
                values.put(DatabaseHelper.COL_CART_PRICE, price);
                values.put(DatabaseHelper.COL_CART_IMAGE, imageName);
                values.put(DatabaseHelper.COL_CART_QUANTITY, 1);
                values.put(DatabaseHelper.COL_CART_IS_INGREDIENT, 1);
                values.put(DatabaseHelper.COL_CART_INGREDIENT_NAME, ingredientName);
                values.put(DatabaseHelper.COL_CART_INGREDIENT_QTY, qty);
                values.put(DatabaseHelper.COL_CART_UNIT, unit != null ? unit : "");

                db.insert(DatabaseHelper.TABLE_CART, null, values);
            }

            db.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Get all cart items belonging to one user
    public List<CartItem> getCartItems(String email) {

        List<CartItem> cartItems = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        int userId = getUserId(db, email);

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_CART,
                null,
                DatabaseHelper.COL_CART_USER + " = ? OR " + DatabaseHelper.COL_CART_USER + " = ?",
                new String[]{String.valueOf(userId), "1"},
                null,
                null,
                DatabaseHelper.COL_CART_ID + " ASC"
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_ID));

                int mealId = 0;
                try {
                    mealId = cursor.getInt(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_MEAL_ID));
                } catch (Exception ignored) {}

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_MEAL_NAME));

                double price = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_PRICE));

                String imageName = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_IMAGE));

                int quantity = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_QUANTITY));

                int isIngredient = 0;
                try {
                    isIngredient = cursor.getInt(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_IS_INGREDIENT));
                } catch (Exception ignored) {}

                String ingredientName = null;
                try {
                    ingredientName = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_INGREDIENT_NAME));
                } catch (Exception ignored) {}

                double ingredientQty = 0;
                try {
                    ingredientQty = cursor.getDouble(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_INGREDIENT_QTY));
                } catch (Exception ignored) {}

                String unit = null;
                try {
                    unit = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_UNIT));
                } catch (Exception ignored) {}

                cartItems.add(new CartItem(
                        id, mealId, name, ingredientName, ingredientQty, unit,
                        price, imageName, quantity, isIngredient == 1
                ));

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return cartItems;
    }

    // Update the quantity of a cart item
    public void updateQuantity(int id, int quantity) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_CART_QUANTITY, quantity);

        db.update(
                DatabaseHelper.TABLE_CART,
                values,
                DatabaseHelper.COL_CART_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();
    }

    // Remove one item from the cart
    public void removeFromCart(int id) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.delete(
                DatabaseHelper.TABLE_CART,
                DatabaseHelper.COL_CART_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();
    }

    // Remove all ingredients of a meal group from the cart
    public void removeRecipeGroupFromCart(String email, String mealName) {

        if (mealName == null) mealName = "Recipe";

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int userId = getUserId(db, email);

        db.delete(
                DatabaseHelper.TABLE_CART,
                "(" + DatabaseHelper.COL_CART_USER + " = ? OR " + DatabaseHelper.COL_CART_USER + " = 1) AND " +
                        DatabaseHelper.COL_CART_MEAL_NAME + " = ? AND " +
                        DatabaseHelper.COL_CART_IS_INGREDIENT + " = 1",
                new String[]{String.valueOf(userId), mealName}
        );

        db.close();
    }

    // Empty the cart of one user
    public void clearCart(String email) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int userId = getUserId(db, email);

        db.delete(
                DatabaseHelper.TABLE_CART,
                DatabaseHelper.COL_CART_USER + " = ? OR " + DatabaseHelper.COL_CART_USER + " = 1",
                new String[]{String.valueOf(userId)}
        );

        db.close();
    }
}
