package com.restaurant.service;

import com.restaurant.db.DatabaseConnection;
import com.restaurant.model.Coupon;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Loads and validates discount coupons from the MySQL coupons table.
 */
public class CouponManager {

    public ArrayList<Coupon> getActiveCoupons() {
        ArrayList<Coupon> list = new ArrayList<Coupon>();
        String sql = "SELECT * FROM coupons WHERE is_active = TRUE ORDER BY min_order_amount ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Coupon(
                        rs.getString("coupon_code"),
                        rs.getString("discount_type"),
                        rs.getDouble("discount_value"),
                        rs.getDouble("min_order_amount"),
                        String.valueOf(rs.getDate("valid_until")),
                        rs.getBoolean("is_active")));
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not fetch coupons: " + e.getMessage());
        }
        return list;
    }

    public void displayAvailableCoupons() {
        ArrayList<Coupon> coupons = getActiveCoupons();
        System.out.println("\n--- AVAILABLE COUPONS ---");
        if (coupons.isEmpty()) {
            System.out.println("  No active coupons available.");
            return;
        }
        for (Coupon c : coupons) {
            String offerText = "PERCENT".equalsIgnoreCase(c.getDiscountType())
                    ? c.getDiscountValue() + "% OFF"
                    : "Rs. " + c.getDiscountValue() + " OFF";
            System.out.printf("  %-12s -> %-12s (Min Order: Rs. %.2f | Valid till: %s)%n",
                    c.getCouponCode(), offerText, c.getMinOrderAmount(), c.getValidUntil());
        }
    }

    public Coupon validateCoupon(String code, double subtotal) {
        if (code == null || code.trim().isEmpty()) {
            System.out.println("[Error] Coupon code cannot be empty.");
            return null;
        }

        String sql = "SELECT * FROM coupons WHERE UPPER(coupon_code) = UPPER(?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("[Invalid Coupon] Coupon code '" + code.trim() + "' does not exist.");
                    return null;
                }

                Coupon coupon = new Coupon(
                        rs.getString("coupon_code"),
                        rs.getString("discount_type"),
                        rs.getDouble("discount_value"),
                        rs.getDouble("min_order_amount"),
                        String.valueOf(rs.getDate("valid_until")),
                        rs.getBoolean("is_active"));

                if (!coupon.isActive()) {
                    System.out.println("[Invalid Coupon] This coupon is currently inactive.");
                    return null;
                }

                LocalDate expiry = LocalDate.parse(coupon.getValidUntil());
                if (expiry.isBefore(LocalDate.now())) {
                    System.out.println("[Expired Coupon] Coupon '" + coupon.getCouponCode()
                            + "' expired on " + coupon.getValidUntil() + ".");
                    return null;
                }

                if (subtotal < coupon.getMinOrderAmount()) {
                    System.out.printf("[Coupon Not Applicable] Minimum order of Rs. %.2f required (your subtotal is Rs. %.2f).%n",
                            coupon.getMinOrderAmount(), subtotal);
                    return null;
                }

                return coupon;
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not validate coupon: " + e.getMessage());
        }
        return null;
    }
}