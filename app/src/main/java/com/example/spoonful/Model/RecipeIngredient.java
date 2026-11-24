
package com.example.spoonful.Model;

public class RecipeIngredient {

    private int id;
    private Meal meal;
    private String name;
    private double quantity;
    private String unit;
    private double price;

    public RecipeIngredient(int id, Meal meal, String name,
                            double quantity, String unit, double price) {
        this.id = id;
        this.meal = meal;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.price = price;
    }

    public RecipeIngredient(int id, Meal meal, String name,
                            double quantity, String unit) {
        this(id, meal, name, quantity, unit, 0.0);
    }

    // Getters

    public int getId() {
        return id;
    }

    public Meal getMeal() {
        return meal;
    }

    public String getName() {
        return name;
    }

    public double getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }

    public double getPrice() {
        return price;
    }

    // Calculate quantity according to the number of people
    public double calculateQuantity(int newServings) {

        if (meal == null) {
            return quantity;
        }

        int originalServings = meal.getOriginalServings();

        if (originalServings <= 0) {
            return quantity;
        }

        return (quantity / originalServings) * newServings;
    }

    // Calculate price according to the number of people
    public double calculatePrice(int newServings) {

        if (meal == null) {
            return price;
        }

        int originalServings = meal.getOriginalServings();

        if (originalServings <= 0) {
            return price;
        }

        return (price / originalServings) * newServings;
    }
}
