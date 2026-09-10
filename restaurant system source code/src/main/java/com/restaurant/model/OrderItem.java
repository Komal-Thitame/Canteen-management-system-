package com.restaurant.model;

public class OrderItem {
    private int orderItemId;
    private int orderId;
    private int fId;
    private int quantity;
    private double price;
    private String foodName; // Helper field for UI and receipt rendering

    public OrderItem() {}

    public OrderItem(int orderItemId, int orderId, int fId, int quantity, double price) {
        this.orderItemId = orderItemId;
        this.orderId = orderId;
        this.fId = fId;
        this.quantity = quantity;
        this.price = price;
    }

    public OrderItem(int orderItemId, int orderId, int fId, String foodName, int quantity, double price) {
        this.orderItemId = orderItemId;
        this.orderId = orderId;
        this.fId = fId;
        this.foodName = foodName;
        this.quantity = quantity;
        this.price = price;
    }

    public int getOrderItemId() { return orderItemId; }
    public void setOrderItemId(int orderItemId) { this.orderItemId = orderItemId; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getfId() { return fId; }
    public void setfId(int fId) { this.fId = fId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }
}
