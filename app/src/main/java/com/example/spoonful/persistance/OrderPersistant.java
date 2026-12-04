package com.example.spoonful.persistance;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.spoonful.Model.Order;
import com.example.spoonful.Model.OrderItem;
import com.example.spoonful.Model.CartItem;
import com.example.spoonful.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderPersistant {

    private final DatabaseHelper dbHelper;
    private final Context context;

    public OrderPersistant(Context context) {
        dbHelper = new DatabaseHelper(context);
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

            int userId = getUserId(db, email);

            String date = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()
            ).format(new Date());

            ContentValues orderValues = new ContentValues();

            orderValues.put("user_id", userId);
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


    // Retrieve all orders
    public List<Order> getOrderHistory(String email) {

        List<Order> orders = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        int userId = getUserId(db, email);

        Cursor cursor = db.rawQuery(
                "SELECT * FROM user_orders WHERE user_id = ? OR user_id = 1 ORDER BY order_date DESC",
                new String[]{String.valueOf(userId)}
        );

        if (cursor.moveToFirst()) {

            do {

                String orderEmail = email != null ? email : "user@spoonful.com";
                Order order = new Order(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        orderEmail,
                        cursor.getString(cursor.getColumnIndexOrThrow("order_date")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("total_price")),
                        cursor.getString(cursor.getColumnIndexOrThrow("status"))
                );

                orders.add(order);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return orders;
    }

    public List<Order> getOrdersForUserOnDate(String email, String datePrefix) {
        List<Order> orders = new ArrayList<>();
        if (email == null || email.trim().isEmpty() || datePrefix == null) return orders;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor userCursor = db.rawQuery("SELECT " + DatabaseHelper.COL_ID + " FROM "
                + DatabaseHelper.TABLE_USERS + " WHERE LOWER(" + DatabaseHelper.COL_EMAIL
                + ") = ? LIMIT 1", new String[]{email.trim().toLowerCase(Locale.ROOT)});
        int userId = userCursor.moveToFirst() ? userCursor.getInt(0) : -1;
        userCursor.close();
        if (userId == -1) {
            db.close();
            return orders;
        }
        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_USER_ORDERS
                        + " WHERE " + DatabaseHelper.COL_ORDER_USER + " = ? AND "
                        + DatabaseHelper.COL_ORDER_DATE + " LIKE ? ORDER BY "
                        + DatabaseHelper.COL_ORDER_DATE + " DESC",
                new String[]{String.valueOf(userId), datePrefix + "%"});
        while (cursor.moveToNext()) {
            orders.add(new Order(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ORDER_ID)),
                    email, cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ORDER_DATE)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ORDER_TOTAL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ORDER_STATUS))));
        }
        cursor.close();
        db.close();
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
        db.close();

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
        db.close();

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

        db.close();

        return result > 0;
    }
}
