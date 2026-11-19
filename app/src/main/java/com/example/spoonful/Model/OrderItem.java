
package com.example.spoonful.Model;

public class
OrderItem {

    private int orderId;
    private int mealId;
    private int quantity;
    private double unitPrice;

    // Optional: used to display the meal name in order history
    private String mealName;

    public OrderItem(int orderId, int mealId, int quantity, double unitPrice) {
        this.orderId = orderId;
        this.mealId = mealId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public OrderItem(int orderId, int mealId, int quantity,
                     double unitPrice, String mealName) {
        this.orderId = orderId;
        this.mealId = mealId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.mealName = mealName;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getMealId() {
        return mealId;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public String getMealName() {
        return mealName;
    }

    public double getSubtotal() {
        return quantity * unitPrice;
    }
}
