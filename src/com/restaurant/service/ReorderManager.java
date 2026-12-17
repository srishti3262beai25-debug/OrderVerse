package com.restaurant.service;

import com.restaurant.db.OrderRepository;
import com.restaurant.model.FoodItem;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.util.FileManager;

/**
 * Allows customers to reorder items from an earlier order with fresh stock and billing checks.
 */
public class ReorderManager {
    private OrderRepository orderRepository;
    private Menu menu;
    private BillCalculator billCalculator;
    private FileManager fileManager;

    public ReorderManager(OrderRepository orderRepository, Menu menu,
                          BillCalculator billCalculator, FileManager fileManager) {
        this.orderRepository = orderRepository;
        this.menu = menu;
        this.billCalculator = billCalculator;
        this.fileManager = fileManager;
    }

    public void reorder(int customerId, String orderId, Cart cart) {
        if (orderId == null || orderId.trim().isEmpty()) {
            System.out.println("[Error] Order ID cannot be empty.");
            return;
        }

        Order oldOrder = orderRepository.getOrderById(orderId.trim().toUpperCase());
        if (oldOrder == null) {
            System.out.println("[Error] Order '" + orderId.trim() + "' not found.");
            return;
        }
        if (oldOrder.getCustomerId() != customerId) {
            System.out.println("[Error] This order does not belong to your account.");
            return;
        }

        int addedCount = 0;
        System.out.println("\nChecking live availability for items in " + oldOrder.getOrderId() + "...");

        for (OrderItem oldItem : oldOrder.getItems()) {
            FoodItem currentFood = menu.getItem(oldItem.getFoodItemId());
            if (currentFood == null || !currentFood.isAvailable()) {
                System.out.println("  [Unavailable] " + oldItem.getItemName()
                        + " is currently OUT OF STOCK and was skipped.");
                continue;
            }

            int available = currentFood.getStockQuantity();
            int qtyToAdd = oldItem.getQuantity();

            if (qtyToAdd > available) {
                qtyToAdd = available;
                System.out.println("  [Partial Stock] Only " + available + " unit(s) of "
                        + currentFood.getName() + " available (requested " + oldItem.getQuantity() + ").");
            }

            if (cart.addItem(currentFood, qtyToAdd)) {
                addedCount++;
            }
        }

        if (addedCount > 0) {
            fileManager.logActivity("Customer ID " + customerId + " reordered items from " + oldOrder.getOrderId());
            System.out.println("\n[Notice] Fresh cart calculated using current prices (apply a coupon if desired).");
            cart.displayCart(billCalculator, null);
        } else {
            System.out.println("[Notice] No items from order " + oldOrder.getOrderId() + " could be added.");
        }
    }
}