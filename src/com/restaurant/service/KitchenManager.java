package com.restaurant.service;

import com.restaurant.db.OrderRepository;
import com.restaurant.model.Order;
import com.restaurant.util.FileManager;

/**
 * Simulates background kitchen preparation using Thread and Runnable.
 * Multiple placed orders can be prepared independently in separate threads.
 */
public class KitchenManager implements Runnable {
    private Order order;
    private OrderRepository orderRepository;
    private FileManager fileManager;

    public KitchenManager(Order order, OrderRepository orderRepository, FileManager fileManager) {
        this.order = order;
        this.orderRepository = orderRepository;
        this.fileManager = fileManager;
    }

    public void startPreparation() {
        Thread kitchenThread = new Thread(this);
        kitchenThread.setName("Kitchen-" + order.getOrderId());
        kitchenThread.start();
    }

    @Override
    public void run() {
        try {
            System.out.println("\n[Kitchen Thread] Order " + order.getOrderId()
                    + " received! Chef is starting preparation...");
            Thread.sleep(3000);

            if (isCancelled()) return;
            updateStage(Order.STATUS_PREPARING, "Kitchen started preparing the order");
            System.out.println("\n[Kitchen Thread] Order " + order.getOrderId() + " is now PREPARING...");
            Thread.sleep(3000);

            if (isCancelled()) return;
            updateStage(Order.STATUS_READY, "Order is cooked and ready");
            System.out.println("\n[Kitchen Thread] Order " + order.getOrderId() + " is READY for pickup/serving!");
            Thread.sleep(3000);

            if (isCancelled()) return;
            updateStage(Order.STATUS_COMPLETED, "Order served and completed");
            System.out.println("\n[Kitchen Thread] Order " + order.getOrderId() + " is COMPLETED!");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean isCancelled() {
        synchronized (order) {
            Order latest = orderRepository.getOrderById(order.getOrderId());
            if (latest != null && Order.STATUS_CANCELLED.equals(latest.getStatus())) {
                order.setStatus(Order.STATUS_CANCELLED);
                return true;
            }
            return Order.STATUS_CANCELLED.equals(order.getStatus());
        }
    }

    private void updateStage(String newStatus, String remarks) {
        synchronized (order) {
            if (!Order.STATUS_CANCELLED.equals(order.getStatus())) {
                order.setStatus(newStatus);
                orderRepository.updateOrderStatus(order.getOrderId(), order.getCustomerId(), newStatus, remarks);
                fileManager.logActivity("Order " + order.getOrderId() + " status changed to " + newStatus);
            }
        }
    }
}