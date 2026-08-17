package com.restaurant.controller;

import com.restaurant.util.HashUtil;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseHelper {
    private static final Logger logger = Logger.getLogger(DatabaseHelper.class.getName());
    
    private static final String URL_WITHOUT_DB = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DB_NAME = "restaurantmanagement";
    private static final String URL_WITH_DB = "jdbc:mysql://localhost:3306/" + DB_NAME + "?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = ""; // Default empty password for local XAMPP/MySQL

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "MySQL JDBC Driver not found!", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL_WITH_DB, USER, PASS);
    }

    public static void initializeDatabase() {
        try (Connection con = DriverManager.getConnection(URL_WITHOUT_DB, USER, PASS);
             Statement stmt = con.createStatement()) {
            
            // Create database
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            logger.info("Database verified/created.");

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to create database. Ensure MySQL is running on port 3306 with user 'root' and no password.", e);
            return;
        }

        // Connect to database and create tables
        try (Connection con = getConnection();
             Statement stmt = con.createStatement()) {

            // Create users table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                    "user_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "username VARCHAR(50) NOT NULL UNIQUE," +
                    "password VARCHAR(255) NOT NULL," +
                    "role VARCHAR(20) NOT NULL," +
                    "wallet_balance DOUBLE DEFAULT 0.0" +
                    ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Create food table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS food (" +
                    "f_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "f_name VARCHAR(100) NOT NULL UNIQUE," +
                    "f_category VARCHAR(50) NOT NULL," +
                    "f_prize DOUBLE NOT NULL," +
                    "f_quantity INT NOT NULL DEFAULT 0," + // inventory stock
                    "f_availability BOOLEAN DEFAULT TRUE" +
                    ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Create orders table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS orders (" +
                    "order_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "user_id INT NOT NULL," +
                    "order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "status VARCHAR(20) NOT NULL DEFAULT 'PENDING'," +
                    "payment_method VARCHAR(20) NOT NULL," +
                    "total_amount DOUBLE NOT NULL," +
                    "token_number INT NOT NULL," +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE" +
                    ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Create order items table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS order_items (" +
                    "order_item_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "order_id INT NOT NULL," +
                    "f_id INT NOT NULL," +
                    "quantity INT NOT NULL," +
                    "price DOUBLE NOT NULL," +
                    "FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE," +
                    "FOREIGN KEY (f_id) REFERENCES food(f_id) ON DELETE CASCADE" +
                    ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Create feedback table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS feedback (" +
                    "feedback_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "order_id INT NOT NULL," +
                    "rating INT NOT NULL," +
                    "comments TEXT," +
                    "FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE" +
                    ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // Create transactions table for wallet credits and debits ledger
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS transactions (" +
                    "transaction_id INT AUTO_INCREMENT PRIMARY KEY," +
                    "user_id INT NOT NULL," +
                    "amount DOUBLE NOT NULL," +
                    "type VARCHAR(10) NOT NULL," + // 'CREDIT' or 'DEBIT'
                    "description VARCHAR(255) NOT NULL," +
                    "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE" +
                    ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            logger.info("Tables verified/created successfully.");

            // Seed initial data if tables are empty
            seedInitialData(con);

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error initializing tables:", e);
        }
    }

    private static void seedInitialData(Connection con) throws SQLException {
        // 1. Seed Users (check individually so pre-existing databases get them)
        String[] defaultUsers = {"admin", "student", "staff"};
        String[] defaultRoles = {"ADMIN", "STUDENT", "STAFF"};
        double[] defaultBalances = {0.0, 500.0, 0.0};
        
        String checkUserSQL = "SELECT COUNT(*) FROM users WHERE username = ?";
        String insertUserSQL = "INSERT INTO users (username, password, role, wallet_balance) VALUES (?, ?, ?, ?)";
        
        for (int i = 0; i < defaultUsers.length; i++) {
            try (PreparedStatement checkPstmt = con.prepareStatement(checkUserSQL)) {
                checkPstmt.setString(1, defaultUsers[i]);
                try (ResultSet rs = checkPstmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        try (PreparedStatement insertPstmt = con.prepareStatement(insertUserSQL)) {
                            insertPstmt.setString(1, defaultUsers[i]);
                            insertPstmt.setString(2, HashUtil.hashPassword(defaultUsers[i]));
                            insertPstmt.setString(3, defaultRoles[i]);
                            insertPstmt.setDouble(4, defaultBalances[i]);
                            insertPstmt.executeUpdate();
                            System.out.println("Seeded default user: " + defaultUsers[i]);
                        }
                    }
                }
            }
        }

        // 2. Seed Food
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM food")) {
            if (rs.next() && rs.getInt(1) == 0) {
                System.out.println("Seeding default menu items...");
                String insertFoodSQL = "INSERT INTO food (f_name, f_category, f_prize, f_quantity, f_availability) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = con.prepareStatement(insertFoodSQL)) {
                    // Breakfast
                    addFoodItem(pstmt, "Aloo Paratha", "Breakfast", 40.0, 50);
                    addFoodItem(pstmt, "Poha", "Breakfast", 30.0, 40);
                    addFoodItem(pstmt, "Idli Sambar", "Breakfast", 50.0, 30);

                    // Lunch
                    addFoodItem(pstmt, "Veg Thali", "Lunch", 120.0, 25);
                    addFoodItem(pstmt, "Chicken Biryani", "Lunch", 180.0, 35);
                    addFoodItem(pstmt, "Paneer Butter Masala", "Lunch", 150.0, 20);

                    // Snacks
                    addFoodItem(pstmt, "Samosa", "Snacks", 15.0, 80);
                    addFoodItem(pstmt, "Veg Sandwich", "Snacks", 60.0, 30);
                    addFoodItem(pstmt, "French Fries", "Snacks", 80.0, 25);

                    // Beverages
                    addFoodItem(pstmt, "Masala Tea", "Beverages", 15.0, 100);
                    addFoodItem(pstmt, "Cold Coffee", "Beverages", 50.0, 40);
                    addFoodItem(pstmt, "Fresh Lime Soda", "Beverages", 40.0, 50);

                    System.out.println("Default menu items seeded.");
                }
            }
        }
    }

    private static void addFoodItem(PreparedStatement pstmt, String name, String category, double price, int qty) throws SQLException {
        pstmt.setString(1, name);
        pstmt.setString(2, category);
        pstmt.setDouble(3, price);
        pstmt.setInt(4, qty);
        pstmt.setBoolean(5, true);
        pstmt.executeUpdate();
    }
}
