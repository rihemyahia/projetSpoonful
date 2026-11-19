package com.example.spoonful.Model;

import java.util.Locale;

public class CartItem {

    private int id;                 // Cart row ID
    private int mealId;             // Meal/Recipe ID
    private String mealName;        // Associated Meal/Recipe Name (e.g., "Mushroom Risotto")
    private String ingredientName;  // Ingredient Name (e.g., "Arborio rice") (null for regular meals)
    private double ingredientQty;   // Calculated ingredient quantity (e.g., 200.0)
    private String unit;            // Unit (e.g., "g", "cup")
    private double price;           // Price per unit (0 for free recipe ingredients)
    private String imageName;       // Image resource name
    private int quantity;           // Quantity multiplier for regular meals
    private boolean isIngredient;   // True if this cart item is a recipe ingredient

    public CartItem(int id, int mealId, String mealName, String ingredientName,
                    double ingredientQty, String unit, double price,
                    String imageName, int quantity, boolean isIngredient) {
        this.id = id;
        this.mealId = mealId;
        this.mealName = mealName;
        this.ingredientName = ingredientName;
        this.ingredientQty = ingredientQty;
        this.unit = unit;
        this.price = price;
        this.imageName = imageName;
        this.quantity = quantity;
        this.isIngredient = isIngredient;
    }

    // Constructor for regular meals
    public CartItem(int id, int mealId, String name, double price, String imageName, int quantity) {
        this(id, mealId, name, null, 0, null, price, imageName, quantity, false);
    }

    public int getId() {
        return id;
    }

    public int getMealId() {
        return mealId;
    }

    public String getMealName() {
        return mealName != null ? mealName : "";
    }

    public String getName() {
        return isIngredient && ingredientName != null ? ingredientName : mealName;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public double getIngredientQty() {
        return ingredientQty;
    }

    public String getUnit() {
        return unit != null ? unit : "";
    }

    public double getPrice() {
        return price;
    }

    public String getImageName() {
        return imageName;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isIngredient() {
        return isIngredient;
    }

    public double getTotalPrice() {
        return price * quantity;
    }

    public String getFormattedQuantityText() {
        if (!isIngredient) {
            return String.valueOf(quantity);
        }
        String qtyStr;
        if (ingredientQty == (long) ingredientQty) {
            qtyStr = String.valueOf((long) ingredientQty);
        } else {
            qtyStr = String.format(Locale.getDefault(), "%.2f", ingredientQty);
        }
        return qtyStr + " " + getUnit();
    }
}
