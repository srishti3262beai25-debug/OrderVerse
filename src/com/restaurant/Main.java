package com.restaurant;

import java.util.Scanner;

/**
 * Console entry point for OrderVerse - Restaurant Ordering System.
 * Delegates all business logic and database operations to Restaurant and service classes.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Restaurant restaurant = new Restaurant();

        System.out.println("=============================================================================");
        System.out.println("            WELCOME TO " + RestaurantInfo.APP_NAME.toUpperCase());
        System.out.println("=============================================================================");
        if (restaurant.checkDatabase()) {
            System.out.println("  [Database] Connected to MySQL (restaurant_db) successfully.");
        } else {
            System.out.println("  [Database] Please check MySQL server and config/db.properties.");
        }
        System.out.println("=============================================================================");

        boolean running = true;
        while (running) {
            displayMainMenu(restaurant);
            int choice = readInt("Enter your choice (0-21): ");

            switch (choice) {
                case 0:  restaurant.handleInfoAndReports(scanner); break;
                case 1:  restaurant.handleCustomerMenu(scanner); break;
                case 2:  restaurant.handleViewFoodMenu(scanner); break;
                case 3:  restaurant.handleSearchFood(scanner); break;
                case 4:  restaurant.handleFilterByCategory(scanner); break;
                case 5:  restaurant.handleViewBestSellers(); break;
                case 6:  restaurant.handleRecommendations(scanner); break;
                case 7:  restaurant.handleAddToCart(scanner); break;
                case 8:  restaurant.handleViewCart(); break;
                case 9:  restaurant.handleModifyCart(scanner); break;
                case 10: restaurant.handleRemoveFromCart(scanner); break;
                case 11: restaurant.handleApplyCoupon(scanner); break;
                case 12: restaurant.handleCheckout(scanner); break;
                case 13: restaurant.handleViewOrderHistory(scanner); break;
                case 14: restaurant.handleCancelOrder(scanner); break;
                case 15: restaurant.handleReorder(scanner); break;
                case 16: restaurant.handleMakeReservation(scanner); break;
                case 17: restaurant.handleViewReservations(scanner); break;
                case 18: restaurant.handleCancelReservation(scanner); break;
                case 19: restaurant.handleSubmitFeedback(scanner); break;
                case 20: restaurant.handleViewFeedback(scanner); break;
                case 21:
                    System.out.println("\nThank you for visiting " + restaurant.getRestaurantName() + "! Have a great day!");
                    running = false;
                    break;
                default:
                    System.out.println("[Error] Please enter a valid choice between 0 and 21.");
            }

            if (running) {
                System.out.print("\nPress ENTER to continue...");
                scanner.nextLine();
            }
        }
        scanner.close();
    }

    private static void displayMainMenu(Restaurant restaurant) {
        String userLabel = restaurant.getCurrentCustomer() != null
                ? restaurant.getCurrentCustomer().getName() + " (" + restaurant.getCurrentCustomer().getPhone() + ")"
                : "Guest (Not logged in)";

        System.out.println("\n=======================================================");
        System.out.println("              ORDERVERSE - MAIN MENU");
        System.out.println("  Active User: " + userLabel);
        System.out.println("=======================================================");
        System.out.println("  -- ACCOUNT & MENU --");
        System.out.println("   1. Customer Registration / Login");
        System.out.println("   2. View Food Menu");
        System.out.println("   3. Search Food");
        System.out.println("   4. Filter Food by Category");
        System.out.println("   5. View Best Sellers");
        System.out.println("   6. Food Recommendations");
        System.out.println("  -- CART & CHECKOUT --");
        System.out.println("   7. Add Food to Cart");
        System.out.println("   8. View Cart");
        System.out.println("   9. Modify Cart");
        System.out.println("  10. Remove Food from Cart");
        System.out.println("  11. Apply Coupon");
        System.out.println("  12. Checkout and Payment");
        System.out.println("  -- ORDERS --");
        System.out.println("  13. View Order History");
        System.out.println("  14. Cancel Order");
        System.out.println("  15. Reorder Previous Order");
        System.out.println("  -- RESERVATIONS & FEEDBACK --");
        System.out.println("  16. Make Reservation");
        System.out.println("  17. View Reservations");
        System.out.println("  18. Cancel Reservation");
        System.out.println("  19. Submit Feedback");
        System.out.println("  20. View Feedback");
        System.out.println("  -- SYSTEM --");
        System.out.println("   0. Restaurant Info, Live Stock & Saved Reports");
        System.out.println("  21. Exit");
        System.out.println("=======================================================");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[Error] Please enter a valid whole number.");
            }
        }
    }
}