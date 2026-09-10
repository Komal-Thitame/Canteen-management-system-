-- ==========================================================
-- Campus Canteen & Restaurant Management System Database Schema
-- Database: restaurantmanagement
-- Engine: InnoDB | Charset: utf8mb4
-- ==========================================================

CREATE DATABASE IF NOT EXISTS `restaurantmanagement` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `restaurantmanagement`;

-- --------------------------------------------------------
-- 1. Users Table (Authentication, Roles & Wallet)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `users` (
  `user_id` INT AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `role` VARCHAR(20) NOT NULL, -- 'ADMIN', 'STUDENT', 'STAFF'
  `wallet_balance` DOUBLE DEFAULT 0.0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------------
-- 2. Food Menu Table
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `food` (
  `f_id` INT AUTO_INCREMENT PRIMARY KEY,
  `f_name` VARCHAR(100) NOT NULL UNIQUE,
  `f_category` VARCHAR(50) NOT NULL, -- 'Breakfast', 'Lunch', 'Snacks', 'Beverages'
  `f_prize` DOUBLE NOT NULL,
  `f_quantity` INT NOT NULL DEFAULT 0,
  `f_availability` BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------------
-- 3. Orders Table
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `orders` (
  `order_id` INT AUTO_INCREMENT PRIMARY KEY,
  `user_id` INT NOT NULL,
  `order_date` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- 'PENDING', 'PREPARING', 'READY', 'COMPLETED'
  `payment_method` VARCHAR(20) NOT NULL, -- 'WALLET', 'CASH ON COUNTER'
  `total_amount` DOUBLE NOT NULL,
  `token_number` INT NOT NULL,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------------
-- 4. Order Items Table
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `order_items` (
  `order_item_id` INT AUTO_INCREMENT PRIMARY KEY,
  `order_id` INT NOT NULL,
  `f_id` INT NOT NULL,
  `quantity` INT NOT NULL,
  `price` DOUBLE NOT NULL,
  FOREIGN KEY (`order_id`) REFERENCES `orders`(`order_id`) ON DELETE CASCADE,
  FOREIGN KEY (`f_id`) REFERENCES `food`(`f_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------------
-- 5. Feedback Table
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `feedback` (
  `feedback_id` INT AUTO_INCREMENT PRIMARY KEY,
  `order_id` INT NOT NULL,
  `rating` INT NOT NULL CHECK (`rating` BETWEEN 1 AND 5),
  `comments` TEXT,
  FOREIGN KEY (`order_id`) REFERENCES `orders`(`order_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- --------------------------------------------------------
-- 6. Transactions Ledger Table (Credits & Debits)
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `transactions` (
  `transaction_id` INT AUTO_INCREMENT PRIMARY KEY,
  `user_id` INT NOT NULL,
  `amount` DOUBLE NOT NULL,
  `type` VARCHAR(10) NOT NULL, -- 'CREDIT' or 'DEBIT'
  `description` VARCHAR(255) NOT NULL,
  `timestamp` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ==========================================================
-- Initial Seed Data (Automatic via DatabaseHelper.java)
-- ==========================================================
-- Passwords are encrypted with SHA-256:
-- 'admin'   -> 8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918
-- 'student' -> cd73502828457d15655bbd7a63fb0bc8203f9439202fa7143e1b5741b832b7d9
-- 'staff'   -> 10b2db842468413e11099684742a033f2c5896b025553e1a0ae5aaefb2cb5d01
INSERT IGNORE INTO `users` (`user_id`, `username`, `password`, `role`, `wallet_balance`) VALUES
(1, 'admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'ADMIN', 0.00),
(2, 'student', 'cd73502828457d15655bbd7a63fb0bc8203f9439202fa7143e1b5741b832b7d9', 'STUDENT', 500.00),
(3, 'staff', '10b2db842468413e11099684742a033f2c5896b025553e1a0ae5aaefb2cb5d01', 'STAFF', 0.00);

-- Default Menu Items
INSERT IGNORE INTO `food` (`f_id`, `f_name`, `f_category`, `f_prize`, `f_quantity`, `f_availability`) VALUES
(1, 'Aloo Paratha', 'Breakfast', 40.0, 50, TRUE),
(2, 'Poha', 'Breakfast', 30.0, 40, TRUE),
(3, 'Idli Sambar', 'Breakfast', 50.0, 30, TRUE),
(4, 'Veg Thali', 'Lunch', 120.0, 25, TRUE),
(5, 'Chicken Biryani', 'Lunch', 180.0, 35, TRUE),
(6, 'Paneer Butter Masala', 'Lunch', 150.0, 20, TRUE),
(7, 'Samosa', 'Snacks', 15.0, 80, TRUE),
(8, 'Veg Sandwich', 'Snacks', 60.0, 30, TRUE),
(9, 'French Fries', 'Snacks', 80.0, 25, TRUE),
(10, 'Masala Tea', 'Beverages', 15.0, 100, TRUE),
(11, 'Cold Coffee', 'Beverages', 50.0, 40, TRUE),
(12, 'Fresh Lime Soda', 'Beverages', 40.0, 50, TRUE);
