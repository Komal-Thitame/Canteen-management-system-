package com.restaurant.controller;

import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.Feedback;
import com.restaurant.model.User;
import com.restaurant.model.Transaction;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OrderController {
    private static final Logger logger = Logger.getLogger(OrderController.class.getName());

    public Order placeOrder(User user, List<OrderItem> items, String paymentMethod) throws Exception {
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DatabaseHelper.getConnection();
            con.setAutoCommit(false); // Transaction management

            // 1. Calculate Grand Total and Validate Stock
            double grandTotal = 0;
            for (OrderItem item : items) {
                // Fetch current price and stock
                String checkStockSQL = "SELECT f_prize, f_quantity, f_availability FROM food WHERE f_id = ?";
                try (PreparedStatement stockPstmt = con.prepareStatement(checkStockSQL)) {
                    stockPstmt.setInt(1, item.getfId());
                    try (ResultSet stockRs = stockPstmt.executeQuery()) {
                        if (stockRs.next()) {
                            double price = stockRs.getDouble("f_prize");
                            int stock = stockRs.getInt("f_quantity");
                            boolean available = stockRs.getBoolean("f_availability");

                            if (!available || stock < item.getQuantity()) {
                                throw new Exception("Insufficient stock or unavailable item: " + item.getFoodName());
                            }
                            item.setPrice(price); // Set actual database price
                            grandTotal += price * item.getQuantity();
                        } else {
                            throw new Exception("Item not found: " + item.getFoodName());
                        }
                    }
                }
            }

            // 2. Validate and Deduct Wallet Balance if applicable
            if ("WALLET".equalsIgnoreCase(paymentMethod)) {
                double currentBalance = 0;
                String checkBalanceSQL = "SELECT wallet_balance FROM users WHERE user_id = ?";
                try (PreparedStatement balancePstmt = con.prepareStatement(checkBalanceSQL)) {
                    balancePstmt.setInt(1, user.getUserId());
                    try (ResultSet balanceRs = balancePstmt.executeQuery()) {
                        if (balanceRs.next()) {
                            currentBalance = balanceRs.getDouble("wallet_balance");
                        }
                    }
                }

                if (currentBalance < grandTotal) {
                    throw new Exception("Insufficient wallet balance! Please add funds.");
                }

                // Deduct Balance
                String deductSQL = "UPDATE users SET wallet_balance = wallet_balance - ? WHERE user_id = ?";
                try (PreparedStatement deductPstmt = con.prepareStatement(deductSQL)) {
                    deductPstmt.setDouble(1, grandTotal);
                    deductPstmt.setInt(2, user.getUserId());
                    deductPstmt.executeUpdate();
                }
                user.setWalletBalance(currentBalance - grandTotal);
            }

            // 3. Generate Token Number (incremental for today)
            int tokenNumber = 101; // Base token
            String tokenSQL = "SELECT COUNT(*) FROM orders WHERE DATE(order_date) = CURDATE()";
            try (Statement tokenStmt = con.createStatement();
                 ResultSet tokenRs = tokenStmt.executeQuery(tokenSQL)) {
                if (tokenRs.next()) {
                    tokenNumber += tokenRs.getInt(1);
                }
            }

            // 4. Create Order
            String insertOrderSQL = "INSERT INTO orders (user_id, status, payment_method, total_amount, token_number) VALUES (?, ?, ?, ?, ?)";
            pstmt = con.prepareStatement(insertOrderSQL, Statement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, user.getUserId());
            pstmt.setString(2, "PENDING");
            pstmt.setString(3, paymentMethod.toUpperCase());
            pstmt.setDouble(4, grandTotal);
            pstmt.setInt(5, tokenNumber);
            pstmt.executeUpdate();

            rs = pstmt.getGeneratedKeys();
            int orderId = 0;
            if (rs.next()) {
                orderId = rs.getInt(1);
            }

            // 5. Create Order Items and Update Inventory Stock
            String insertItemSQL = "INSERT INTO order_items (order_id, f_id, quantity, price) VALUES (?, ?, ?, ?)";
            String updateStockSQL = "UPDATE food SET f_quantity = f_quantity - ? WHERE f_id = ?";
            
            try (PreparedStatement itemPstmt = con.prepareStatement(insertItemSQL);
                 PreparedStatement stockUpdatePstmt = con.prepareStatement(updateStockSQL)) {
                
                for (OrderItem item : items) {
                    // Insert order item
                    itemPstmt.setInt(1, orderId);
                    itemPstmt.setInt(2, item.getfId());
                    itemPstmt.setInt(3, item.getQuantity());
                    itemPstmt.setDouble(4, item.getPrice());
                    itemPstmt.addBatch();

                    // Update food stock
                    stockUpdatePstmt.setInt(1, item.getQuantity());
                    stockUpdatePstmt.setInt(2, item.getfId());
                    stockUpdatePstmt.addBatch();
                }
                itemPstmt.executeBatch();
                stockUpdatePstmt.executeBatch();
            }

            // Record transaction ledger entry if paid with wallet
            if ("WALLET".equalsIgnoreCase(paymentMethod)) {
                String logTxSQL = "INSERT INTO transactions (user_id, amount, type, description) VALUES (?, ?, ?, ?)";
                try (PreparedStatement logTxPstmt = con.prepareStatement(logTxSQL)) {
                    logTxPstmt.setInt(1, user.getUserId());
                    logTxPstmt.setDouble(2, grandTotal);
                    logTxPstmt.setString(3, "DEBIT");
                    logTxPstmt.setString(4, "Payment for Order #" + orderId + " (Token: " + tokenNumber + ")");
                    logTxPstmt.executeUpdate();
                }
            }

            con.commit(); // Commit transaction

            // Fetch newly created order details (e.g. date)
            Order createdOrder = new Order();
            createdOrder.setOrderId(orderId);
            createdOrder.setUserId(user.getUserId());
            createdOrder.setPaymentMethod(paymentMethod.toUpperCase());
            createdOrder.setTotalAmount(grandTotal);
            createdOrder.setTokenNumber(tokenNumber);
            createdOrder.setStatus("PENDING");
            
            String fetchOrderSQL = "SELECT order_date FROM orders WHERE order_id = ?";
            try (PreparedStatement fetchPstmt = con.prepareStatement(fetchOrderSQL)) {
                fetchPstmt.setInt(1, orderId);
                try (ResultSet fetchRs = fetchPstmt.executeQuery()) {
                    if (fetchRs.next()) {
                        createdOrder.setOrderDate(fetchRs.getTimestamp("order_date"));
                    }
                }
            }

            return createdOrder;

        } catch (Exception e) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException se) { se.printStackTrace(); }
            }
            throw e;
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException se) { se.printStackTrace(); }
            if (pstmt != null) try { pstmt.close(); } catch (SQLException se) { se.printStackTrace(); }
            if (con != null) try { con.close(); } catch (SQLException se) { se.printStackTrace(); }
        }
    }

    public boolean updateOrderStatus(int orderId, String newStatus) {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, newStatus.toUpperCase());
            pstmt.setInt(2, orderId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Order> getUserOrders(int userId) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY order_date DESC";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order o = new Order(
                        rs.getInt("order_id"),
                        rs.getInt("user_id"),
                        rs.getTimestamp("order_date"),
                        rs.getString("status"),
                        rs.getString("payment_method"),
                        rs.getDouble("total_amount"),
                        rs.getInt("token_number")
                    );
                    o.setItems(getOrderItems(o.getOrderId()));
                    list.add(o);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error fetching user orders", e);
        }
        return list;
    }

    public List<Order> getLiveOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, u.username FROM orders o JOIN users u ON o.user_id = u.user_id WHERE o.status != 'COMPLETED' ORDER BY o.order_date ASC";
        try (Connection con = DatabaseHelper.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Order o = new Order(
                    rs.getInt("order_id"),
                    rs.getInt("user_id"),
                    rs.getTimestamp("order_date"),
                    rs.getString("status"),
                    rs.getString("payment_method"),
                    rs.getDouble("total_amount"),
                    rs.getInt("token_number")
                );
                o.setCustomerUsername(rs.getString("username"));
                o.setItems(getOrderItems(o.getOrderId()));
                list.add(o);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error fetching live kitchen orders", e);
        }
        return list;
    }

    public List<Order> getActiveQueueOrders() {
        return getLiveOrders();
    }

    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY order_date DESC";
        try (Connection con = DatabaseHelper.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Order(
                    rs.getInt("order_id"),
                    rs.getInt("user_id"),
                    rs.getTimestamp("order_date"),
                    rs.getString("status"),
                    rs.getString("payment_method"),
                    rs.getDouble("total_amount"),
                    rs.getInt("token_number")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> list = new ArrayList<>();
        String sql = "SELECT oi.*, f.f_name FROM order_items oi JOIN food f ON oi.f_id = f.f_id WHERE oi.order_id = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem(
                        rs.getInt("order_item_id"),
                        rs.getInt("order_id"),
                        rs.getInt("f_id"),
                        rs.getInt("quantity"),
                        rs.getDouble("price")
                    );
                    item.setFoodName(rs.getString("f_name"));
                    list.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addWalletBalance(int userId, double amount) {
        Connection con = null;
        try {
            con = DatabaseHelper.getConnection();
            con.setAutoCommit(false);

            String updateSQL = "UPDATE users SET wallet_balance = wallet_balance + ? WHERE user_id = ?";
            try (PreparedStatement pstmt = con.prepareStatement(updateSQL)) {
                pstmt.setDouble(1, amount);
                pstmt.setInt(2, userId);
                int rows = pstmt.executeUpdate();
                if (rows == 0) {
                    con.rollback();
                    return false;
                }
            }

            String logTxSQL = "INSERT INTO transactions (user_id, amount, type, description) VALUES (?, ?, ?, ?)";
            try (PreparedStatement logTxPstmt = con.prepareStatement(logTxSQL)) {
                logTxPstmt.setInt(1, userId);
                logTxPstmt.setDouble(2, amount);
                logTxPstmt.setString(3, "CREDIT");
                logTxPstmt.setString(4, "Wallet Recharge (Online)");
                logTxPstmt.executeUpdate();
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error adding wallet balance", e);
            if (con != null) {
                try { con.rollback(); } catch (SQLException se) { logger.log(Level.SEVERE, "Rollback failed", se); }
            }
        } finally {
            if (con != null) {
                try { con.close(); } catch (SQLException se) { logger.log(Level.SEVERE, "Close failed", se); }
            }
        }
        return false;
    }

    public double getWalletBalance(int userId) {
        String sql = "SELECT wallet_balance FROM users WHERE user_id = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("wallet_balance");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    // Reports Logic
    public double getTotalRevenue() {
        String sql = "SELECT SUM(total_amount) FROM orders WHERE status = 'COMPLETED'";
        try (Connection con = DatabaseHelper.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public int getTotalOrdersCount() {
        String sql = "SELECT COUNT(*) FROM orders";
        try (Connection con = DatabaseHelper.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public Map<String, Double> getSalesByCategory() {
        Map<String, Double> salesMap = new HashMap<>();
        String sql = "SELECT f.f_category, SUM(oi.quantity * oi.price) " +
                     "FROM order_items oi " +
                     "JOIN food f ON oi.f_id = f.f_id " +
                     "JOIN orders o ON oi.order_id = o.order_id " +
                     "WHERE o.status = 'COMPLETED' " +
                     "GROUP BY f.f_category";
        
        try (Connection con = DatabaseHelper.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                salesMap.put(rs.getString(1), rs.getDouble(2));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salesMap;
    }

    // Feedback
    public boolean addFeedback(int orderId, int rating, String comments) {
        String sql = "INSERT INTO feedback (order_id, rating, comments) VALUES (?, ?, ?)";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setInt(1, orderId);
            pstmt.setInt(2, rating);
            pstmt.setString(3, comments);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Feedback> getAllFeedback() {
        List<Feedback> list = new ArrayList<>();
        String sql = "SELECT fb.*, u.username FROM feedback fb " +
                     "JOIN orders o ON fb.order_id = o.order_id " +
                     "JOIN users u ON o.user_id = u.user_id " +
                     "ORDER BY fb.feedback_id DESC";
        try (Connection con = DatabaseHelper.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Feedback f = new Feedback(
                    rs.getInt("feedback_id"),
                    rs.getInt("order_id"),
                    rs.getInt("rating"),
                    rs.getString("comments")
                );
                f.setUsername(rs.getString("username"));
                list.add(f);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error fetching all feedback", e);
        }
        return list;
    }

    public List<Transaction> getUserTransactions(int userId) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE user_id = ? ORDER BY timestamp DESC";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(
                        rs.getInt("transaction_id"),
                        rs.getInt("user_id"),
                        rs.getDouble("amount"),
                        rs.getString("type"),
                        rs.getString("description"),
                        rs.getTimestamp("timestamp")
                    ));
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error fetching transactions for user: " + userId, e);
        }
        return list;
    }

    public List<Transaction> getAllTransactions() {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY timestamp DESC";
        try (Connection con = DatabaseHelper.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Transaction(
                    rs.getInt("transaction_id"),
                    rs.getInt("user_id"),
                    rs.getDouble("amount"),
                    rs.getString("type"),
                    rs.getString("description"),
                    rs.getTimestamp("timestamp")
                ));
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error fetching all transactions", e);
        }
        return list;
    }
}
