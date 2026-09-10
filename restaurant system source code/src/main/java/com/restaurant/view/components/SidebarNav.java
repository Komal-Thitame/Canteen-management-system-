package com.restaurant.view.components;

import com.restaurant.model.User;
import com.restaurant.util.ThemeManager;
import com.restaurant.view.style.UIStyle;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Modern Left Sidebar Navigation Drawer
 */
public class SidebarNav extends JPanel {

    private JPanel navItemsPanel;
    private List<JButton> navButtons = new ArrayList<>();
    private JButton activeButton = null;
    private Consumer<String> onNavigate;

    public SidebarNav(String brandSubtitle, User currentUser, Consumer<String> onNavigate, Runnable onLogout) {
        this.onNavigate = onNavigate;
        setPreferredSize(new Dimension(230, 0));
        setBackground(new Color(15, 23, 42)); // Slate 900
        setLayout(new BorderLayout());

        // Header: Brand logo & title
        JPanel headerPanel = new JPanel(new BorderLayout(8, 4));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel logoLabel = new JLabel("🍽️ SmartCanteen");
        logoLabel.setFont(UIStyle.FONT_TITLE);
        logoLabel.setForeground(Color.WHITE);
        headerPanel.add(logoLabel, BorderLayout.NORTH);

        JLabel subtitle = new JLabel(brandSubtitle.toUpperCase());
        subtitle.setFont(UIStyle.FONT_BADGE);
        subtitle.setForeground(new Color(148, 163, 184)); // Slate 400
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // Center: Navigation Items
        navItemsPanel = new JPanel();
        navItemsPanel.setOpaque(false);
        navItemsPanel.setLayout(new BoxLayout(navItemsPanel, BoxLayout.Y_AXIS));
        navItemsPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane navScroll = new JScrollPane(navItemsPanel);
        navScroll.setOpaque(false);
        navScroll.getViewport().setOpaque(false);
        navScroll.setBorder(null);
        navScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(navScroll, BorderLayout.CENTER);

        // Footer: User profile pill & controls
        JPanel footerPanel = new JPanel(new BorderLayout(8, 8));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // User info box
        JPanel userBox = new JPanel(new BorderLayout(8, 2));
        userBox.setOpaque(false);

        JLabel userLabel = new JLabel("👤 " + (currentUser != null ? currentUser.getUsername() : "User"));
        userLabel.setFont(UIStyle.FONT_BOLD_BODY);
        userLabel.setForeground(Color.WHITE);
        userBox.add(userLabel, BorderLayout.NORTH);

        String role = currentUser != null ? currentUser.getRole() : "";
        JLabel roleLabel = new JLabel(role);
        roleLabel.setFont(UIStyle.FONT_CAPTION);
        roleLabel.setForeground(new Color(148, 163, 184));
        userBox.add(roleLabel, BorderLayout.SOUTH);

        footerPanel.add(userBox, BorderLayout.CENTER);

        // Bottom Action Bar (Theme toggle + Logout)
        JPanel actionsBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actionsBar.setOpaque(false);

        JButton themeBtn = new JButton("🌓");
        themeBtn.setToolTipText("Toggle Dark/Light Mode");
        themeBtn.setFocusPainted(false);
        themeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        themeBtn.addActionListener(e -> ThemeManager.toggleTheme());
        actionsBar.add(themeBtn);

        JButton logoutBtn = new JButton("⬅️ Logout");
        logoutBtn.setFont(UIStyle.FONT_BADGE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBackground(new Color(239, 68, 68));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            if (onLogout != null) onLogout.run();
        });
        actionsBar.add(logoutBtn);

        footerPanel.add(actionsBar, BorderLayout.SOUTH);
        add(footerPanel, BorderLayout.SOUTH);
    }

    public void addNavItem(String label, String cardKey, String emoji) {
        JButton btn = new JButton(emoji + "  " + label);
        btn.setFont(UIStyle.FONT_BODY);
        btn.setForeground(new Color(203, 213, 225)); // Slate 300
        btn.setBackground(new Color(15, 23, 42));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(206, 40));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        btn.addActionListener(e -> {
            setActiveButton(btn);
            if (onNavigate != null) {
                onNavigate.accept(cardKey);
            }
        });

        navButtons.add(btn);
        navItemsPanel.add(btn);
        navItemsPanel.add(Box.createRigidArea(new Dimension(0, 4)));

        // Select first by default
        if (navButtons.size() == 1) {
            setActiveButton(btn);
        }
    }

    public void addLogoutButton(Runnable onLogout) {
        JButton btn = new JButton("⬅️  Logout / Back");
        btn.setFont(UIStyle.FONT_BOLD_BODY);
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(220, 38, 38));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(206, 40));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btn.addActionListener(e -> {
            if (onLogout != null) onLogout.run();
        });
        navItemsPanel.add(Box.createRigidArea(new Dimension(0, 16)));
        navItemsPanel.add(btn);
    }

    private void setActiveButton(JButton btn) {
        if (activeButton != null) {
            activeButton.setBackground(new Color(15, 23, 42));
            activeButton.setForeground(new Color(203, 213, 225));
            activeButton.setFont(UIStyle.FONT_BODY);
        }
        activeButton = btn;
        if (activeButton != null) {
            activeButton.setBackground(new Color(59, 130, 246)); // Blue highlight
            activeButton.setForeground(Color.WHITE);
            activeButton.setFont(UIStyle.FONT_BOLD_BODY);
        }
    }
}
