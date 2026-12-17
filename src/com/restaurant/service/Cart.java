package com.restaurant.service;

import com.restaurant.model.CartItem;
import com.restaurant.model.Coupon;
import com.restaurant.model.FoodItem;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * Manages the customer's active shopping cart with live stock checks.
 */
public class Cart {
    private ArrayList<CartItem> cartItems = new ArrayList<CartItem>();

    public boolean addItem(FoodItem item, int quantity) {
        if (item == null || !item.isAvailable()) {
            System.out.println("[Error] This food item is currently OUT OF STOCK.");
            return false;
        }
        if (quantity <= 0) {
            System.out.println("[Error] Quantity must be greater than zero.");
            return false;
        }

        CartItem existing = findCartItem(item.getId());
        int currentQty = existing != null ? existing.getQuantity() : 0;
        int newTotalQty = currentQty + quantity;

        if (newTotalQty > item.getStockQuantity()) {
            System.out.println("[Stock Error] Only " + item.getStockQuantity()
                    + " unit(s) available for " + item.getName() + ".");
            return false;
        }

        if (existing != null) {
            existing.setQuantity(newTotalQty);
            System.out.println("[Success] Updated " + item.getName() + " quantity to " + newTotalQty + ".");
        } else {
            cartItems.add(new CartItem(item, quantity));
            System.out.println("[Success] Added " + quantity + " x " + item.getName() + " to cart.");
        }
        return true;
    }

    public boolean updateQuantity(int itemId, int newQuantity, int availableStock) {
        if (newQuantity <= 0) {
            System.out.println("[Error] Quantity must be at least 1. Use Remove option to delete item.");
            return false;
        }
        if (newQuantity > availableStock) {
            System.out.println("[Stock Error] Only " + availableStock + " unit(s) available in stock.");
            return false;
        }

        CartItem existing = findCartItem(itemId);
        if (existing == null) {
            System.out.println("[Error] Item ID " + itemId + " is not in your cart.");
            return false;
        }

        existing.setQuantity(newQuantity);
        System.out.println("[Success] Quantity updated successfully!");
        return true;
    }

    public boolean removeItem(int itemId) {
        Iterator<CartItem> iterator = cartItems.iterator();
        while (iterator.hasNext()) {
            CartItem item = iterator.next();
            if (item.getFoodItem().getId() == itemId) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    public CartItem findCartItem(int itemId) {
        for (CartItem ci : cartItems) {
            if (ci.getFoodItem().getId() == itemId) {
                return ci;
            }
        }
        return null;
    }

    public double getSubtotal() {
        double total = 0.0;
        for (CartItem ci : cartItems) {
            total += ci.getTotalPrice();
        }
        return total;
    }

    public ArrayList<CartItem> getItems() {
        return new ArrayList<CartItem>(cartItems);
    }

    public boolean isEmpty() {
        return cartItems.isEmpty();
    }

    public void clear() {
        cartItems.clear();
    }

    public void displayCart(BillCalculator billCalculator, Coupon appliedCoupon) {
        System.out.println("\n==============================================================");
        System.out.println("                      YOUR CURRENT CART                       ");
        System.out.println("==============================================================");
        if (cartItems.isEmpty()) {
            System.out.println("  Your cart is currently empty.");
            System.out.println("==============================================================");
            return;
        }

        System.out.printf(" %-5s | %-24s | %-5s | %-10s%n", "ID", "Item Name", "Qty", "Total (Rs)");
        System.out.println("--------------------------------------------------------------");
        for (CartItem ci : cartItems) {
            System.out.printf(" %-5d | %-24s | %-5d | Rs. %7.2f%n",
                    ci.getFoodItem().getId(),
                    ci.getFoodItem().getName(),
                    ci.getQuantity(),
                    ci.getTotalPrice());
        }

        double subtotal = getSubtotal();
        double discount = billCalculator.calculateDiscount(subtotal, appliedCoupon);
        double taxable = subtotal - discount;
        double tax = billCalculator.calculateTax(taxable);
        double finalTotal = billCalculator.calculateFinalAmount(subtotal, discount);

        System.out.println("--------------------------------------------------------------");
        System.out.printf(" Subtotal                        : Rs. %8.2f%n", subtotal);
        if (appliedCoupon != null) {
            System.out.printf(" Coupon (%-10s)             : -Rs.%8.2f%n",
                    appliedCoupon.getCouponCode(), discount);
        } else {
            System.out.printf(" Discount (No coupon applied)    : -Rs.%8.2f%n", discount);
        }
        System.out.printf(" GST (5%%)                        : +Rs.%8.2f%n", tax);
        System.out.println("==============================================================");
        System.out.printf(" ESTIMATED FINAL BILL            : Rs. %8.2f%n", finalTotal);
        System.out.println("==============================================================");
    }
}