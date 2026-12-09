package com.restaurant.payment;

/**
 * Abstract parent class for all payment methods.
 * Demonstrates abstraction, inheritance, and polymorphism.
 */
public abstract class Payment {
    protected double amount;
    protected String method;
    protected String transactionId;

    public Payment(double amount, String method) {
        this.amount = amount;
        this.method = method;
        this.transactionId = "TXN" + (System.currentTimeMillis() % 100000);
    }

    public abstract boolean processPayment();
    public abstract String getDetails();

    public double getAmount() { return amount; }
    public String getMethod() { return method; }
    public String getTransactionId() { return transactionId; }
}