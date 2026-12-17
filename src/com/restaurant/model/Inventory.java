package com.restaurant.model;

/**
 * Represents the stock record for a food item in the inventory table.
 */
public class Inventory {
    private int itemId;
    private String itemName;
    private int stockQuantity;
    private String lastUpdated;

    public Inventory(int itemId, String itemName, int stockQuantity, String lastUpdated) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.stockQuantity = stockQuantity;
        this.lastUpdated = lastUpdated;
    }

    public int getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public int getStockQuantity() { return stockQuantity; }
    public String getLastUpdated() { return lastUpdated; }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public boolean isInStock() {
        return stockQuantity > 0;
    }

    public String getStatusLabel() {
        if (stockQuantity > 0) {
            return "IN STOCK (" + stockQuantity + ")";
        }
        return "OUT OF STOCK";
    }
}