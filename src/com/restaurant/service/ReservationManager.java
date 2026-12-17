package com.restaurant.service;

import com.restaurant.db.DatabaseConnection;
import com.restaurant.model.Customer;
import com.restaurant.model.Reservation;
import com.restaurant.util.FileManager;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Manages table reservations in MySQL with slot capacity checking.
 */
public class ReservationManager {
    public static final int MAX_CAPACITY_PER_SLOT = 40;
    private FileManager fileManager;

    public ReservationManager(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    public Reservation createReservation(Customer customer, String dateStr, String timeSlot, int guests) {
        if (customer == null) {
            System.out.println("[Error] Please register or log in first.");
            return null;
        }
        if (guests <= 0 || guests > 20) {
            System.out.println("[Error] Number of guests must be between 1 and 20.");
            return null;
        }
        if (timeSlot == null || timeSlot.trim().isEmpty()) {
            System.out.println("[Error] Reservation time slot cannot be empty.");
            return null;
        }

        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(dateStr.trim());
            if (parsedDate.isBefore(LocalDate.now())) {
                System.out.println("[Error] Reservation date cannot be in the past.");
                return null;
            }
        } catch (Exception e) {
            System.out.println("[Error] Invalid date format! Please use YYYY-MM-DD (e.g., 2026-12-25).");
            return null;
        }

        String normalizedTime = timeSlot.trim().toUpperCase();
        int bookedSeats = getBookedSeatsForSlot(parsedDate, normalizedTime);
        int remainingSeats = MAX_CAPACITY_PER_SLOT - bookedSeats;

        if (guests > remainingSeats) {
            System.out.println("[Slot Full] Only " + remainingSeats + " seat(s) left for "
                    + parsedDate + " at " + normalizedTime + ".");
            return null;
        }

        String resId = generateReservationId();
        String sql = "INSERT INTO reservations (reservation_id, customer_id, customer_name, phone, "
                + "reservation_date, reservation_time, guests, status) VALUES (?, ?, ?, ?, ?, ?, ?, 'CONFIRMED')";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, resId);
            stmt.setInt(2, customer.getCustomerId());
            stmt.setString(3, customer.getName());
            stmt.setString(4, customer.getPhone());
            stmt.setDate(5, Date.valueOf(parsedDate));
            stmt.setString(6, normalizedTime);
            stmt.setInt(7, guests);
            stmt.executeUpdate();

            Reservation reservation = new Reservation(
                    resId, customer.getCustomerId(), customer.getName(),
                    customer.getPhone(), parsedDate.toString(), normalizedTime, guests, "CONFIRMED");
            fileManager.logActivity("Reservation " + resId + " confirmed for " + customer.getName()
                    + " (" + guests + " guests on " + parsedDate + " " + normalizedTime + ")");
            return reservation;
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not save reservation: " + e.getMessage());
        }
        return null;
    }

    private int getBookedSeatsForSlot(LocalDate date, String timeSlot) {
        String sql = "SELECT COALESCE(SUM(guests), 0) AS booked FROM reservations "
                + "WHERE reservation_date = ? AND reservation_time = ? AND status = 'CONFIRMED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(date));
            stmt.setString(2, timeSlot);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("booked");
                }
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not check availability: " + e.getMessage());
        }
        return 0;
    }

    private String generateReservationId() {
        String sql = "SELECT COUNT(*) AS total FROM reservations";
        int num = 5001;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                num = 5001 + rs.getInt("total");
            }
        } catch (SQLException e) {
            num = (int) (5000 + (System.currentTimeMillis() % 4000));
        }
        return "RES-" + num;
    }

    public ArrayList<Reservation> getCustomerReservations(int customerId) {
        ArrayList<Reservation> list = new ArrayList<Reservation>();
        String sql = "SELECT * FROM reservations WHERE customer_id = ? ORDER BY reservation_date ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Reservation(
                            rs.getString("reservation_id"),
                            rs.getInt("customer_id"),
                            rs.getString("customer_name"),
                            rs.getString("phone"),
                            String.valueOf(rs.getDate("reservation_date")),
                            rs.getString("reservation_time"),
                            rs.getInt("guests"),
                            rs.getString("status")));
                }
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not fetch reservations: " + e.getMessage());
        }
        return list;
    }

    public void displayCustomerReservations(int customerId) {
        ArrayList<Reservation> list = getCustomerReservations(customerId);
        System.out.println("\n===========================================================================");
        System.out.println("                          YOUR TABLE RESERVATIONS                          ");
        System.out.println("===========================================================================");
        if (list.isEmpty()) {
            System.out.println("  You have no reservations yet.");
            System.out.println("===========================================================================");
            return;
        }
        System.out.printf(" %-10s | %-12s | %-12s | %-7s | %-12s%n",
                "Res ID", "Date", "Time", "Guests", "Status");
        System.out.println("---------------------------------------------------------------------------");
        for (Reservation r : list) {
            System.out.printf(" %-10s | %-12s | %-12s | %-7d | %-12s%n",
                    r.getReservationId(), r.getReservationDate(),
                    r.getReservationTime(), r.getGuests(), r.getStatus());
        }
        System.out.println("===========================================================================");
    }

    public boolean cancelReservation(int customerId, String reservationId) {
        if (reservationId == null || reservationId.trim().isEmpty()) {
            System.out.println("[Error] Reservation ID cannot be empty.");
            return false;
        }
        String checkSql = "SELECT customer_id, status FROM reservations WHERE reservation_id = ?";
        String updateSql = "UPDATE reservations SET status = 'CANCELLED' WHERE reservation_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, reservationId.trim().toUpperCase());
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("[Error] Reservation ID not found.");
                    return false;
                }
                if (rs.getInt("customer_id") != customerId) {
                    System.out.println("[Error] This reservation does not belong to you.");
                    return false;
                }
                if ("CANCELLED".equalsIgnoreCase(rs.getString("status"))) {
                    System.out.println("[Notice] Reservation is already CANCELLED.");
                    return false;
                }
            }

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setString(1, reservationId.trim().toUpperCase());
                updateStmt.executeUpdate();
                fileManager.logActivity("Reservation " + reservationId.trim().toUpperCase() + " cancelled.");
                System.out.println("[Success] Reservation cancelled successfully!");
                return true;
            }
        } catch (SQLException e) {
            System.out.println("[Database Error] Could not cancel reservation: " + e.getMessage());
        }
        return false;
    }
}