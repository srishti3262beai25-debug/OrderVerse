package com.restaurant.service;

import com.restaurant.db.DatabaseConnection;
import com.restaurant.db.OrderRepository;
import com.restaurant.model.Feedback;
import com.restaurant.model.Order;
import com.restaurant.util.FileManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

/**
 * Handles submitting, validating, viewing, and exporting customer feedback.
 */
public class FeedbackManager {
    private OrderRepository orderRepository;
    private FileManager fileManager;

    public FeedbackManager(OrderRepository orderRepository, FileManager fileManager) {
        this.orderRepository = orderRepository;
        this.fileManager = fileManager;
    }

    public boolean submitFeedback(int customerId, String orderId, int itemId, int rating, String message) {
        if (rating < 1 || rating > 5) {
            System.out.println("[Error] Rating must be between 1 and 5.");
            return false;
        }
        if (message == null || message.trim().isEmpty()) {
            System.out.println("[Error] Feedback message cannot be empty.");
            return false;
        }

        String cleanOrderId = (orderId != null && !orderId.trim().isEmpty())
                ? orderId.trim().toUpperCase() : null;

        if (cleanOrderId != null) {
            Order order = orderRepository.getOrderById(cleanOrderId);
            if (order == null || order.getCustomerId() != customerId) {
                System.out.println("[Error] Order ID '" + cleanOrderId + "' not found in your orders.");
                return false;
            }
            if (Order.STATUS_CANCELLED.equals(order.getStatus())) {
                System.out.println("[Error] Feedback cannot be submitted for a cancelled order.");
                return false;
            }
        }

        String sql = "INSERT INTO feedback (customer_id, order_id, item_id, rating, message) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            if (cleanOrderId != null) {
                stmt.setString(2, cleanOrderId);
            } else {
                stmt.setNull(2, Types.VARCHAR);
            }
            if (itemId > 0) {
                stmt.setInt(3, itemId);
            } else {
                stmt.setNull(3, Types.INTEGER);
            }
            stmt.setInt(4, rating);
            stmt.setString(5, message.trim());
            stmt.executeUpdate();

            fileManager.logActivity("Feedback (" + rating + "/5) submitted by customer ID " + customerId);
            exportFeedbackReport();
            return true;
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not save feedback: " + e.getMessage());
        }
        return false;
    }

    public ArrayList<Feedback> getAllFeedback() {
        ArrayList<Feedback> list = new ArrayList<Feedback>();
        String sql = "SELECT fb.feedback_id, fb.customer_id, c.name AS customer_name, "
                + "fb.order_id, COALESCE(fb.item_id, 0) AS item_id, "
                + "COALESCE(fi.name, 'General Order') AS item_name, "
                + "fb.rating, fb.message, fb.created_at "
                + "FROM feedback fb "
                + "JOIN customers c ON fb.customer_id = c.customer_id "
                + "LEFT JOIN food_items fi ON fb.item_id = fi.item_id "
                + "ORDER BY fb.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Feedback(
                        rs.getInt("feedback_id"),
                        rs.getInt("customer_id"),
                        rs.getString("customer_name"),
                        rs.getString("order_id"),
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        rs.getInt("rating"),
                        rs.getString("message"),
                        String.valueOf(rs.getTimestamp("created_at"))));
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not load feedback: " + e.getMessage());
        }
        return list;
    }

    public void displayFeedbackHistory() {
        ArrayList<Feedback> list = getAllFeedback();
        System.out.println("\n================================================================================");
        System.out.println("                            CUSTOMER FEEDBACK HISTORY                           ");
        System.out.println("================================================================================");
        if (list.isEmpty()) {
            System.out.println("  No feedback submitted yet.");
            System.out.println("================================================================================");
            return;
        }
        for (Feedback fb : list) {
            System.out.printf(" #%d | %-14s | Rating: %d/5 | Ref: %-10s | Item: %s%n",
                    fb.getFeedbackId(),
                    fb.getCustomerName(),
                    fb.getRating(),
                    fb.getOrderId() != null ? fb.getOrderId() : "N/A",
                    fb.getItemName());
            System.out.println("     Comment: \"" + fb.getMessage() + "\"");
            System.out.println("--------------------------------------------------------------------------------");
        }
    }

    public void exportFeedbackReport() {
        ArrayList<Feedback> list = getAllFeedback();
        StringBuilder sb = new StringBuilder();
        sb.append("========================================================\n");
        sb.append("            ORDERVERSE - CUSTOMER FEEDBACK REPORT       \n");
        sb.append("========================================================\n");
        if (list.isEmpty()) {
            sb.append("No feedback records available.\n");
        } else {
            double totalRating = 0;
            for (Feedback fb : list) {
                totalRating += fb.getRating();
                sb.append(String.format("Customer: %s | Rating: %d/5 | Order: %s | Item: %s%n",
                        fb.getCustomerName(), fb.getRating(),
                        fb.getOrderId() != null ? fb.getOrderId() : "N/A",
                        fb.getItemName()));
                sb.append("Message : ").append(fb.getMessage()).append("\n");
                sb.append("--------------------------------------------------------\n");
            }
            sb.append(String.format("Total Reviews : %d | Average Rating: %.2f / 5.0%n",
                    list.size(), totalRating / list.size()));
        }
        sb.append("========================================================\n");
        fileManager.saveFeedbackReport(sb.toString());
    }
}