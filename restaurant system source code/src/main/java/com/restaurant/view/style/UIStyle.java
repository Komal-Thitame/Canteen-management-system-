package com.restaurant.view.style;

import javax.swing.*;
import java.awt.*;

/**
 * Unified Design System & Styling Constants
 * Provides modern color palettes, typography, padding, and UI helpers
 * compatible with FlatLaf Light & Dark themes.
 */
public class UIStyle {

    // Brand Colors
    public static final Color PRIMARY = new Color(59, 130, 246);      // Modern Blue #3B82F6
    public static final Color PRIMARY_DARK = new Color(29, 78, 216); // Deep Indigo #1D4ED8
    public static final Color PRIMARY_HOVER = new Color(37, 99, 235);
    public static final Color ACCENT = new Color(245, 158, 11);       // Amber #F59E0B
    public static final Color SUCCESS = new Color(16, 185, 129);     // Emerald #10B981
    public static final Color DANGER = new Color(239, 68, 68);        // Rose #EF4444
    public static final Color INFO = new Color(6, 182, 212);          // Cyan #06B6D4

    // Neutral Surfaces
    public static final Color CARD_BG_LIGHT = Color.WHITE;
    public static final Color CARD_BORDER_LIGHT = new Color(226, 232, 240); // #E2E8F0
    public static final Color TEXT_MUTED = new Color(100, 116, 139);         // #64748B
    public static final Color SIDEBAR_BG = new Color(30, 41, 59);            // Slate Dark #1E293B

    // Modern Typography
    public static final Font FONT_HERO = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD_BODY = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_CAPTION = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BADGE = new Font("Segoe UI", Font.BOLD, 11);

    // Dimension Helpers
    public static final int CORNER_RADIUS = 12;
    public static final int BUTTON_RADIUS = 8;

    /**
     * Creates a styled modern primary button with rounded corners
     */
    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD_BODY);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 20, 36));
        return btn;
    }

    /**
     * Creates a styled success button (green)
     */
    public static JButton createSuccessButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD_BODY);
        btn.setBackground(SUCCESS);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 20, 36));
        return btn;
    }

    /**
     * Creates a styled secondary/ghost button
     */
    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD_BODY);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 16, 36));
        return btn;
    }
}
