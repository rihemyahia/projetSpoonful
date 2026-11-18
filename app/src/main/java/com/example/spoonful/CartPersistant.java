
package com.example.spoonful;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

public class CartPersistant {

    private final DatabaseHelper dbHelper;

    public CartPersistant(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    // Add a meal to the user's cart
    public void addToCart(String email, String name, double price,
                          String imageName, int quantity) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_CART_USER, email);
        values.put(DatabaseHelper.COL_CART_MEAL_NAME, name);
        values.put(DatabaseHelper.COL_CART_PRICE, price);
        values.put(DatabaseHelper.COL_CART_IMAGE, imageName);
        values.put(DatabaseHelper.COL_CART_QUANTITY, quantity);

        db.insert(DatabaseHelper.TABLE_CART, null, values);

        db.close();
    }

    // Get all cart items belonging to one user
    public List<CartItem> getCartItems(String email) {

        List<CartItem> cartItems = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                DatabaseHelper.TABLE_CART,
                null,
                DatabaseHelper.COL_CART_USER + " = ?",
                new String[]{email},
                null,
                null,
                DatabaseHelper.COL_CART_ID + " DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_ID));

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_MEAL_NAME));

                double price = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_PRICE));

                String imageName = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_IMAGE));

                int quantity = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CART_QUANTITY));

                cartItems.add(new CartItem(id, name, price, imageName, quantity));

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

    // Empty the cart of one user
    public void clearCart(String email) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.delete(
                DatabaseHelper.TABLE_CART,
                DatabaseHelper.COL_CART_USER + " = ?",
                new String[]{email}
        );

        db.close();
    }
}
