package com.restaurant.service;

import com.restaurant.db.OrderRepository;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.util.FileManager;

/**
 * Handles eligible order cancellations and restores food stock in MySQL.
 */
public class OrderCancellation {
    private OrderRepository orderRepository;
    private StockManager stockManager;
    private FileManager fileManager;

    public OrderCancellation(OrderRepository orderRepository, StockManager stockManager,
                             FileManager fileManager) {
        this.orderRepository = orderRepository;
        this.stockManager = stockManager;
        this.fileManager = fileManager;
    }

    public boolean cancelOrder(int customerId, String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            System.out.println("[Error] Order ID cannot be empty.");
            return false;
        }

        Order order = orderRepository.getOrderById(orderId.trim().toUpperCase());
        if (order == null) {
            System.out.println("[Error] Order '" + orderId.trim() + "' was not found.");
            return false;
        }

        if (order.getCustomerId() != customerId) {
            System.out.println("[Error] You can only cancel orders belonging to your own account.");
            return false;
        }

        String status = order.getStatus();
        if (Order.STATUS_CANCELLED.equals(status)) {
            System.out.println("[Notice] Order " + order.getOrderId() + " is already CANCELLED.");
            return false;
        }
        if (Order.STATUS_COMPLETED.equals(status)) {
            System.out.println("[Not Eligible] Completed orders cannot be cancelled.");
            return false;
        }
        if (Order.STATUS_READY.equals(status)) {
            System.out.println("[Not Eligible] Order is already READY for pickup and cannot be cancelled.");
            return false;
        }

        // Only PLACED and PREPARING orders are eligible for cancellation
        boolean updated = orderRepository.updateOrderStatus(
                order.getOrderId(),
                customerId,
                Order.STATUS_CANCELLED,
                "Cancelled by customer");

        if (!updated) {
            System.out.println("[Error] Could not cancel order in database.");
            return false;
        }

        for (OrderItem item : order.getItems()) {
            stockManager.restoreStock(item.getFoodItemId(), item.getQuantity());
        }

        fileManager.logActivity("Order " + order.getOrderId() + " CANCELLED by customer ID " + customerId
                + ". Stock restored.");
        fileManager.saveRestaurantReport(orderRepository.buildRestaurantReportText());

        System.out.println("[Success] Order " + order.getOrderId()
                + " has been CANCELLED and item stock has been restored.");
        return true;
    }
}