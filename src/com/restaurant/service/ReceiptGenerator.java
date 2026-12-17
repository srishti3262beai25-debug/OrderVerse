package com.restaurant.service;

import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.util.FileManager;

/**
 * Formats an order receipt using StringBuilder and saves it as a text file.
 */
public class ReceiptGenerator {
    private FileManager fileManager;

    public ReceiptGenerator(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    public String buildReceiptText(Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================================\n");
        sb.append("                   ORDERVERSE RESTAURANT                \n");
        sb.append("                 Rajpura, Punjab - 140401               \n");
        sb.append("========================================================\n");
        sb.append(" Order ID   : ").append(order.getOrderId()).append("\n");
        sb.append(" Customer   : ").append(order.getCustomerName()).append("\n");
        sb.append(" Date & Time: ").append(order.getOrderTime()).append("\n");
        sb.append(" Status     : ").append(order.getStatus()).append("\n");
        sb.append("--------------------------------------------------------\n");
        sb.append(String.format(" %-4s %-22s %-5s %-8s %-8s%n",
                "No.", "Item Name", "Qty", "Price", "Total"));
        sb.append("--------------------------------------------------------\n");

        int index = 1;
        for (OrderItem item : order.getItems()) {
            sb.append(String.format(" %-4d %-22s %-5d Rs.%-5.2f Rs.%-6.2f%n",
                    index++, item.getItemName(), item.getQuantity(),
                    item.getUnitPrice(), item.getTotalPrice()));
        }

        sb.append("--------------------------------------------------------\n");
        sb.append(String.format(" Subtotal                     : Rs. %8.2f%n", order.getSubtotal()));
        if (order.getCouponCode() != null) {
            sb.append(String.format(" Discount (%-10s)        : -Rs.%8.2f%n",
                    order.getCouponCode(), order.getDiscountAmount()));
        } else {
            sb.append(String.format(" Discount                     : -Rs.%8.2f%n",
                    order.getDiscountAmount()));
        }
        sb.append(String.format(" GST (5%%)                     : +Rs.%8.2f%n", order.getTaxAmount()));
        sb.append("========================================================\n");
        sb.append(String.format(" GRAND TOTAL                  : Rs. %8.2f%n", order.getFinalAmount()));
        sb.append("========================================================\n");
        sb.append(" Payment Mode : ").append(order.getPaymentMethod()).append("\n");
        sb.append(" Txn ID       : ").append(order.getTransactionId()).append("\n");
        sb.append(" Details      : ").append(order.getPaymentDetails()).append("\n");
        sb.append("========================================================\n");
        sb.append("           Thank you for dining at OrderVerse!          \n");
        sb.append("========================================================\n");
        return sb.toString();
    }

    public String generateAndSaveReceipt(Order order) {
        String receipt = buildReceiptText(order);
        String savedPath = fileManager.saveReceipt(order.getOrderId(), receipt);
        if (savedPath != null) {
            fileManager.logActivity("Receipt saved for " + order.getOrderId() + " at " + savedPath);
        }
        return receipt;
    }
}