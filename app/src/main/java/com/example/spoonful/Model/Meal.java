package com.example.spoonful.Model;

import android.content.Context;

import com.example.spoonful.R;

public class Meal {

    private int id;
    private boolean forSale;
    private boolean hasRecipe;
    private int originalServings;

    private String name;
    private double price;
    private double rating;
    private String imageName;
    private String ingredients;
    private String dietType;
    private String dayOfWeek;
    private String dateStr;
    private String instructions;

    private int calories;
    private int fatPercent;
    private int proteinPercent;
    private int carbPercent;


    public Meal(int id, String name, double price, double rating,
                String imageName, String ingredients, String dietType,
                String dayOfWeek, String dateStr, String instructions,
                int calories, int fatPercent, int proteinPercent,
                int carbPercent, boolean forSale, boolean hasRecipe,
                int originalServings) {

        this.id = id;
        this.name = name;
        this.price = price;
        this.rating = rating;
        this.imageName = imageName;
        this.ingredients = ingredients;
        this.dietType = dietType;
        this.dayOfWeek = dayOfWeek != null ? dayOfWeek : "MONDAY";
        this.dateStr = dateStr != null ? dateStr : "";
        this.instructions = instructions != null ? instructions : "";
        this.calories = calories;
        this.fatPercent = fatPercent;
        this.proteinPercent = proteinPercent;
        this.carbPercent = carbPercent;
        this.forSale = forSale;
        this.hasRecipe = hasRecipe;
        this.originalServings = originalServings;
    }

    public Meal(int id, String name, double price, double rating,
                String imageName, String ingredients, String dietType,
                String dayOfWeek, String dateStr,
                int calories, int fatPercent, int proteinPercent,
                int carbPercent, boolean forSale, boolean hasRecipe,
                int originalServings) {

        this(id, name, price, rating, imageName, ingredients, dietType, dayOfWeek, dateStr, "",
                calories, fatPercent, proteinPercent, carbPercent, forSale, hasRecipe, originalServings);
    }


    // Getters

    public int getId() {
        return id;
    }

    public boolean isForSale() {
        return forSale;
    }

    public boolean hasRecipe() {
        return hasRecipe;
    }

    public int getOriginalServings() {
        return originalServings;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public double getRating() {
        return rating;
    }

    public String getImageName() {
        return imageName;
    }

    public String getIngredients() {
        return ingredients;
    }

    public String getDietType() {
        return dietType;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public String getDateStr() {
        return dateStr;
    }

    public String getInstructions() {
        return instructions != null ? instructions : "";
    }

    public int getCalories() {
        return calories;
    }

    public int getFatPercent() {
        return fatPercent;
    }

    public int getProteinPercent() {
        return proteinPercent;
    }

    public int getCarbPercent() {
        return carbPercent;
    }


    // Dynamically resolves the drawable ID from the saved string name
    public int getImageResourceId(Context context) {

        if (imageName == null || imageName.isEmpty()) {
            return R.drawable.ic_launcher_background;
        }

        int resId = context.getResources().getIdentifier(
                imageName,
                "drawable",
                context.getPackageName()
        );

        return resId != 0 ? resId : R.drawable.ic_launcher_background;
    }
}
