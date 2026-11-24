package com.example.spoonful.persistance;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.spoonful.Model.Order;
import com.example.spoonful.Model.OrderItem;
import com.example.spoonful.Model.CartItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderPersistant {

    private final DatabaseHelper dbHelper;

    public OrderPersistant(Context context) {
        dbHelper = new DatabaseHelper(context);
    }


    // Insert an order containing only normal meals
    public long insertOrder(String email, List<OrderItem> items) {

        return insertOrder(email, items, new ArrayList<CartItem>());
    }


    // Insert an order containing meals and recipe ingredients
    // Returns the order ID if successful, -1 otherwise
    public long insertOrder(
            String email,
            List<OrderItem> items,
            List<CartItem> ingredients) {

        boolean hasMeals = items != null && !items.isEmpty();
        boolean hasIngredients = ingredients != null && !ingredients.isEmpty();

        if (!hasMeals && !hasIngredients) {
            return -1;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        long orderId = -1;

        db.beginTransaction();

        try {

            // 1. Calculate the complete order total
            double totalPrice = 0;

            // Normal meal prices
            if (items != null) {
                for (OrderItem item : items) {
                    totalPrice += item.getQuantity() * item.getUnitPrice();
                }
            }

            // Ingredient prices
            if (ingredients != null) {
                for (CartItem ingredient : ingredients) {
                    totalPrice += ingredient.getPrice();
                }
            }


            // 2. Ensure user email exists in users table to satisfy foreign key constraint
            String targetEmail = getValidUserEmail(db, email);

            String date = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()
            ).format(new Date());

            ContentValues orderValues = new ContentValues();

            orderValues.put("user_email", targetEmail);
            orderValues.put("order_date", date);
            orderValues.put("total_price", totalPrice);
            orderValues.put("status", "Pending");

            orderId = db.insert("user_orders", null, orderValues);

            if (orderId == -1) {
                throw new Exception("Error inserting order");
            }


            // 3. Insert normal meals into order_items
            if (items != null) {

                for (OrderItem item : items) {

                    ContentValues itemValues = new ContentValues();

                    itemValues.put("order_id", orderId);
                    itemValues.put("meal_id", item.getMealId());
                    itemValues.put("quantity", item.getQuantity());
                    itemValues.put("unit_price", item.getUnitPrice());

                    long result = db.insert(
                            "order_items",
                            null,
                            itemValues
                    );

                    if (result == -1) {
                        throw new Exception("Error inserting order item");
                    }
                }
            }


            // 4. Insert recipe ingredients into order_ingredients
            if (ingredients != null) {

                for (CartItem ingredient : ingredients) {

                    String mName = ingredient.getMealName();
                    if (mName == null || mName.trim().isEmpty()) {
                        mName = "Recipe";
                    }

                    String iName = ingredient.getIngredientName();
                    if (iName == null || iName.trim().isEmpty()) {
                        iName = ingredient.getName();
                    }
                    if (iName == null || iName.trim().isEmpty()) {
                        iName = "Ingredient";
                    }

                    String iUnit = ingredient.getUnit();
                    if (iUnit == null) {
                        iUnit = "";
                    }

                    ContentValues ingredientValues = new ContentValues();

                    ingredientValues.put("order_id", orderId);
                    ingredientValues.put("meal_id", ingredient.getMealId());
                    ingredientValues.put("meal_name", mName);
                    ingredientValues.put("ingredient_name", iName);
                    ingredientValues.put("quantity", ingredient.getIngredientQty() > 0 ? ingredient.getIngredientQty() : 1);
                    ingredientValues.put("unit", iUnit);
                    ingredientValues.put("price", ingredient.getPrice());

                    long result = db.insert(
                            "order_ingredients",
                            null,
                            ingredientValues
                    );

                    if (result == -1) {
                        throw new Exception("Error inserting order ingredient");
                    }
                }
            }


            // 5. Confirm transaction
            db.setTransactionSuccessful();

        } catch (Exception e) {

            e.printStackTrace();
            orderId = -1;

        } finally {

            db.endTransaction();
        }

        return orderId;
    }

    private String getValidUserEmail(SQLiteDatabase db, String userEmail) {
        if (userEmail != null && !userEmail.trim().isEmpty()) {
            Cursor uCursor = db.rawQuery("SELECT email FROM users WHERE email = ?", new String[]{userEmail.trim()});
            if (uCursor.moveToFirst()) {
                String foundEmail = uCursor.getString(0);
                uCursor.close();
                return foundEmail;
            }
            uCursor.close();
        }

        Cursor cursor = db.rawQuery("SELECT email FROM users LIMIT 1", null);
        if (cursor.moveToFirst()) {
            String existingEmail = cursor.getString(0);
            cursor.close();
            return existingEmail;
        }
        cursor.close();

        ContentValues userValues = new ContentValues();
        userValues.put("nom", "Guest");
        userValues.put("prenom", "User");
        userValues.put("email", "guest@spoonful.com");
        userValues.put("password", "guest123");
        db.insertWithOnConflict("users", null, userValues, SQLiteDatabase.CONFLICT_IGNORE);

        return "guest@spoonful.com";
    }


    // Retrieve all orders
    public List<Order> getOrderHistory(String email) {

        List<Order> orders = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM user_orders ORDER BY order_date DESC",
                null
        );

        if (cursor.moveToFirst()) {

            do {

                Order order = new Order(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("user_email")),
                        cursor.getString(cursor.getColumnIndexOrThrow("order_date")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("total_price")),
                        cursor.getString(cursor.getColumnIndexOrThrow("status"))
                );

                orders.add(order);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return orders;
    }


    // Retrieve the normal meals belonging to one order
    public List<OrderItem> getOrderItems(int orderId) {

        List<OrderItem> items = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT order_items.order_id, order_items.meal_id, " +
                        "order_items.quantity, order_items.unit_price, meals.name " +
                        "FROM order_items " +
                        "INNER JOIN meals ON order_items.meal_id = meals.id " +
                        "WHERE order_items.order_id = ?",
                new String[]{String.valueOf(orderId)}
        );

        if (cursor.moveToFirst()) {

            do {

                OrderItem item = new OrderItem(
                        cursor.getInt(cursor.getColumnIndexOrThrow("order_id")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("meal_id")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("quantity")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("unit_price")),
                        cursor.getString(cursor.getColumnIndexOrThrow("name"))
                );

                items.add(item);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return items;
    }


    // Retrieve recipe ingredients belonging to one order
    public List<CartItem> getOrderIngredients(int orderId) {

        List<CartItem> ingredients = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM order_ingredients WHERE order_id = ?",
                new String[]{String.valueOf(orderId)}
        );

        if (cursor.moveToFirst()) {

            do {

                CartItem ingredient = new CartItem(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("meal_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("meal_name")),
                        cursor.getString(cursor.getColumnIndexOrThrow("ingredient_name")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("quantity")),
                        cursor.getString(cursor.getColumnIndexOrThrow("unit")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("price")),
                        null,
                        1,
                        true
                );

                ingredients.add(ingredient);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return ingredients;
    }


    // Update the status of an order
    public boolean updateOrderStatus(int orderId, String status) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("status", status);

        int result = db.update(
                "user_orders",
                values,
                "id = ?",
                new String[]{String.valueOf(orderId)}
        );

        return result > 0;
    }
}
