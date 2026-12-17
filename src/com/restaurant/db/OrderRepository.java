package com.restaurant.db;

import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;

/**
 * Handles all MySQL CRUD operations for orders, order items, and order history.
 */
public class OrderRepository {

    public boolean saveOrder(Order order) {
        String insertOrderSql = "INSERT INTO orders (order_id, customer_id, subtotal, coupon_code, "
                + "discount_amount, tax_amount, final_amount, payment_method, transaction_id, status, order_time) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String insertItemSql = "INSERT INTO order_items (order_id, item_id, item_name, category_name, "
                + "unit_price, quantity, total_price) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String insertHistorySql = "INSERT INTO order_history (order_id, customer_id, status, remarks) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement orderStmt = conn.prepareStatement(insertOrderSql);
                 PreparedStatement itemStmt = conn.prepareStatement(insertItemSql);
                 PreparedStatement historyStmt = conn.prepareStatement(insertHistorySql)) {

                orderStmt.setString(1, order.getOrderId());
                orderStmt.setInt(2, order.getCustomerId());
                orderStmt.setDouble(3, order.getSubtotal());
                orderStmt.setString(4, order.getCouponCode());
                orderStmt.setDouble(5, order.getDiscountAmount());
                orderStmt.setDouble(6, order.getTaxAmount());
                orderStmt.setDouble(7, order.getFinalAmount());
                orderStmt.setString(8, order.getPaymentMethod());
                orderStmt.setString(9, order.getTransactionId());
                orderStmt.setString(10, order.getStatus());
                orderStmt.setString(11, order.getOrderTime());
                orderStmt.executeUpdate();

                for (OrderItem item : order.getItems()) {
                    itemStmt.setString(1, order.getOrderId());
                    itemStmt.setInt(2, item.getFoodItemId());
                    itemStmt.setString(3, item.getItemName());
                    itemStmt.setString(4, item.getCategoryName());
                    itemStmt.setDouble(5, item.getUnitPrice());
                    itemStmt.setInt(6, item.getQuantity());
                    itemStmt.setDouble(7, item.getTotalPrice());
                    itemStmt.executeUpdate();
                }

                historyStmt.setString(1, order.getOrderId());
                historyStmt.setInt(2, order.getCustomerId());
                historyStmt.setString(3, order.getStatus());
                historyStmt.setString(4, "Order placed via " + order.getPaymentMethod());
                historyStmt.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("[Database Error] Could not save order: " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Connection error while saving order: " + e.getMessage());
            return false;
        }
    }

    public ArrayList<Order> getOrdersByCustomer(int customerId) {
        ArrayList<Order> list = new ArrayList<Order>();
        String sql = "SELECT o.*, c.name AS customer_name FROM orders o "
                + "JOIN customers c ON o.customer_id = c.customer_id "
                + "WHERE o.customer_id = ? ORDER BY o.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String orderId = rs.getString("order_id");
                    ArrayList<OrderItem> items = getOrderItems(conn, orderId);
                    Timestamp ts = rs.getTimestamp("created_at");
                    long timeMillis = ts != null ? ts.getTime() : System.currentTimeMillis();

                    Order order = new Order(
                            orderId,
                            rs.getInt("customer_id"),
                            rs.getString("customer_name"),
                            items,
                            rs.getDouble("subtotal"),
                            rs.getString("coupon_code"),
                            rs.getDouble("discount_amount"),
                            rs.getDouble("tax_amount"),
                            rs.getDouble("final_amount"),
                            rs.getString("payment_method"),
                            rs.getString("transaction_id"),
                            rs.getString("status"),
                            rs.getString("order_time"),
                            timeMillis);
                    list.add(order);
                }
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not load order history: " + e.getMessage());
        }
        return list;
    }

    public Order getOrderById(String orderId) {
        String sql = "SELECT o.*, c.name AS customer_name FROM orders o "
                + "JOIN customers c ON o.customer_id = c.customer_id "
                + "WHERE o.order_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, orderId.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    ArrayList<OrderItem> items = getOrderItems(conn, rs.getString("order_id"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    long timeMillis = ts != null ? ts.getTime() : System.currentTimeMillis();

                    return new Order(
                            rs.getString("order_id"),
                            rs.getInt("customer_id"),
                            rs.getString("customer_name"),
                            items,
                            rs.getDouble("subtotal"),
                            rs.getString("coupon_code"),
                            rs.getDouble("discount_amount"),
                            rs.getDouble("tax_amount"),
                            rs.getDouble("final_amount"),
                            rs.getString("payment_method"),
                            rs.getString("transaction_id"),
                            rs.getString("status"),
                            rs.getString("order_time"),
                            timeMillis);
                }
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not fetch order: " + e.getMessage());
        }
        return null;
    }

    private ArrayList<OrderItem> getOrderItems(Connection conn, String orderId) throws SQLException {
        ArrayList<OrderItem> items = new ArrayList<OrderItem>();
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new OrderItem(
                            rs.getInt("order_item_id"),
                            rs.getString("order_id"),
                            rs.getInt("item_id"),
                            rs.getString("item_name"),
                            rs.getString("category_name"),
                            rs.getDouble("unit_price"),
                            rs.getInt("quantity"),
                            rs.getDouble("total_price")));
                }
            }
        }
        return items;
    }

    public boolean updateOrderStatus(String orderId, int customerId, String newStatus, String remarks) {
        String updateSql = "UPDATE orders SET status = ? WHERE order_id = ?";
        String historySql = "INSERT INTO order_history (order_id, customer_id, status, remarks) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                 PreparedStatement historyStmt = conn.prepareStatement(historySql)) {

                updateStmt.setString(1, newStatus);
                updateStmt.setString(2, orderId);
                int updated = updateStmt.executeUpdate();

                if (updated > 0) {
                    historyStmt.setString(1, orderId);
                    historyStmt.setInt(2, customerId);
                    historyStmt.setString(3, newStatus);
                    historyStmt.setString(4, remarks);
                    historyStmt.executeUpdate();
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not update status: " + e.getMessage());
        }
        return false;
    }

    public int getNextOrderNumber() {
        String sql = "SELECT COUNT(*) AS total FROM orders";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return 1001 + rs.getInt("total");
            }
        } catch (SQLException e) {
            // Fallback handled by caller
        }
        return 1001;
    }

    public String buildRestaurantReportText() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================================\n");
        sb.append("           ORDERVERSE - RESTAURANT SALES REPORT         \n");
        sb.append("========================================================\n");

        String summarySql = "SELECT COUNT(*) AS total_orders, "
                + "SUM(CASE WHEN status <> 'CANCELLED' THEN 1 ELSE 0 END) AS active_orders, "
                + "SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled_orders, "
                + "COALESCE(SUM(CASE WHEN status <> 'CANCELLED' THEN final_amount ELSE 0 END), 0) AS revenue "
                + "FROM orders";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(summarySql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                sb.append("Total Orders Placed : ").append(rs.getInt("total_orders")).append("\n");
                sb.append("Active/Completed    : ").append(rs.getInt("active_orders")).append("\n");
                sb.append("Cancelled Orders    : ").append(rs.getInt("cancelled_orders")).append("\n");
                sb.append(String.format("Total Revenue       : Rs. %.2f%n", rs.getDouble("revenue")));
            }
        } catch (SQLException e) {
            sb.append("Error loading sales data: ").append(e.getMessage()).append("\n");
        }
        sb.append("========================================================\n");
        return sb.toString();
    }
}