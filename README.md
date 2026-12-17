# OrderVerse - Restaurant Ordering System

Upgraded console-based Java & MySQL project with **40 beginner-friendly Java classes**, JDBC persistence, File Handling, Multithreading, Inventory Management, Coupons, Reservations, Recommendations, and Feedback.

## Project Structure (40 Java Classes)

- `com.restaurant` (`Main`, `Restaurant`, `RestaurantInfo`)
- `com.restaurant.model` (`Customer`, `FoodItem`, `Category`, `Inventory`, `CartItem`, `Order`, `OrderItem`, `Reservation`, `Coupon`, `Feedback`)
- `com.restaurant.payment` (`Payment`, `CashPayment`, `UpiPayment`, `CardPayment`, `PaymentProcessor`)
- `com.restaurant.db` (`DatabaseConnection`, `OrderRepository`)
- `com.restaurant.util` (`FileManager`)
- `com.restaurant.service` (`CustomerRegistration`, `CustomerValidator`, `Menu`, `CategoryFilter`, `FoodSearch`, `StockManager`, `Cart`, `BillCalculator`, `CouponManager`, `ReceiptGenerator`, `OrderManager`, `OrderHistory`, `OrderCancellation`, `ReorderManager`, `ReservationManager`, `FeedbackManager`, `BestSellerManager`, `RecommendationManager`, `KitchenManager`)

## How to Run

1. Run `database_setup.sql` in MySQL to create `restaurant_db` (10 tables + initial categories, food items, inventory, coupons).
2. Copy `config/db.properties.example` to `config/db.properties` and enter your local MySQL password.
3. Run `.\run.bat` or run in terminal:
   ```powershell
   dir /s /B src\*.java > sources.txt
   javac -cp "lib/*" -d bin @sources.txt
   del sources.txt
   java -cp "bin;lib/*" com.restaurant.Main
   ```