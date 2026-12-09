package com.restaurant.service;

import com.restaurant.db.DatabaseConnection;
import com.restaurant.model.Category;
import com.restaurant.model.FoodItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Filters food menu items by category from MySQL.
 */
public class CategoryFilter {

    public void showCategories(Menu menu) {
        ArrayList<Category> categories = menu.getAllCategories();
        System.out.println("\n--- FOOD CATEGORIES ---");
        for (Category c : categories) {
            System.out.println("  " + c.getCategoryId() + ". " + c.getCategoryName() + " - " + c.getDescription());
        }
    }

    public void filterByCategoryId(int categoryId) {
        ArrayList<FoodItem> results = new ArrayList<FoodItem>();
        String categoryName = "Category #" + categoryId;

        String sql = "SELECT f.item_id, f.name, f.category_id, c.category_name, f.price, "
                + "f.is_available, COALESCE(i.stock_quantity, 0) AS stock_quantity "
                + "FROM food_items f "
                + "JOIN categories c ON f.category_id = c.category_id "
                + "LEFT JOIN inventory i ON f.item_id = i.item_id "
                + "WHERE f.category_id = ? ORDER BY f.item_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, categoryId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    categoryName = rs.getString("category_name");
                    results.add(new FoodItem(
                            rs.getInt("item_id"),
                            rs.getString("name"),
                            rs.getInt("category_id"),
                            categoryName,
                            rs.getDouble("price"),
                            rs.getInt("stock_quantity"),
                            rs.getBoolean("is_available")));
                }
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not filter category: " + e.getMessage());
        }

        Menu.printTable("CATEGORY: " + categoryName.toUpperCase(), results);
    }
}