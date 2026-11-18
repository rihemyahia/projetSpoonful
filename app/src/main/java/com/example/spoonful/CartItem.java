
package com.example.spoonful;

public class CartItem {

    private int id;
    private String name;
    private double price;
    private String imageName;
    private int quantity;

    public CartItem(int id, String name, double price,
                    String imageName, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imageName = imageName;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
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

    public double getTotalPrice() {
        return price * quantity;
    }
}
