package com.restaurant.service;

import com.restaurant.db.OrderRepository;
import com.restaurant.model.CartItem;
import com.restaurant.model.Coupon;
import com.restaurant.model.Customer;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.payment.Payment;
import com.restaurant.payment.PaymentProcessor;
import com.restaurant.util.FileManager;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Scanner;

/**
 * Coordinates order placement: stock checks, billing, payment, DB persistence,
 * receipt creation, and launching KitchenManager threads.
 */
public class OrderManager {
    private OrderRepository orderRepository;
    private StockManager stockManager;
    private BillCalculator billCalculator;
    private CouponManager couponManager;
    private PaymentProcessor paymentProcessor;
    private ReceiptGenerator receiptGenerator;
    private FileManager fileManager;
    private HashSet<String> usedOrderIds = new HashSet<String>();
    private int orderSequence;

    public OrderManager(OrderRepository orderRepository, StockManager stockManager,
                        BillCalculator billCalculator, CouponManager couponManager,
                        PaymentProcessor paymentProcessor, ReceiptGenerator receiptGenerator,
                        FileManager fileManager) {
        this.orderRepository = orderRepository;
        this.stockManager = stockManager;
        this.billCalculator = billCalculator;
        this.couponManager = couponManager;
        this.paymentProcessor = paymentProcessor;
        this.receiptGenerator = receiptGenerator;
        this.fileManager = fileManager;
        this.orderSequence = orderRepository.getNextOrderNumber();
    }

    public Order placeOrder(Scanner scanner, Customer customer, Cart cart, Coupon appliedCoupon) {
        if (customer == null) {
            System.out.println("[Error] Please register or log in first before placing an order.");
            return null;
        }
        if (cart.isEmpty()) {
            System.out.println("[Error] Your cart is empty! Add food items before checkout.");
            return null;
        }

        // Verify live stock for every item before taking payment
        ArrayList<CartItem> cartItems = cart.getItems();
        for (CartItem ci : cartItems) {
            int available = stockManager.getAvailableStock(ci.getFoodItem().getId());
            if (ci.getQuantity() > available) {
                System.out.println("[Stock Error] Insufficient stock for " + ci.getFoodItem().getName()
                        + ". Available: " + available + ", Requested: " + ci.getQuantity());
                return null;
            }
        }

        double subtotal = billCalculator.calculateSubtotal(cart);
        Coupon validCoupon = null;
        if (appliedCoupon != null) {
            validCoupon = couponManager.validateCoupon(appliedCoupon.getCouponCode(), subtotal);
        }

        double discount = billCalculator.calculateDiscount(subtotal, validCoupon);
        double tax = billCalculator.calculateTax(subtotal - discount);
        double finalAmount = billCalculator.calculateFinalAmount(subtotal, discount);

        cart.displayCart(billCalculator, validCoupon);

        Payment payment = paymentProcessor.collectAndProcessPayment(scanner, finalAmount);
        if (payment == null) {
            System.out.println("[Notice] Order was not placed because payment was cancelled or failed.");
            return null;
        }

        String orderId = generateUniqueOrderId();
        ArrayList<OrderItem> orderItems = new ArrayList<OrderItem>();
        for (CartItem ci : cartItems) {
            orderItems.add(new OrderItem(
                    ci.getFoodItem().getId(),
                    ci.getFoodItem().getName(),
                    ci.getFoodItem().getCategoryName(),
                    ci.getFoodItem().getPrice(),
                    ci.getQuantity()));
        }

        Order order = new Order(
                orderId,
                customer.getCustomerId(),
                customer.getName(),
                orderItems,
                subtotal,
                validCoupon != null ? validCoupon.getCouponCode() : null,
                discount,
                tax,
                finalAmount,
                payment.getMethod(),
                payment.getTransactionId(),
                payment.getDetails());

        if (!orderRepository.saveOrder(order)) {
            System.out.println("[Error] Failed to save order in MySQL. Stock was not reduced.");
            return null;
        }

        for (OrderItem oi : orderItems) {
            stockManager.reduceStock(oi.getFoodItemId(), oi.getQuantity());
        }

        String receipt = receiptGenerator.generateAndSaveReceipt(order);
        System.out.println("\n[SUCCESS] Order " + orderId + " placed successfully!");
        System.out.println("\n" + receipt);

        fileManager.logActivity("Order " + orderId + " placed by " + customer.getName()
                + " (Rs. " + String.format("%.2f", finalAmount) + ")");

        // Save refreshed restaurant sales report
        fileManager.saveRestaurantReport(orderRepository.buildRestaurantReportText());

        // Start independent background kitchen preparation thread
        KitchenManager kitchenManager = new KitchenManager(order, orderRepository, fileManager);
        kitchenManager.startPreparation();

        cart.clear();
        return order;
    }

    private synchronized String generateUniqueOrderId() {
        String id;
        do {
            id = "ORD-" + (orderSequence++);
        } while (usedOrderIds.contains(id) || orderRepository.getOrderById(id) != null);
        usedOrderIds.add(id);
        return id;
    }
}