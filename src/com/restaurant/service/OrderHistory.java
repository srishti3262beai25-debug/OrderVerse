package com.restaurant.service;

import com.restaurant.db.OrderRepository;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Displays a customer's past orders retrieved from MySQL with sorting options.
 */
public class OrderHistory {
    private OrderRepository orderRepository;

    public OrderHistory(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public ArrayList<Order> displayCustomerOrders(int customerId, int sortOption) {
        ArrayList<Order> orders = orderRepository.getOrdersByCustomer(customerId);
        if (orders.isEmpty()) {
            System.out.println("\n[Notice] You have not placed any orders yet.");
            return orders;
        }

        if (sortOption == 2) {
            Collections.sort(orders, new Comparator<Order>() {
                @Override
                public int compare(Order o1, Order o2) {
                    return Double.compare(o2.getFinalAmount(), o1.getFinalAmount());
                }
            });
        } else {
            Collections.sort(orders);
        }

        System.out.println("\n===============================================================================");
        System.out.println("                            YOUR ORDER HISTORY                                 ");
        System.out.println("===============================================================================");
        System.out.printf(" %-10s | %-20s | %-11s | %-8s | %-12s%n",
                "Order ID", "Date & Time", "Status", "Payment", "Final Bill");
        System.out.println("-------------------------------------------------------------------------------");
        for (Order o : orders) {
            System.out.printf(" %-10s | %-20s | %-11s | %-8s | Rs. %8.2f%n",
                    o.getOrderId(), o.getOrderTime(), o.getStatus(),
                    o.getPaymentMethod(), o.getFinalAmount());
        }
        System.out.println("===============================================================================");
        return orders;
    }

    public void displayOrderDetails(Order order) {
        if (order == null) {
            return;
        }
        System.out.println("\n--- ITEMS IN ORDER " + order.getOrderId() + " (" + order.getStatus() + ") ---");
        for (OrderItem item : order.getItems()) {
            System.out.printf("  - %-24s x %-3d = Rs. %.2f%n",
                    item.getItemName(), item.getQuantity(), item.getTotalPrice());
        }
    }
}