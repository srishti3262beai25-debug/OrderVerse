package com.restaurant.model;

/**
 * Represents a dish from the restaurant menu along with its availability and stock.
 */
public class FoodItem {
    private int id;
    private String name;
    private int categoryId;
    private String categoryName;
    private double price;
    private int stockQuantity;
    private boolean available;

    public FoodItem(int id, String name, int categoryId, String categoryName,
                    double price, int stockQuantity, boolean available) {
        this.id = id;
        this.name = name;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.available = available;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public double getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
        this.available = stockQuantity > 0;
    }

    public boolean isAvailable() {
        return available && stockQuantity > 0;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getStatusLabel() {
        if (isAvailable()) {
            return "Available (" + stockQuantity + ")";
        }
        return "OUT OF STOCK";
    }
}