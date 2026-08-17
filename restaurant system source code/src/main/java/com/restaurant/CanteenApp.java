package com.restaurant;

import com.restaurant.controller.DatabaseHelper;
import com.restaurant.util.ThemeManager;
import com.restaurant.view.LoginFrame;

import javax.swing.*;

public class CanteenApp {
    public static void main(String[] args) {
        // Initialize visual theme (FlatLaf Light Mode by default)
        ThemeManager.initializeTheme();

        // Initialize Database and tables (create schemas + seed data if empty)
        DatabaseHelper.initializeDatabase();

        // Launch Authentication GUI
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
