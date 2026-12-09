package com.restaurant.service;

import com.restaurant.db.DatabaseConnection;
import com.restaurant.model.Category;
import com.restaurant.model.FoodItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Retrieves food items, categories, and live stock availability from MySQL.
 */
public class Menu {
    private HashMap<Integer, FoodItem> itemMap = new HashMap<Integer, FoodItem>();
    private ArrayList<FoodItem> itemList = new ArrayList<FoodItem>();

    public void loadFromDatabase() {
        itemMap.clear();
        itemList.clear();

        String sql = "SELECT f.item_id, f.name, f.category_id, c.category_name, f.price, "
                + "f.is_available, COALESCE(i.stock_quantity, 0) AS stock_quantity "
                + "FROM food_items f "
                + "JOIN categories c ON f.category_id = c.category_id "
                + "LEFT JOIN inventory i ON f.item_id = i.item_id "
                + "ORDER BY f.item_id ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                FoodItem item = new FoodItem(
                        rs.getInt("item_id"),
                        rs.getString("name"),
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getDouble("price"),
                        rs.getInt("stock_quantity"),
                        rs.getBoolean("is_available"));
                itemMap.put(item.getId(), item);
                itemList.add(item);
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not load menu from MySQL: " + e.getMessage());
        }
    }

    public ArrayList<Category> getAllCategories() {
        ArrayList<Category> categories = new ArrayList<Category>();
        String sql = "SELECT * FROM categories ORDER BY category_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                categories.add(new Category(
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getString("description")));
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not load categories: " + e.getMessage());
        }
        return categories;
    }

    public FoodItem getItem(int id) {
        loadFromDatabase();
        return itemMap.get(id);
    }

    public void displayAllItems() {
        loadFromDatabase();
        printTable("ALL FOOD MENU ITEMS", itemList);
    }

    public void displayAvailableItems() {
        loadFromDatabase();
        ArrayList<FoodItem> available = new ArrayList<FoodItem>();
        for (FoodItem item : itemList) {
            if (item.isAvailable()) {
                available.add(item);
            }
        }
        printTable("AVAILABLE FOOD ITEMS", available);
    }

    public void displayUnavailableItems() {
        loadFromDatabase();
        ArrayList<FoodItem> unavailable = new ArrayList<FoodItem>();
        for (FoodItem item : itemList) {
            if (!item.isAvailable()) {
                unavailable.add(item);
            }
        }
        printTable("UNAVAILABLE / OUT OF STOCK ITEMS", unavailable);
    }

    public static void printTable(String title, ArrayList<FoodItem> items) {
        System.out.println("\n=================================================================================");
        System.out.println("  " + title);
        System.out.println("=================================================================================");
        if (items.isEmpty()) {
            System.out.println("  No food items found in this view.");
            System.out.println("=================================================================================");
            return;
        }
        System.out.printf(" %-5s | %-24s | %-13s | %-10s | %-16s%n",
                "ID", "Item Name", "Category", "Price", "Status");
        System.out.println("---------------------------------------------------------------------------------");
        for (FoodItem item : items) {
            System.out.printf(" %-5d | %-24s | %-13s | Rs. %6.2f | %-16s%n",
                    item.getId(), item.getName(), item.getCategoryName(),
                    item.getPrice(), item.getStatusLabel());
        }
        System.out.println("=================================================================================");
    }
}