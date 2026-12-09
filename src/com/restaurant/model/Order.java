package com.restaurant.model;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

/**
 * Represents a customer order, its billing summary, and live status.
 */
public class Order implements Comparable<Order> {
    public static final String STATUS_PLACED = "PLACED";
    public static final String STATUS_PREPARING = "PREPARING";
    public static final String STATUS_READY = "READY";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private String orderId;
    private int customerId;
    private String customerName;
    private ArrayList<OrderItem> items;
    private double subtotal;
    private String couponCode;
    private double discountAmount;
    private double taxAmount;
    private double finalAmount;
    private String paymentMethod;
    private String transactionId;
    private String paymentDetails;
    private String status;
    private String orderTime;
    private long timestamp;

    public Order(String orderId, int customerId, String customerName,
                 ArrayList<OrderItem> items, double subtotal, String couponCode,
                 double discountAmount, double taxAmount, double finalAmount,
                 String paymentMethod, String transactionId, String paymentDetails) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.items = new ArrayList<OrderItem>(items);
        this.subtotal = subtotal;
        this.couponCode = couponCode;
        this.discountAmount = discountAmount;
        this.taxAmount = taxAmount;
        this.finalAmount = finalAmount;
        this.paymentMethod = paymentMethod;
        this.transactionId = transactionId;
        this.paymentDetails = paymentDetails;
        this.status = STATUS_PLACED;
        this.timestamp = System.currentTimeMillis();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy hh:mm a");
        this.orderTime = sdf.format(new Date(this.timestamp));
    }

    // Constructor used when loading existing orders from MySQL
    public Order(String orderId, int customerId, String customerName,
                 ArrayList<OrderItem> items, double subtotal, String couponCode,
                 double discountAmount, double taxAmount, double finalAmount,
                 String paymentMethod, String transactionId,
                 String status, String orderTime, long timestamp) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.items = items != null ? items : new ArrayList<OrderItem>();
        this.subtotal = subtotal;
        this.couponCode = couponCode;
        this.discountAmount = discountAmount;
        this.taxAmount = taxAmount;
        this.finalAmount = finalAmount;
        this.paymentMethod = paymentMethod;
        this.transactionId = transactionId;
        this.paymentDetails = "Saved in Database";
        this.status = status;
        this.orderTime = orderTime;
        this.timestamp = timestamp;
    }

    public synchronized void setStatus(String status) {
        this.status = status;
    }

    public synchronized String getStatus() {
        return this.status;
    }

    public String getOrderId() { return orderId; }
    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public ArrayList<OrderItem> getItems() { return items; }
    public double getSubtotal() { return subtotal; }
    public String getCouponCode() { return couponCode; }
    public double getDiscountAmount() { return discountAmount; }
    public double getTaxAmount() { return taxAmount; }
    public double getFinalAmount() { return finalAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getTransactionId() { return transactionId; }
    public String getPaymentDetails() { return paymentDetails; }
    public String getOrderTime() { return orderTime; }
    public long getTimestamp() { return timestamp; }

    @Override
    public int compareTo(Order other) {
        if (this.timestamp < other.timestamp) return 1;
        if (this.timestamp > other.timestamp) return -1;
        return 0;
    }
}