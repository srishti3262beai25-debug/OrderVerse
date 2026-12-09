package com.restaurant.model;

/**
 * Represents a customer table reservation.
 */
public class Reservation {
    private String reservationId;
    private int customerId;
    private String customerName;
    private String phone;
    private String reservationDate;
    private String reservationTime;
    private int guests;
    private String status;

    public Reservation(String reservationId, int customerId, String customerName,
                       String phone, String reservationDate, String reservationTime,
                       int guests, String status) {
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.phone = phone;
        this.reservationDate = reservationDate;
        this.reservationTime = reservationTime;
        this.guests = guests;
        this.status = status;
    }

    public String getReservationId() { return reservationId; }
    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getPhone() { return phone; }
    public String getReservationDate() { return reservationDate; }
    public String getReservationTime() { return reservationTime; }
    public int getGuests() { return guests; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}