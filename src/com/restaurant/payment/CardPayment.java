package com.restaurant.payment;

/**
 * Simulated Credit or Debit Card payment.
 */
public class CardPayment extends Payment {
    private String cardNumber;
    private String cardHolder;

    public CardPayment(double amount, String cardNumber, String cardHolder) {
        super(amount, "Card");
        this.cardNumber = cardNumber;
        this.cardHolder = cardHolder;
    }

    @Override
    public boolean processPayment() {
        if (cardNumber == null || cardHolder == null || cardHolder.trim().isEmpty()) {
            System.out.println("[Payment Failed] Card details cannot be empty.");
            return false;
        }
        String clean = cardNumber.replace(" ", "").replace("-", "");
        if (clean.length() != 16) {
            System.out.println("[Payment Failed] Card number must have 16 digits.");
            return false;
        }
        for (int i = 0; i < clean.length(); i++) {
            if (!Character.isDigit(clean.charAt(i))) {
                System.out.println("[Payment Failed] Card number must contain only digits.");
                return false;
            }
        }
        return true;
    }

    @Override
    public String getDetails() {
        String clean = cardNumber.replace(" ", "").replace("-", "");
        String masked = "XXXX-XXXX-XXXX-" + clean.substring(12);
        return "Holder: " + cardHolder + " | Card: " + masked;
    }
}