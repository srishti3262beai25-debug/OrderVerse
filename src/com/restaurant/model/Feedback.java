package com.restaurant.model;

/**
 * Represents customer feedback for an order or food item.
 */
public class Feedback {
    private int feedbackId;
    private int customerId;
    private String customerName;
    private String orderId;
    private int itemId;
    private String itemName;
    private int rating;
    private String message;
    private String createdAt;

    public Feedback(int customerId, String orderId, int itemId, int rating, String message) {
        this.customerId = customerId;
        this.orderId = orderId;
        this.itemId = itemId;
        this.rating = rating;
        this.message = message;
    }

    public Feedback(int feedbackId, int customerId, String customerName, String orderId,
                    int itemId, String itemName, int rating, String message, String createdAt) {
        this.feedbackId = feedbackId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.orderId = orderId;
        this.itemId = itemId;
        this.itemName = itemName;
        this.rating = rating;
        this.message = message;
        this.createdAt = createdAt;
    }

    public int getFeedbackId() { return feedbackId; }
    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getOrderId() { return orderId; }
    public int getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public int getRating() { return rating; }
    public String getMessage() { return message; }
    public String getCreatedAt() { return createdAt; }
}