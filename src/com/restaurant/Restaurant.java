package com.restaurant;

import com.restaurant.db.DatabaseConnection;
import com.restaurant.db.OrderRepository;
import com.restaurant.model.Coupon;
import com.restaurant.model.Customer;
import com.restaurant.model.FoodItem;
import com.restaurant.model.Inventory;
import com.restaurant.model.Order;
import com.restaurant.model.Reservation;
import com.restaurant.payment.PaymentProcessor;
import com.restaurant.service.BestSellerManager;
import com.restaurant.service.BillCalculator;
import com.restaurant.service.Cart;
import com.restaurant.service.CategoryFilter;
import com.restaurant.service.CouponManager;
import com.restaurant.service.CustomerRegistration;
import com.restaurant.service.FeedbackManager;
import com.restaurant.service.FoodSearch;
import com.restaurant.service.Menu;
import com.restaurant.service.OrderCancellation;
import com.restaurant.service.OrderHistory;
import com.restaurant.service.OrderManager;
import com.restaurant.service.ReceiptGenerator;
import com.restaurant.service.RecommendationManager;
import com.restaurant.service.ReorderManager;
import com.restaurant.service.ReservationManager;
import com.restaurant.service.StockManager;
import com.restaurant.util.FileManager;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Coordinates all restaurant operations cleanly between Main and the service layer.
 */
public class Restaurant {
    private RestaurantInfo restaurantInfo;
    private FileManager fileManager;
    private OrderRepository orderRepository;
    private CustomerRegistration customerRegistration;
    private Menu menu;
    private CategoryFilter categoryFilter;
    private FoodSearch foodSearch;
    private StockManager stockManager;
    private Cart cart;
    private BillCalculator billCalculator;
    private CouponManager couponManager;
    private PaymentProcessor paymentProcessor;
    private ReceiptGenerator receiptGenerator;
    private OrderManager orderManager;
    private OrderHistory orderHistory;
    private OrderCancellation orderCancellation;
    private ReorderManager reorderManager;
    private ReservationManager reservationManager;
    private FeedbackManager feedbackManager;
    private BestSellerManager bestSellerManager;
    private RecommendationManager recommendationManager;

    private Customer currentCustomer;
    private Coupon appliedCoupon;

    public Restaurant() {
        this.restaurantInfo = new RestaurantInfo("OrderVerse Restaurant", "Rajpura, Punjab", "9876543210");
        this.fileManager = new FileManager();
        this.orderRepository = new OrderRepository();
        this.customerRegistration = new CustomerRegistration();
        this.menu = new Menu();
        this.categoryFilter = new CategoryFilter();
        this.foodSearch = new FoodSearch();
        this.stockManager = new StockManager();
        this.cart = new Cart();
        this.billCalculator = new BillCalculator();
        this.couponManager = new CouponManager();
        this.paymentProcessor = new PaymentProcessor();
        this.receiptGenerator = new ReceiptGenerator(fileManager);
        this.orderManager = new OrderManager(orderRepository, stockManager, billCalculator,
                couponManager, paymentProcessor, receiptGenerator, fileManager);
        this.orderHistory = new OrderHistory(orderRepository);
        this.orderCancellation = new OrderCancellation(orderRepository, stockManager, fileManager);
        this.reorderManager = new ReorderManager(orderRepository, menu, billCalculator, fileManager);
        this.reservationManager = new ReservationManager(fileManager);
        this.feedbackManager = new FeedbackManager(orderRepository, fileManager);
        this.bestSellerManager = new BestSellerManager();
        this.recommendationManager = new RecommendationManager();
    }

    public boolean checkDatabase() {
        return DatabaseConnection.testConnection();
    }

    public Customer getCurrentCustomer() {
        return currentCustomer;
    }

    public String getRestaurantName() {
        return restaurantInfo.getRestaurantName();
    }

    public void handleCustomerMenu(Scanner scanner) {
        System.out.println("\n--- CUSTOMER REGISTRATION & LOGIN ---");
        System.out.println("  1. Register New Customer");
        System.out.println("  2. Login Using Registered Phone Number");
        System.out.println("  3. View Current Customer Profile");
        int opt = readInt(scanner, "Choose option (1-3): ");

        if (opt == 1) {
            System.out.print("Enter Full Name        : ");
            String name = scanner.nextLine();
            System.out.print("Enter 10-digit Phone   : ");
            String phone = scanner.nextLine();
            System.out.print("Enter Email Address    : ");
            String email = scanner.nextLine();

            Customer registered = customerRegistration.registerCustomer(name, phone, email);
            if (registered != null) {
                currentCustomer = registered;
                fileManager.logActivity("New customer registered: " + registered.getName()
                        + " (" + registered.getPhone() + ")");
                System.out.println("\n[Success] Registration complete! Logged in as " + registered.getName());
                registered.displayCustomerDetails();
            }
        } else if (opt == 2) {
            System.out.print("Enter Registered 10-digit Phone Number: ");
            String phone = scanner.nextLine();
            Customer existing = customerRegistration.findCustomerByPhone(phone);
            if (existing != null) {
                currentCustomer = existing;
                System.out.println("\n[Welcome Back] Logged in as " + existing.getName() + "!");
                existing.displayCustomerDetails();
            } else {
                System.out.println("[Not Found] No customer registered with phone " + phone.trim() + ".");
            }
        } else if (opt == 3) {
            if (currentCustomer == null) {
                System.out.println("[Notice] No customer currently logged in.");
            } else {
                System.out.println("\n--- CURRENT CUSTOMER PROFILE ---");
                currentCustomer.displayCustomerDetails();
            }
        } else {
            System.out.println("[Error] Invalid option.");
        }
    }

    private boolean ensureCustomerLoggedIn(Scanner scanner) {
        if (currentCustomer != null) {
            return true;
        }
        System.out.println("\n[Notice] Please register or log in with your phone number first.");
        handleCustomerMenu(scanner);
        return currentCustomer != null;
    }

    public void handleViewFoodMenu(Scanner scanner) {
        System.out.println("\n--- VIEW FOOD MENU ---");
        System.out.println("  1. Display All Food Items");
        System.out.println("  2. Display Available Items Only");
        System.out.println("  3. Display Unavailable / Out-of-Stock Items");
        int opt = readInt(scanner, "Choose view (1-3): ");

        if (opt == 1) {
            menu.displayAllItems();
        } else if (opt == 2) {
            menu.displayAvailableItems();
        } else if (opt == 3) {
            menu.displayUnavailableItems();
        } else {
            System.out.println("[Error] Invalid view choice.");
        }
    }

    public void handleSearchFood(Scanner scanner) {
        System.out.println("\n--- SEARCH FOOD ---");
        System.out.println("  1. Search by Food ID");
        System.out.println("  2. Search by Food Name");
        int opt = readInt(scanner, "Choose search mode (1-2): ");

        if (opt == 1) {
            int id = readInt(scanner, "Enter Food Item ID: ");
            foodSearch.searchById(id);
        } else if (opt == 2) {
            System.out.print("Enter food name or keyword (e.g., Paneer, Naan): ");
            String keyword = scanner.nextLine();
            foodSearch.searchByName(keyword);
        } else {
            System.out.println("[Error] Invalid search option.");
        }
    }

    public void handleFilterByCategory(Scanner scanner) {
        categoryFilter.showCategories(menu);
        int catId = readInt(scanner, "Enter Category ID to filter: ");
        categoryFilter.filterByCategoryId(catId);
    }

    public void handleViewBestSellers() {
        bestSellerManager.displayBestSellers();
    }

    public void handleRecommendations(Scanner scanner) {
        System.out.println("\n--- FOOD RECOMMENDATIONS ---");
        System.out.println("  1. Personalized / Popular Available Dishes");
        System.out.println("  2. Suggest Available Dishes from a Category");
        int opt = readInt(scanner, "Choose option (1-2): ");

        if (opt == 1) {
            recommendationManager.displayRecommendations(currentCustomer, null);
        } else if (opt == 2) {
            categoryFilter.showCategories(menu);
            System.out.print("Enter Category Name (e.g., Starters, Main Course, Beverages): ");
            String catName = scanner.nextLine();
            recommendationManager.displayRecommendations(currentCustomer, catName);
        } else {
            System.out.println("[Error] Invalid option.");
        }
    }

    public void handleAddToCart(Scanner scanner) {
        menu.displayAvailableItems();
        int id = readInt(scanner, "\nEnter Food Item ID to add (or 0 to cancel): ");
        if (id == 0) {
            return;
        }
        FoodItem item = menu.getItem(id);
        if (item == null) {
            System.out.println("[Error] Food Item ID " + id + " does not exist.");
            return;
        }
        if (!item.isAvailable()) {
            System.out.println("[Error] " + item.getName() + " is currently OUT OF STOCK.");
            return;
        }
        int qty = readInt(scanner, "Enter quantity for " + item.getName()
                + " (Available: " + item.getStockQuantity() + "): ");
        cart.addItem(item, qty);
    }

    public void handleViewCart() {
        cart.displayCart(billCalculator, appliedCoupon);
    }

    public void handleModifyCart(Scanner scanner) {
        cart.displayCart(billCalculator, appliedCoupon);
        if (cart.isEmpty()) {
            return;
        }
        int id = readInt(scanner, "\nEnter Food Item ID to modify: ");
        int newQty = readInt(scanner, "Enter new quantity: ");
        int available = stockManager.getAvailableStock(id);
        cart.updateQuantity(id, newQty, available);
    }

    public void handleRemoveFromCart(Scanner scanner) {
        cart.displayCart(billCalculator, appliedCoupon);
        if (cart.isEmpty()) {
            return;
        }
        int id = readInt(scanner, "\nEnter Food Item ID to remove: ");
        if (cart.removeItem(id)) {
            System.out.println("[Success] Item removed from cart.");
            if (cart.isEmpty()) {
                appliedCoupon = null;
            }
        } else {
            System.out.println("[Error] Item ID " + id + " was not found in your cart.");
        }
    }

    public void handleApplyCoupon(Scanner scanner) {
        if (cart.isEmpty()) {
            System.out.println("[Notice] Add items to your cart before applying a coupon.");
            return;
        }
        couponManager.displayAvailableCoupons();
        System.out.print("\nEnter Coupon Code (or type CLEAR to remove coupon): ");
        String code = scanner.nextLine().trim();

        if ("CLEAR".equalsIgnoreCase(code)) {
            appliedCoupon = null;
            System.out.println("[Notice] Coupon removed.");
            return;
        }

        Coupon validated = couponManager.validateCoupon(code, cart.getSubtotal());
        if (validated != null) {
            appliedCoupon = validated;
            System.out.println("[Success] Coupon '" + validated.getCouponCode() + "' applied!");
            cart.displayCart(billCalculator, appliedCoupon);
        }
    }

    public void handleCheckout(Scanner scanner) {
        if (!ensureCustomerLoggedIn(scanner)) {
            return;
        }
        if (cart.isEmpty()) {
            System.out.println("[Error] Your cart is empty! Add items first.");
            return;
        }

        if (appliedCoupon == null) {
            System.out.print("Do you want to apply a coupon before paying? (y/n): ");
            String ans = scanner.nextLine().trim();
            if ("y".equalsIgnoreCase(ans) || "yes".equalsIgnoreCase(ans)) {
                handleApplyCoupon(scanner);
            }
        }

        Order placed = orderManager.placeOrder(scanner, currentCustomer, cart, appliedCoupon);
        if (placed != null) {
            appliedCoupon = null;
        }
    }

    public void handleViewOrderHistory(Scanner scanner) {
        if (!ensureCustomerLoggedIn(scanner)) {
            return;
        }
        System.out.println("\n--- VIEW ORDER HISTORY ---");
        System.out.println("  1. Sort by Latest Date (Comparable)");
        System.out.println("  2. Sort by Highest Bill Amount (Comparator)");
        int sortChoice = readInt(scanner, "Choose sorting option (1-2): ");

        ArrayList<Order> list = orderHistory.displayCustomerOrders(currentCustomer.getCustomerId(), sortChoice);
        if (list.isEmpty()) {
            return;
        }

        System.out.print("\nEnter Order ID to inspect receipt/items (or press ENTER to skip): ");
        String orderId = scanner.nextLine().trim();
        if (!orderId.isEmpty()) {
            Order found = orderRepository.getOrderById(orderId.toUpperCase());
            if (found != null && found.getCustomerId() == currentCustomer.getCustomerId()) {
                orderHistory.displayOrderDetails(found);
                fileManager.readAndPrintFile(fileManager.getReceiptPath(found.getOrderId()));
            } else {
                System.out.println("[Notice] Order not found under your account.");
            }
        }
    }

    public void handleCancelOrder(Scanner scanner) {
        if (!ensureCustomerLoggedIn(scanner)) {
            return;
        }
        ArrayList<Order> list = orderHistory.displayCustomerOrders(currentCustomer.getCustomerId(), 1);
        if (list.isEmpty()) {
            return;
        }
        System.out.print("\nEnter Order ID to cancel: ");
        String orderId = scanner.nextLine();
        orderCancellation.cancelOrder(currentCustomer.getCustomerId(), orderId);
    }

    public void handleReorder(Scanner scanner) {
        if (!ensureCustomerLoggedIn(scanner)) {
            return;
        }
        ArrayList<Order> list = orderHistory.displayCustomerOrders(currentCustomer.getCustomerId(), 1);
        if (list.isEmpty()) {
            return;
        }
        System.out.print("\nEnter previous Order ID to reorder: ");
        String orderId = scanner.nextLine();
        appliedCoupon = null;
        reorderManager.reorder(currentCustomer.getCustomerId(), orderId, cart);
    }

    public void handleMakeReservation(Scanner scanner) {
        if (!ensureCustomerLoggedIn(scanner)) {
            return;
        }
        System.out.println("\n--- MAKE TABLE RESERVATION ---");
        System.out.println("Booking under: " + currentCustomer.getName() + " (" + currentCustomer.getPhone() + ")");
        System.out.print("Enter Reservation Date (YYYY-MM-DD, e.g., 2026-12-25): ");
        String dateStr = scanner.nextLine();
        System.out.print("Enter Time Slot (e.g., 07:00 PM or 08:30 PM): ");
        String timeSlot = scanner.nextLine();
        int guests = readInt(scanner, "Enter Number of Guests (1-20): ");

        Reservation res = reservationManager.createReservation(currentCustomer, dateStr, timeSlot, guests);
        if (res != null) {
            System.out.println("\n[SUCCESS] Table Reservation Confirmed!");
            System.out.println("  Reservation ID : " + res.getReservationId());
            System.out.println("  Date & Time    : " + res.getReservationDate() + " at " + res.getReservationTime());
            System.out.println("  Guests         : " + res.getGuests());
        }
    }

    public void handleViewReservations(Scanner scanner) {
        if (!ensureCustomerLoggedIn(scanner)) {
            return;
        }
        reservationManager.displayCustomerReservations(currentCustomer.getCustomerId());
    }

    public void handleCancelReservation(Scanner scanner) {
        if (!ensureCustomerLoggedIn(scanner)) {
            return;
        }
        reservationManager.displayCustomerReservations(currentCustomer.getCustomerId());
        System.out.print("\nEnter Reservation ID to cancel (e.g., RES-5001): ");
        String resId = scanner.nextLine();
        reservationManager.cancelReservation(currentCustomer.getCustomerId(), resId);
    }

    public void handleSubmitFeedback(Scanner scanner) {
        if (!ensureCustomerLoggedIn(scanner)) {
            return;
        }
        orderHistory.displayCustomerOrders(currentCustomer.getCustomerId(), 1);
        System.out.print("\nEnter Order ID (e.g., ORD-1001, or press ENTER to skip): ");
        String orderId = scanner.nextLine();
        int itemId = readInt(scanner, "Enter Food Item ID for item feedback (or 0 for general order): ");
        int rating = readInt(scanner, "Enter Rating (1 to 5): ");
        System.out.print("Enter Feedback Message: ");
        String message = scanner.nextLine();

        if (feedbackManager.submitFeedback(currentCustomer.getCustomerId(), orderId, itemId, rating, message)) {
            System.out.println("[Success] Thank you for your feedback! Feedback report updated.");
        }
    }

    public void handleViewFeedback(Scanner scanner) {
        feedbackManager.displayFeedbackHistory();
        System.out.print("\nDo you want to read the exported feedback_report.txt file? (y/n): ");
        String ans = scanner.nextLine().trim();
        if ("y".equalsIgnoreCase(ans) || "yes".equalsIgnoreCase(ans)) {
            feedbackManager.exportFeedbackReport();
            fileManager.readAndPrintFile(fileManager.getFeedbackReportPath());
        }
    }

    public void handleInfoAndReports(Scanner scanner) {
        System.out.println("\n--- RESTAURANT INFO, INVENTORY & SAVED REPORTS ---");
        System.out.println("  1. Restaurant Information");
        System.out.println("  2. View Live Inventory & Stock");
        System.out.println("  3. Generate & Read Restaurant Sales Report");
        System.out.println("  4. Read Feedback Report File");
        System.out.println("  5. Read Application Activity Log");
        int opt = readInt(scanner, "Choose option (1-5): ");

        if (opt == 1) {
            restaurantInfo.displayInfo();
        } else if (opt == 2) {
            ArrayList<Inventory> invList = stockManager.getAllInventory();
            System.out.println("\n==============================================================");
            System.out.println("                   LIVE INVENTORY STATUS                      ");
            System.out.println("==============================================================");
            System.out.printf(" %-5s | %-26s | %-18s%n", "ID", "Item Name", "Stock Status");
            System.out.println("--------------------------------------------------------------");
            for (Inventory inv : invList) {
                System.out.printf(" %-5d | %-26s | %-18s%n",
                        inv.getItemId(), inv.getItemName(), inv.getStatusLabel());
            }
            System.out.println("==============================================================");
        } else if (opt == 3) {
            String report = orderRepository.buildRestaurantReportText();
            fileManager.saveRestaurantReport(report);
            fileManager.readAndPrintFile(fileManager.getRestaurantReportPath());
        } else if (opt == 4) {
            feedbackManager.exportFeedbackReport();
            fileManager.readAndPrintFile(fileManager.getFeedbackReportPath());
        } else if (opt == 5) {
            fileManager.readAndPrintFile(fileManager.getActivityLogPath());
        } else {
            System.out.println("[Error] Invalid option.");
        }
    }

    private int readInt(Scanner scanner, String prompt) {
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