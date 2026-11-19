
package com.example.spoonful.persistance;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.spoonful.Model.Order;
import com.example.spoonful.Model.OrderItem;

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

    // Insert an order and all its items
    // Returns the order ID if successful, -1 otherwise
    public long insertOrder(String email, List<OrderItem> items) {

        if (items == null || items.isEmpty()) {
            return -1;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        long orderId = -1;

        db.beginTransaction();

        try {

            double totalPrice = 0;

            for (OrderItem item : items) {
                totalPrice += item.getQuantity() * item.getUnitPrice();
            }

            String date = new SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()
            ).format(new Date());

            ContentValues orderValues = new ContentValues();

            orderValues.put("user_email", email);
            orderValues.put("order_date", date);
            orderValues.put("total_price", totalPrice);
            orderValues.put("status", "Pending");

            orderId = db.insert("user_orders", null, orderValues);

            if (orderId == -1) {
                return -1;
            }

            for (OrderItem item : items) {

                ContentValues itemValues = new ContentValues();

                itemValues.put("order_id", orderId);
                itemValues.put("meal_id", item.getMealId());
                itemValues.put("quantity", item.getQuantity());
                itemValues.put("unit_price", item.getUnitPrice());

                long result = db.insert("order_items", null, itemValues);

                if (result == -1) {
                    throw new Exception("Error inserting order item");
                }
            }

            db.setTransactionSuccessful();

        } catch (Exception e) {

            e.printStackTrace();
            orderId = -1;

        } finally {
            db.endTransaction();
        }

        return orderId;
    }

    // Retrieve all orders belonging to one user
    public List<Order> getOrderHistory(String email) {

        List<Order> orders = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM user_orders WHERE user_email = ? ORDER BY order_date DESC",
                new String[]{email}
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

    // Retrieve the meals belonging to one order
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
