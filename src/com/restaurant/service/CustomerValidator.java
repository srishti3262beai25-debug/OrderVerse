package com.restaurant.service;

/**
 * Validates customer registration inputs (name, 10-digit phone, and email).
 */
public class CustomerValidator {

    public boolean isValidName(String name) {
        if (name == null || name.trim().length() < 2) {
            System.out.println("[Error] Name must have at least 2 characters.");
            return false;
        }
        return true;
    }

    public boolean isValidPhone(String phone) {
        if (phone == null || !phone.trim().matches("\\d{10}")) {
            System.out.println("[Error] Please enter a valid 10-digit phone number.");
            return false;
        }
        return true;
    }

    public boolean isValidEmail(String email) {
        if (email == null) {
            System.out.println("[Error] Email cannot be empty.");
            return false;
        }
        String trimmed = email.trim();
        int atIndex = trimmed.indexOf('@');
        int dotIndex = trimmed.lastIndexOf('.');
        if (atIndex <= 0 || dotIndex <= atIndex + 1 || dotIndex == trimmed.length() - 1 || trimmed.contains(" ")) {
            System.out.println("[Error] Please enter a valid email address (e.g., name@gmail.com).");
            return false;
        }
        return true;
    }

    public boolean validateAll(String name, String phone, String email) {
        return isValidName(name) && isValidPhone(phone) && isValidEmail(email);
    }
}