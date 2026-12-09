package com.restaurant.model;

/**
 * Represents a discount coupon loaded from MySQL.
 */
public class Coupon {
    private String couponCode;
    private String discountType; // PERCENT or FLAT
    private double discountValue;
    private double minOrderAmount;
    private String validUntil;
    private boolean active;

    public Coupon(String couponCode, String discountType, double discountValue,
                  double minOrderAmount, String validUntil, boolean active) {
        this.couponCode = couponCode;
        this.discountType = discountType;
        this.discountValue = discountValue;
        this.minOrderAmount = minOrderAmount;
        this.validUntil = validUntil;
        this.active = active;
    }

    public String getCouponCode() { return couponCode; }
    public String getDiscountType() { return discountType; }
    public double getDiscountValue() { return discountValue; }
    public double getMinOrderAmount() { return minOrderAmount; }
    public String getValidUntil() { return validUntil; }
    public boolean isActive() { return active; }

    public double calculateDiscount(double subtotal) {
        if ("PERCENT".equalsIgnoreCase(discountType)) {
            return (subtotal * discountValue) / 100.0;
        }
        if (discountValue > subtotal) {
            return subtotal;
        }
        return discountValue;
    }
}