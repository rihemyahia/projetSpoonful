
package com.example.spoonful.Model;

public class RecipeIngredient {

    private int id;
    private Meal meal;
    private String name;
    private double quantity;
    private String unit;

    public RecipeIngredient(int id, Meal meal, String name,
                            double quantity, String unit) {
        this.id = id;
        this.meal = meal;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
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

    // Calculate quantity according to the number of people
    public double calculateQuantity(int newServings) {

        int originalServings = meal.getOriginalServings();

        if (originalServings <= 0) {
            return quantity;
        }

        return quantity * newServings / originalServings;
    }
}
