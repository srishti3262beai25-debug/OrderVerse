package com.restaurant.service;

import com.restaurant.db.DatabaseConnection;
import com.restaurant.model.Customer;
import com.restaurant.model.FoodItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Recommends available food items based on popularity and category preference.
 * Never recommends unavailable or out-of-stock items.
 */
public class RecommendationManager {

    public void displayRecommendations(Customer customer, String preferredCategory) {
        ArrayList<FoodItem> recommended = new ArrayList<FoodItem>();

        if (preferredCategory != null && !preferredCategory.trim().isEmpty()) {
            recommended = getAvailableItemsByCategory(preferredCategory.trim());
            Menu.printTable("RECOMMENDED AVAILABLE ITEMS IN " + preferredCategory.toUpperCase(), recommended);
            return;
        }

        // If logged-in customer has previous orders, recommend from their most ordered category
        String favCategory = customer != null ? findCustomerTopCategory(customer.getCustomerId()) : null;
        if (favCategory != null) {
            recommended = getAvailableItemsByCategory(favCategory);
            Menu.printTable("RECOMMENDED FOR YOU (BASED ON YOUR FAVOURITE: " + favCategory.toUpperCase() + ")", recommended);
        }

        // Also show popular available items overall
        ArrayList<FoodItem> popular = getPopularAvailableItems();
        Menu.printTable("POPULAR AVAILABLE DISHES TODAY", popular);
    }

    private String findCustomerTopCategory(int customerId) {
        String sql = "SELECT oi.category_name, SUM(oi.quantity) AS qty "
                + "FROM order_items oi JOIN orders o ON oi.order_id = o.order_id "
                + "WHERE o.customer_id = ? AND o.status <> 'CANCELLED' "
                + "GROUP BY oi.category_name ORDER BY qty DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("category_name");
                }
            }
        } catch (SQLException e) {
            // Fall back to general popular items
        }
        return null;
    }

    private ArrayList<FoodItem> getAvailableItemsByCategory(String categoryName) {
        ArrayList<FoodItem> list = new ArrayList<FoodItem>();
        String sql = "SELECT f.item_id, f.name, f.category_id, c.category_name, f.price, "
                + "f.is_available, i.stock_quantity "
                + "FROM food_items f "
                + "JOIN categories c ON f.category_id = c.category_id "
                + "JOIN inventory i ON f.item_id = i.item_id "
                + "WHERE LOWER(c.category_name) = LOWER(?) "
                + "AND f.is_available = TRUE AND i.stock_quantity > 0 "
                + "ORDER BY f.item_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, categoryName);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new FoodItem(
                            rs.getInt("item_id"),
                            rs.getString("name"),
                            rs.getInt("category_id"),
                            rs.getString("category_name"),
                            rs.getDouble("price"),
                            rs.getInt("stock_quantity"),
                            rs.getBoolean("is_available")));
                }
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not load category recommendations: " + e.getMessage());
        }
        return list;
    }

    private ArrayList<FoodItem> getPopularAvailableItems() {
        ArrayList<FoodItem> list = new ArrayList<FoodItem>();
        String sql = "SELECT f.item_id, f.name, f.category_id, c.category_name, f.price, "
                + "f.is_available, i.stock_quantity, COALESCE(SUM(oi.quantity), 0) AS sold_count "
                + "FROM food_items f "
                + "JOIN categories c ON f.category_id = c.category_id "
                + "JOIN inventory i ON f.item_id = i.item_id "
                + "LEFT JOIN order_items oi ON f.item_id = oi.item_id "
                + "WHERE f.is_available = TRUE AND i.stock_quantity > 0 "
                + "GROUP BY f.item_id, f.name, f.category_id, c.category_name, f.price, f.is_available, i.stock_quantity "
                + "ORDER BY sold_count DESC, f.item_id ASC LIMIT 5";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new FoodItem(
                        rs.getInt("item_id"),
                        rs.getString("name"),
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getDouble("price"),
                        rs.getInt("stock_quantity"),
                        rs.getBoolean("is_available")));
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not load popular items: " + e.getMessage());
        }
        return list;
    }
}