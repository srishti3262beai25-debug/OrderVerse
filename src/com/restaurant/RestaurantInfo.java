package com.restaurant;

/**
 * Holds constant restaurant identity and contact information.
 */
public class RestaurantInfo {
    public static final String APP_NAME = "OrderVerse - Restaurant Ordering System";
    private String restaurantName;
    private String address;
    private String contactNumber;
21
    public RestaurantInfo(String restaurantName, String address, String contactNumber) {
        this.restaurantName = restaurantName;
        this.address = address;
        this.contactNumber = contactNumber;
    }

    public void displayInfo() {
        System.out.println("\n========================================");
        System.out.println("         RESTAURANT INFORMATION         ");
        System.out.println("========================================");
        System.out.println("App Name        : " + APP_NAME);
        System.out.println("Restaurant Name : " + restaurantName);
        System.out.println("Address         : " + address);
        System.out.println("Contact         : " + contactNumber);
        System.out.println("Opening Time    : 10:00 AM");
        System.out.println("Closing Time    : 11:00 PM");
        System.out.println("Cuisine         : Indian, Chinese, Continental");
        System.out.println("========================================");
    }

    public String getRestaurantName() {
        return restaurantName;
    }
}