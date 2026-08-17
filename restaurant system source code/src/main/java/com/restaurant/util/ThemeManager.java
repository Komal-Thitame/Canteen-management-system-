package com.restaurant.util;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.awt.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ThemeManager {
    private static final Logger logger = Logger.getLogger(ThemeManager.class.getName());
    private static boolean isDarkMode = false;

    public static boolean isDarkMode() {
        return isDarkMode;
    }

    public static void toggleTheme() {
        try {
            if (isDarkMode) {
                UIManager.setLookAndFeel(new FlatLightLaf());
                isDarkMode = false;
                logger.info("Theme switched to Light Mode.");
            } else {
                UIManager.setLookAndFeel(new FlatDarkLaf());
                isDarkMode = true;
                logger.info("Theme switched to Dark Mode.");
            }
            
            // Update UI for all open frames and windows dynamically
            for (Window window : Window.getWindows()) {
                SwingUtilities.updateComponentTreeUI(window);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to toggle visual theme", e);
        }
    }

    public static void initializeTheme() {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            isDarkMode = false;
            logger.info("Visual theme initialized to Light Mode.");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to initialize visual theme", e);
        }
    }
}
