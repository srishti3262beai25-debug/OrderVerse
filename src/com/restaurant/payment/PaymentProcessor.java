package com.restaurant.payment;

import java.util.Scanner;

/**
 * Collects payment input from the user and processes the chosen Payment subclass.
 */
public class PaymentProcessor {

    public Payment collectAndProcessPayment(Scanner scanner, double finalAmount) {
        if (finalAmount <= 0) {
            System.out.println("[Error] Invalid payment amount.");
            return null;
        }

        System.out.println("\nSelect Payment Method:");
        System.out.println("  1. Cash Payment");
        System.out.println("  2. UPI Payment (GPay / PhonePe)");
        System.out.println("  3. Card Payment (Debit / Credit)");
        System.out.println("  0. Cancel Checkout");

        int payChoice = readInt(scanner, "Choose payment option (0-3): ");
        Payment payment = null;

        if (payChoice == 1) {
            double cash = readDouble(scanner, "Enter cash received (Rs.): ");
            payment = new CashPayment(finalAmount, cash);
        } else if (payChoice == 2) {
            System.out.print("Enter UPI ID (e.g., srishti@upi): ");
            String upiId = scanner.nextLine().trim();
            payment = new UpiPayment(finalAmount, upiId);
        } else if (payChoice == 3) {
            System.out.print("Enter 16-digit Card Number: ");
            String cardNumber = scanner.nextLine().trim();
            System.out.print("Enter Cardholder Name: ");
            String holderName = scanner.nextLine().trim();
            payment = new CardPayment(finalAmount, cardNumber, holderName);
        } else if (payChoice == 0) {
            System.out.println("[Notice] Checkout cancelled.");
            return null;
        } else {
            System.out.println("[Error] Invalid payment option.");
            return null;
        }

        System.out.println("\nProcessing " + payment.getMethod() + " payment...");
        if (payment.processPayment()) {
            System.out.println("[Success] Payment verified! Txn ID: " + payment.getTransactionId());
            return payment;
        }

        return null;
    }

    private int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[Error] Please enter a valid whole number.");
            }
        }
    }

    private double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(scanner.nextLine().trim());
                if (val < 0) {
                    System.out.println("[Error] Amount cannot be negative.");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("[Error] Please enter a valid number.");
            }
        }
    }
}