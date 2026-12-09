package com.restaurant.service;

import com.restaurant.db.DatabaseConnection;
import com.restaurant.model.Customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Handles customer registration, duplicate phone checks, and login by phone number.
 */
public class CustomerRegistration {
    private CustomerValidator validator = new CustomerValidator();

    public Customer registerCustomer(String name, String phone, String email) {
        if (!validator.validateAll(name, phone, email)) {
            return null;
        }

        String cleanPhone = phone.trim();
        if (findCustomerByPhone(cleanPhone) != null) {
            System.out.println("[Error] A customer with phone number " + cleanPhone + " is already registered.");
            System.out.println("[Tip] Please use 'Login with Registered Phone' instead.");
            return null;
        }

        String sql = "INSERT INTO customers (name, phone, email) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, name.trim());
            stmt.setString(2, cleanPhone);
            stmt.setString(3, email.trim());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    return new Customer(generatedId, name.trim(), cleanPhone, email.trim(), "Just now");
                }
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not register customer: " + e.getMessage());
        }
        return null;
    }

    public Customer findCustomerByPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT * FROM customers WHERE phone = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, phone.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                            rs.getInt("customer_id"),
                            rs.getString("name"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            String.valueOf(rs.getTimestamp("created_at")));
                }
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not look up customer: " + e.getMessage());
        }
        return null;
    }
}