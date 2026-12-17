package com.restaurant.service;

import com.restaurant.db.DatabaseConnection;
import com.restaurant.model.Inventory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Manages food item inventory in MySQL: checks stock, reduces stock on order,
 * and restores stock when an eligible order is cancelled.
 */
public class StockManager {

    public int getAvailableStock(int itemId) {
        String sql = "SELECT stock_quantity FROM inventory WHERE item_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, itemId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock_quantity");
                }
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not read stock: " + e.getMessage());
        }
        return 0;
    }

    public boolean hasEnoughStock(int itemId, int requestedQuantity) {
        return requestedQuantity > 0 && getAvailableStock(itemId) >= requestedQuantity;
    }

    public synchronized boolean reduceStock(int itemId, int quantity) {
        String updateStockSql = "UPDATE inventory SET stock_quantity = stock_quantity - ? "
                + "WHERE item_id = ? AND stock_quantity >= ?";
        String syncAvailabilitySql = "UPDATE food_items f JOIN inventory i ON f.item_id = i.item_id "
                + "SET f.is_available = (i.stock_quantity > 0) WHERE f.item_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stockStmt = conn.prepareStatement(updateStockSql);
             PreparedStatement availStmt = conn.prepareStatement(syncAvailabilitySql)) {

            stockStmt.setInt(1, quantity);
            stockStmt.setInt(2, itemId);
            stockStmt.setInt(3, quantity);
            int rows = stockStmt.executeUpdate();

            if (rows > 0) {
                availStmt.setInt(1, itemId);
                availStmt.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not reduce stock: " + e.getMessage());
        }
        return false;
    }

    public synchronized boolean restoreStock(int itemId, int quantity) {
        String updateStockSql = "UPDATE inventory SET stock_quantity = stock_quantity + ? WHERE item_id = ?";
        String syncAvailabilitySql = "UPDATE food_items f JOIN inventory i ON f.item_id = i.item_id "
                + "SET f.is_available = (i.stock_quantity > 0) WHERE f.item_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stockStmt = conn.prepareStatement(updateStockSql);
             PreparedStatement availStmt = conn.prepareStatement(syncAvailabilitySql)) {

            stockStmt.setInt(1, quantity);
            stockStmt.setInt(2, itemId);
            int rows = stockStmt.executeUpdate();

            if (rows > 0) {
                availStmt.setInt(1, itemId);
                availStmt.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not restore stock: " + e.getMessage());
        }
        return false;
    }

    public ArrayList<Inventory> getAllInventory() {
        ArrayList<Inventory> list = new ArrayList<Inventory>();
        String sql = "SELECT i.item_id, f.name, i.stock_quantity, i.last_updated "
                + "FROM inventory i JOIN food_items f ON i.item_id = f.item_id ORDER BY i.item_id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Inventory(
                        rs.getInt("item_id"),
                        rs.getString("name"),
                        rs.getInt("stock_quantity"),
                        String.valueOf(rs.getTimestamp("last_updated"))));
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not fetch inventory: " + e.getMessage());
        }
        return list;
    }
}