package com.restaurant.service;

import com.restaurant.db.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Displays top-selling dishes based on MySQL order_items records.
 */
public class BestSellerManager {

    public void displayBestSellers() {
        String sql = "SELECT oi.item_id, oi.item_name, oi.category_name, f.price, "
                + "SUM(oi.quantity) AS total_sold "
                + "FROM order_items oi "
                + "JOIN orders o ON oi.order_id = o.order_id "
                + "JOIN food_items f ON oi.item_id = f.item_id "
                + "WHERE o.status <> 'CANCELLED' "
                + "GROUP BY oi.item_id, oi.item_name, oi.category_name, f.price "
                + "ORDER BY total_sold DESC LIMIT 5";

        System.out.println("\n===========================================================================");
        System.out.println("                      TOP BEST-SELLING FOOD ITEMS                          ");
        System.out.println("===========================================================================");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            boolean hasRows = false;
            int rank = 1;
            System.out.printf(" %-4s | %-5s | %-24s | %-13s | %-10s | %-8s%n",
                    "Rank", "ID", "Item Name", "Category", "Price", "Sold");
            System.out.println("---------------------------------------------------------------------------");

            while (rs.next()) {
                hasRows = true;
                System.out.printf(" #%-3d | %-5d | %-24s | %-13s | Rs. %6.2f | %-8d%n",
                        rank++,
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        rs.getString("category_name"),
                        rs.getDouble("price"),
                        rs.getInt("total_sold"));
            }

            if (!hasRows) {
                System.out.println("  No active orders placed yet. Place an order to see Best Sellers!");
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not fetch best sellers: " + e.getMessage());
        }
        System.out.println("===========================================================================");
    }
}