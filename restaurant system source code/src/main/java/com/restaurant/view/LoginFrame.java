package com.restaurant.view;

import com.restaurant.controller.AuthController;
import com.restaurant.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginFrame extends JFrame {
    private AuthController authController;

    private JTextField loginUsernameField;
    private JPasswordField loginPasswordField;
    
    private JTextField registerUsernameField;
    private JPasswordField registerPasswordField;
    private JPasswordField registerConfirmPasswordField;
    private JComboBox<String> roleComboBox;

    public LoginFrame() {
        authController = new AuthController();
        prepareGUI();
    }

    private void prepareGUI() {
        setTitle("Campus Canteen System - Authentication");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 480);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(41, 128, 185)); // Sleek Blue
        headerPanel.setPreferredSize(new Dimension(420, 80));
        headerPanel.setLayout(new GridBagLayout());
        GridBagConstraints hGbc = new GridBagConstraints();
        
        JLabel titleLabel = new JLabel("CAMPUS CANTEEN");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        hGbc.gridx = 0; hGbc.gridy = 0; hGbc.weightx = 1.0;
        hGbc.anchor = GridBagConstraints.CENTER;
        hGbc.insets = new Insets(0, 50, 0, 0);
        headerPanel.add(titleLabel, hGbc);
        
        JButton themeBtn = new JButton("🌓");
        themeBtn.setToolTipText("Toggle Dark/Light Mode");
        themeBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        themeBtn.addActionListener(e -> com.restaurant.util.ThemeManager.toggleTheme());
        hGbc.gridx = 1; hGbc.weightx = 0.0;
        hGbc.anchor = GridBagConstraints.EAST;
        hGbc.insets = new Insets(0, 0, 0, 10);
        headerPanel.add(themeBtn, hGbc);
        
        add(headerPanel, BorderLayout.NORTH);

        // Tabbed Pane for Login vs Register
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        tabbedPane.addTab("Sign In", createLoginPanel());
        tabbedPane.addTab("Register", createRegisterPanel());

        add(tabbedPane, BorderLayout.CENTER);

        // Footer Panel
        JPanel footerPanel = new JPanel();
        footerPanel.setPreferredSize(new Dimension(420, 30));
        JLabel copyLabel = new JLabel("© 2026 Campus Canteen Management System");
        copyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        copyLabel.setForeground(Color.GRAY);
        footerPanel.add(copyLabel);
        add(footerPanel, BorderLayout.SOUTH);
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Username
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        loginUsernameField = new JTextField(15);
        loginUsernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(loginUsernameField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        loginPasswordField = new JPasswordField(15);
        loginPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(loginPasswordField, gbc);

        // Login Button
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 10, 10);
        JButton loginButton = new JButton("LOG IN");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setBackground(new Color(41, 128, 185));
        loginButton.setForeground(Color.WHITE);
        loginButton.setPreferredSize(new Dimension(100, 35));
        loginButton.addActionListener(this::handleLogin);
        panel.add(loginButton, gbc);

        return panel;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        // Username
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        registerUsernameField = new JTextField(15);
        registerUsernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(registerUsernameField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        registerPasswordField = new JPasswordField(15);
        registerPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(registerPasswordField, gbc);

        // Confirm Password
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.0;
        panel.add(new JLabel("Confirm Password:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        registerConfirmPasswordField = new JPasswordField(15);
        registerConfirmPasswordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(registerConfirmPasswordField, gbc);

        // Role
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.0;
        panel.add(new JLabel("Role:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        roleComboBox = new JComboBox<>(new String[]{"STUDENT", "STAFF"});
        roleComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(roleComboBox, gbc);

        // Register Button
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 8, 8, 8);
        JButton registerButton = new JButton("SIGN UP");
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        registerButton.setBackground(new Color(39, 174, 96));
        registerButton.setForeground(Color.WHITE);
        registerButton.setPreferredSize(new Dimension(100, 35));
        registerButton.addActionListener(this::handleRegister);
        panel.add(registerButton, gbc);

        return panel;
    }

    private void handleLogin(ActionEvent e) {
        String username = loginUsernameField.getText().trim();
        String password = new String(loginPasswordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User user = authController.login(username, password);
        if (user != null) {
            JOptionPane.showMessageDialog(this, "Welcome back, " + user.getUsername() + "!", "Login Success", JOptionPane.INFORMATION_MESSAGE);
            this.dispose();
            
            // Redirect based on role
            switch (user.getRole().toUpperCase()) {
                case "ADMIN":
                    new AdminDashboard(user).setVisible(true);
                    break;
                case "STUDENT":
                    new StudentDashboard(user).setVisible(true);
                    break;
                case "STAFF":
                    new StaffDashboard(user).setVisible(true);
                    break;
            }
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister(ActionEvent e) {
        String username = registerUsernameField.getText().trim();
        String password = new String(registerPasswordField.getPassword()).trim();
        String confirmPassword = new String(registerConfirmPasswordField.getPassword()).trim();
        String role = (String) roleComboBox.getSelectedItem();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean success = authController.register(username, password, role);
        if (success) {
            JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            // Clear fields
            registerUsernameField.setText("");
            registerPasswordField.setText("");
            registerConfirmPasswordField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed. Username may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
