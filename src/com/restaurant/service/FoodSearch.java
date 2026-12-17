package com.restaurant.service;

import com.restaurant.db.DatabaseConnection;
import com.restaurant.model.FoodItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Searches food items by ID or name using MySQL queries.
 */
public class FoodSearch {

    public void searchById(int itemId) {
        ArrayList<FoodItem> results = new ArrayList<FoodItem>();
        String sql = "SELECT f.item_id, f.name, f.category_id, c.category_name, f.price, "
                + "f.is_available, COALESCE(i.stock_quantity, 0) AS stock_quantity "
                + "FROM food_items f "
                + "JOIN categories c ON f.category_id = c.category_id "
                + "LEFT JOIN inventory i ON f.item_id = i.item_id "
                + "WHERE f.item_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, itemId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    results.add(new FoodItem(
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
            System.out.println("[Database Error] Search by ID failed: " + e.getMessage());
        }

        Menu.printTable("SEARCH RESULT FOR ID: " + itemId, results);
    }

    public void searchByName(String keyword) {
        ArrayList<FoodItem> results = new ArrayList<FoodItem>();
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("[Error] Search keyword cannot be empty.");
            return;
        }

        String sql = "SELECT f.item_id, f.name, f.category_id, c.category_name, f.price, "
                + "f.is_available, COALESCE(i.stock_quantity, 0) AS stock_quantity "
                + "FROM food_items f "
                + "JOIN categories c ON f.category_id = c.category_id "
                + "LEFT JOIN inventory i ON f.item_id = i.item_id "
                + "WHERE LOWER(f.name) LIKE LOWER(?) ORDER BY f.item_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + keyword.trim() + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(new FoodItem(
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
            System.out.println("[Database Error] Search by name failed: " + e.getMessage());
        }

        Menu.printTable("SEARCH RESULTS FOR: \"" + keyword.trim() + "\"", results);
    }
}