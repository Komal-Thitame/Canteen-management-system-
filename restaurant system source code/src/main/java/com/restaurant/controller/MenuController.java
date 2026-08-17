package com.restaurant.controller;

import com.restaurant.model.FoodItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MenuController {

    public List<FoodItem> getAllFoodItems() {
        List<FoodItem> list = new ArrayList<>();
        String sql = "SELECT * FROM food ORDER BY f_category, f_name";
        try (Connection con = DatabaseHelper.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                list.add(new FoodItem(
                    rs.getInt("f_id"),
                    rs.getString("f_name"),
                    rs.getString("f_category"),
                    rs.getDouble("f_prize"),
                    rs.getInt("f_quantity"),
                    rs.getBoolean("f_availability")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<FoodItem> getFoodItemsByCategory(String category) {
        List<FoodItem> list = new ArrayList<>();
        String sql = "SELECT * FROM food WHERE f_category = ? ORDER BY f_name";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            
            pstmt.setString(1, category);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new FoodItem(
                        rs.getInt("f_id"),
                        rs.getString("f_name"),
                        rs.getString("f_category"),
                        rs.getDouble("f_prize"),
                        rs.getInt("f_quantity"),
                        rs.getBoolean("f_availability")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addFoodItem(FoodItem item) {
        String sql = "INSERT INTO food (f_name, f_category, f_prize, f_quantity, f_availability) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            
            pstmt.setString(1, item.getfName());
            pstmt.setString(2, item.getfCategory());
            pstmt.setDouble(3, item.getfPrize());
            pstmt.setInt(4, item.getfQuantity());
            pstmt.setBoolean(5, item.isfAvailability());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateFoodItem(FoodItem item) {
        String sql = "UPDATE food SET f_name = ?, f_category = ?, f_prize = ?, f_quantity = ?, f_availability = ? WHERE f_id = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            
            pstmt.setString(1, item.getfName());
            pstmt.setString(2, item.getfCategory());
            pstmt.setDouble(3, item.getfPrize());
            pstmt.setInt(4, item.getfQuantity());
            pstmt.setBoolean(5, item.isfAvailability());
            pstmt.setInt(6, item.getfId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteFoodItem(int fId) {
        String sql = "DELETE FROM food WHERE f_id = ?";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            
            pstmt.setInt(1, fId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<FoodItem> getLowStockItems(int threshold) {
        List<FoodItem> list = new ArrayList<>();
        String sql = "SELECT * FROM food WHERE f_quantity <= ? ORDER BY f_quantity ASC";
        try (Connection con = DatabaseHelper.getConnection();
             PreparedStatement pstmt = con.prepareStatement(sql)) {
            
            pstmt.setInt(1, threshold);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new FoodItem(
                        rs.getInt("f_id"),
                        rs.getString("f_name"),
                        rs.getString("f_category"),
                        rs.getDouble("f_prize"),
                        rs.getInt("f_quantity"),
                        rs.getBoolean("f_availability")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
