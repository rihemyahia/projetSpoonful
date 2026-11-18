package com.example.spoonful;

import android.content.Context;

public class Meal {
    private int id;
    private String name;
    private double price;
    private double rating;
    private String imageName;
    private String ingredients;
    private String dietType;

    public Meal(int id, String name, double price, double rating, String imageName, String ingredients, String dietType) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.rating = rating;
        this.imageName = imageName;
        this.ingredients = ingredients;
        this.dietType = dietType;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public double getRating() { return rating; }
    public String getImageName() { return imageName; }
    public String getIngredients() { return ingredients; }
    public String getDietType() { return dietType; }

    // Dynamically resolves the drawable ID from the saved string name
    public int getImageResourceId(Context context) {
        if (imageName == null || imageName.isEmpty()) {
            return R.drawable.ic_launcher_background; // Fallback placeholder
        }
        int resId = context.getResources().getIdentifier(imageName, "drawable", context.getPackageName());
        return resId != 0 ? resId : R.drawable.ic_launcher_background;
    }
}