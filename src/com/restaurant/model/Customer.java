package com.restaurant.model;

/**
 * Represents a registered restaurant customer.
 */
public class Customer {
    private int customerId;
    private String name;
    private String phone;
    private String email;
    private String createdAt;

    public Customer(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public Customer(int customerId, String name, String phone, String email, String createdAt) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.createdAt = createdAt;
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getCreatedAt() { return createdAt; }

    public void displayCustomerDetails() {
        System.out.println("Customer ID   : " + customerId);
        System.out.println("Customer Name : " + name);
        System.out.println("Phone Number  : " + phone);
        System.out.println("Email Address : " + email);
    }
}