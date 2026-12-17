package com.restaurant.payment;

/**
 * Simulated cash payment with change calculation.
 */
public class CashPayment extends Payment {
    private double cashGiven;
    private double change;

    public CashPayment(double amount, double cashGiven) {
        super(amount, "Cash");
        this.cashGiven = cashGiven;
    }

    @Override
    public boolean processPayment() {
        if (cashGiven >= amount) {
            this.change = cashGiven - amount;
            return true;
        }
        System.out.printf("[Payment Failed] Insufficient cash! Needed Rs. %.2f, got Rs. %.2f.%n",
                amount, cashGiven);
        return false;
    }

    @Override
    public String getDetails() {
        return String.format("Cash Given: Rs. %.2f | Change: Rs. %.2f", cashGiven, change);
    }
}