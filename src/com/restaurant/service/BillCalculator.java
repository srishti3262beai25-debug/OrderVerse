package com.restaurant.service;

import com.restaurant.model.Coupon;

/**
 * Calculates subtotal, coupon discounts, GST, and final payable bill.
 */
public class BillCalculator {
    public static final double GST_RATE = 0.05;

    public double calculateSubtotal(Cart cart) {
        return cart.getSubtotal();
    }

    public double calculateDiscount(double subtotal, Coupon coupon) {
        if (coupon == null) {
            return 0.0;
        }
        return coupon.calculateDiscount(subtotal);
    }

    public double calculateTax(double taxableAmount) {
        if (taxableAmount <= 0) {
            return 0.0;
        }
        return taxableAmount * GST_RATE;
    }

    public double calculateFinalAmount(double subtotal, double discount) {
        double taxable = subtotal - discount;
        if (taxable < 0) {
            taxable = 0;
        }
        return taxable + calculateTax(taxable);
    }
}