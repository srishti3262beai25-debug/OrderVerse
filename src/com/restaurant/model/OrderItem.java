package com.restaurant.model;

/**
 * Represents a line item belonging to a placed order.
 */
public class OrderItem {
    private int orderItemId;
    private String orderId;
    private int foodItemId;
    private String itemName;
    private String categoryName;
    private double unitPrice;
    private int quantity;
    private double totalPrice;

    public OrderItem(int foodItemId, String itemName, String categoryName,
                     double unitPrice, int quantity) {
        this.foodItemId = foodItemId;
        this.itemName = itemName;
        this.categoryName = categoryName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.totalPrice = unitPrice * quantity;
    }

    public OrderItem(int orderItemId, String orderId, int foodItemId, String itemName,
                     String categoryName, double unitPrice, int quantity, double totalPrice) {
        this.orderItemId = orderItemId;
        this.orderId = orderId;
        this.foodItemId = foodItemId;
        this.itemName = itemName;
        this.categoryName = categoryName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
    }

    public int getOrderItemId() { return orderItemId; }
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public int getFoodItemId() { return foodItemId; }
    public String getItemName() { return itemName; }
    public String getCategoryName() { return categoryName; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
}