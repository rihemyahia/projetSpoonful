
package com.example.spoonful.Model;

public class Order {

    private int id;
    private String email;
    private String date;
    private double totalPrice;
    private String status;

    public Order(int id, String email, String date, double totalPrice, String status) {
        this.id = id;
        this.email = email;
        this.date = date;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getDate() {
        return date;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
