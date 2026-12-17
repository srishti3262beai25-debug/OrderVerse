-- ============================================================================
-- OrderVerse - Restaurant Ordering System
-- Complete MySQL Database Schema & Initial Seed Data
-- ============================================================================

CREATE DATABASE IF NOT EXISTS restaurant_db;
USE restaurant_db;

-- Drop child tables first (respecting Foreign Key order)
DROP TABLE IF EXISTS feedback;
DROP TABLE IF EXISTS order_history;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS reservations;
DROP TABLE IF EXISTS inventory;
DROP TABLE IF EXISTS food_items;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS coupons;
DROP TABLE IF EXISTS customers;

-- 1. Categories Table
CREATE TABLE categories (
    category_id INT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(200)
);

-- 2. Food_Items Table
CREATE TABLE food_items (
    item_id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category_id INT NOT NULL,
    price DOUBLE NOT NULL,
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- 3. Inventory Table
CREATE TABLE inventory (
    item_id INT PRIMARY KEY,
    stock_quantity INT NOT NULL DEFAULT 0,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (item_id) REFERENCES food_items(item_id)
        ON UPDATE CASCADE ON DELETE CASCADE
);

-- 4. Customers Table
CREATE TABLE customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 5. Coupons Table
CREATE TABLE coupons (
    coupon_code VARCHAR(30) PRIMARY KEY,
    discount_type VARCHAR(20) NOT NULL,   -- PERCENT or FLAT
    discount_value DOUBLE NOT NULL,
    min_order_amount DOUBLE NOT NULL DEFAULT 0.0,
    valid_until DATE NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

-- 6. Orders Table
CREATE TABLE orders (
    order_id VARCHAR(30) PRIMARY KEY,
    customer_id INT NOT NULL,
    subtotal DOUBLE NOT NULL,
    coupon_code VARCHAR(30) NULL,
    discount_amount DOUBLE NOT NULL DEFAULT 0.0,
    tax_amount DOUBLE NOT NULL DEFAULT 0.0,
    final_amount DOUBLE NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    transaction_id VARCHAR(60) NOT NULL,
    status VARCHAR(20) NOT NULL,
    order_time VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (coupon_code) REFERENCES coupons(coupon_code)
        ON UPDATE CASCADE ON DELETE SET NULL
);

-- 7. Order_Items Table
CREATE TABLE order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(30) NOT NULL,
    item_id INT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    category_name VARCHAR(50) NOT NULL,
    unit_price DOUBLE NOT NULL,
    quantity INT NOT NULL,
    total_price DOUBLE NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
        ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES food_items(item_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- 8. Order_History Table
CREATE TABLE order_history (
    history_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(30) NOT NULL,
    customer_id INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    remarks VARCHAR(200),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
        ON DELETE CASCADE,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON DELETE CASCADE
);

-- 9. Reservations Table
CREATE TABLE reservations (
    reservation_id VARCHAR(30) PRIMARY KEY,
    customer_id INT NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    reservation_date DATE NOT NULL,
    reservation_time VARCHAR(20) NOT NULL,
    guests INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON DELETE CASCADE
);

-- 10. Feedback Table
CREATE TABLE feedback (
    feedback_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_id VARCHAR(30) NULL,
    item_id INT NULL,
    rating INT NOT NULL,
    message VARCHAR(300),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON DELETE CASCADE,
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
        ON DELETE SET NULL,
    FOREIGN KEY (item_id) REFERENCES food_items(item_id)
        ON DELETE SET NULL
);

-- ============================================================================
-- INITIAL SEED DATA (Categories, Food Items, Inventory, Coupons)
-- ============================================================================

INSERT INTO categories (category_id, category_name, description) VALUES
(1, 'Starters', 'Appetizers and crispy snacks'),
(2, 'Main Course', 'Signature curries, dals and biryanis'),
(3, 'Breads', 'Freshly baked tandoori breads'),
(4, 'Beverages', 'Refreshing drinks, tea and coffee'),
(5, 'Desserts', 'Traditional Indian sweets');

INSERT INTO food_items (item_id, name, category_id, price, is_available) VALUES
(101, 'Paneer Tikka (6 Pcs)', 1, 240.00, TRUE),
(102, 'Crispy Corn & Chilli', 1, 180.00, TRUE),
(103, 'Veg Spring Rolls', 1, 160.00, TRUE),
(104, 'Paneer Butter Masala', 2, 260.00, TRUE),
(105, 'Dal Makhani', 2, 220.00, TRUE),
(106, 'Butter Chicken', 2, 320.00, TRUE),
(107, 'Veg Dum Biryani', 2, 210.00, TRUE),
(108, 'Garlic Butter Naan', 3, 55.00, TRUE),
(109, 'Butter Roti', 3, 25.00, TRUE),
(110, 'Laccha Paratha', 3, 45.00, TRUE),
(111, 'Sweet Punjabi Lassi', 4, 70.00, TRUE),
(112, 'Masala Chai', 4, 40.00, TRUE),
(113, 'Cold Coffee', 4, 120.00, TRUE),
(114, 'Gulab Jamun (2 Pcs)', 5, 80.00, TRUE),
(115, 'Kesar Rasmalai (2 Pcs)', 5, 110.00, FALSE);

INSERT INTO inventory (item_id, stock_quantity) VALUES
(101, 20),
(102, 25),
(103, 18),
(104, 30),
(105, 25),
(106, 20),
(107, 40),
(108, 50),
(109, 60),
(110, 35),
(111, 40),
(112, 50),
(113, 30),
(114, 25),
(115, 0);

INSERT INTO coupons (coupon_code, discount_type, discount_value, min_order_amount, valid_until, is_active) VALUES
('WELCOME10', 'PERCENT', 10.0, 300.00, '2027-12-31', TRUE),
('SAVE50', 'FLAT', 50.0, 250.00, '2027-12-31', TRUE),
('FOOD15', 'PERCENT', 15.0, 800.00, '2027-12-31', TRUE),
('EXPIRED20', 'PERCENT', 20.0, 200.00, '2024-01-01', TRUE);
