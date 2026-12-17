package com.restaurant.payment;

/**
 * Simulated UPI payment (GPay, PhonePe, Paytm).
 */
public class UpiPayment extends Payment {
    private String upiId;

    public UpiPayment(double amount, String upiId) {
        super(amount, "UPI");
        this.upiId = upiId;
    }

    @Override
    public boolean processPayment() {
        if (upiId == null || !upiId.contains("@") || upiId.trim().length() < 5) {
            System.out.println("[Payment Failed] Invalid UPI ID! Example: name@okaxis");
            return false;
        }
        return true;
    }

    @Override
    public String getDetails() {
        return "UPI ID: " + upiId;
    }
}