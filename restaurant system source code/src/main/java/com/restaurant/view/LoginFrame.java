package com.restaurant.view;

import com.restaurant.controller.AuthController;
import com.restaurant.model.User;
import com.restaurant.util.ThemeManager;
import com.restaurant.view.style.UIStyle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Modern Split-Screen Authentication Frame
 * Features branded hero banner, tabbed login/registration, and 1-click demo fillers.
 */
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
        setTitle("SmartCanteen - Enterprise Authentication Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(780, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // Split Layout: Left Hero Banner, Right Form Panel
        JPanel mainContainer = new JPanel(new GridLayout(1, 2));

        // 1. Left Hero Banner Panel
        JPanel heroPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(30, 58, 138), // Deep Blue #1E3A8A
                    getWidth(), getHeight(), new Color(15, 23, 42) // Slate 900
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        heroPanel.setLayout(new BoxLayout(heroPanel, BoxLayout.Y_AXIS));
        heroPanel.setBorder(BorderFactory.createEmptyBorder(40, 30, 40, 30));

        JLabel brandLogo = new JLabel("🍽️ SmartCanteen");
        brandLogo.setFont(UIStyle.FONT_HERO);
        brandLogo.setForeground(Color.WHITE);
        heroPanel.add(brandLogo);

        JLabel tagLine = new JLabel("Campus Dining & Kitchen Automation");
        tagLine.setFont(UIStyle.FONT_SUBTITLE);
        tagLine.setForeground(new Color(147, 197, 253)); // Soft Sky
        heroPanel.add(tagLine);

        heroPanel.add(Box.createRigidArea(new Dimension(0, 24)));

        // Feature Highlights
        addFeatureBullet(heroPanel, "⚡ Instant Token Queue & Live Kitchen KDS");
        addFeatureBullet(heroPanel, "💳 Cashless Wallet & Instant Recharge");
        addFeatureBullet(heroPanel, "🧾 Automated iText PDF Tax Invoices");
        addFeatureBullet(heroPanel, "📊 Real-time Revenue Analytics & Restock Alerts");

        heroPanel.add(Box.createVerticalGlue());

        JLabel versionBadge = new JLabel("v2.0 • MVC Architecture • MySQL • FlatLaf");
        versionBadge.setFont(UIStyle.FONT_CAPTION);
        versionBadge.setForeground(new Color(148, 163, 184));
        heroPanel.add(versionBadge);

        mainContainer.add(heroPanel);

        // 2. Right Form Container Panel
        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Top bar: Theme Switcher
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topBar.setOpaque(false);
        JButton themeBtn = new JButton("🌓");
        themeBtn.setToolTipText("Toggle Dark/Light Mode");
        themeBtn.setFocusPainted(false);
        themeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        themeBtn.addActionListener(e -> ThemeManager.toggleTheme());
        topBar.add(themeBtn);
        formContainer.add(topBar, BorderLayout.NORTH);

        // Center: Tabbed Login / Register
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIStyle.FONT_BOLD_BODY);
        tabbedPane.addTab("  Sign In  ", createLoginPanel());
        tabbedPane.addTab("  Register  ", createRegisterPanel());
        formContainer.add(tabbedPane, BorderLayout.CENTER);

        mainContainer.add(formContainer);
        add(mainContainer, BorderLayout.CENTER);
    }

    private void addFeatureBullet(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIStyle.FONT_BODY);
        label.setForeground(new Color(226, 232, 240));
        label.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        panel.add(label);
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        // Quick Demo Chips
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JPanel chipPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        chipPanel.setBorder(BorderFactory.createTitledBorder("Quick Demo Login"));

        JButton adminChip = createQuickChip("👑 Admin", "admin", "admin");
        JButton studentChip = createQuickChip("🎓 Student", "student", "student");
        JButton staffChip = createQuickChip("👨‍🍳 Staff", "staff", "staff");

        chipPanel.add(adminChip);
        chipPanel.add(studentChip);
        chipPanel.add(staffChip);
        panel.add(chipPanel, gbc);

        // Username
        gbc.gridy = 1; gbc.gridwidth = 1;
        panel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        loginUsernameField = new JTextField(14);
        loginUsernameField.setFont(UIStyle.FONT_BODY);
        loginUsernameField.setPreferredSize(new Dimension(180, 32));
        panel.add(loginUsernameField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        loginPasswordField = new JPasswordField(14);
        loginPasswordField.setFont(UIStyle.FONT_BODY);
        loginPasswordField.setPreferredSize(new Dimension(180, 32));
        panel.add(loginPasswordField, gbc);

        // Show Password Checkbox
        gbc.gridx = 1; gbc.gridy = 3;
        JCheckBox showPassCheck = new JCheckBox("Show Password");
        showPassCheck.setFont(UIStyle.FONT_CAPTION);
        showPassCheck.addActionListener(e -> {
            loginPasswordField.setEchoChar(showPassCheck.isSelected() ? (char) 0 : '•');
        });
        panel.add(showPassCheck, gbc);

        // Login Button
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 6, 6, 6);
        JButton loginButton = UIStyle.createPrimaryButton("LOG IN  ➔");
        loginButton.setPreferredSize(new Dimension(200, 38));
        loginButton.addActionListener(this::handleLogin);
        panel.add(loginButton, gbc);

        return panel;
    }

    private JButton createQuickChip(String label, String u, String p) {
        JButton btn = new JButton(label);
        btn.setFont(UIStyle.FONT_CAPTION);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            loginUsernameField.setText(u);
            loginPasswordField.setText(p);
            handleLogin(null); // Auto-submit for instant demo convenience!
        });
        return btn;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 6, 5, 6);

        // Username
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        registerUsernameField = new JTextField(14);
        registerUsernameField.setFont(UIStyle.FONT_BODY);
        registerUsernameField.setPreferredSize(new Dimension(180, 30));
        panel.add(registerUsernameField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        registerPasswordField = new JPasswordField(14);
        registerPasswordField.setFont(UIStyle.FONT_BODY);
        registerPasswordField.setPreferredSize(new Dimension(180, 30));
        panel.add(registerPasswordField, gbc);

        // Confirm Password
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Confirm:"), gbc);
        gbc.gridx = 1;
        registerConfirmPasswordField = new JPasswordField(14);
        registerConfirmPasswordField.setFont(UIStyle.FONT_BODY);
        registerConfirmPasswordField.setPreferredSize(new Dimension(180, 30));
        panel.add(registerConfirmPasswordField, gbc);

        // Role
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        roleComboBox = new JComboBox<>(new String[]{"STUDENT", "STAFF"});
        roleComboBox.setFont(UIStyle.FONT_BODY);
        panel.add(roleComboBox, gbc);

        // Register Button
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 6, 6, 6);
        JButton registerButton = UIStyle.createSuccessButton("CREATE ACCOUNT");
        registerButton.setPreferredSize(new Dimension(200, 36));
        registerButton.addActionListener(this::handleRegister);
        panel.add(registerButton, gbc);

        return panel;
    }

    private void handleLogin(ActionEvent e) {
        String username = loginUsernameField.getText().trim();
        String password = new String(loginPasswordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Incomplete Fields", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User user = authController.login(username, password);
        if (user != null) {
            this.dispose();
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
            JOptionPane.showMessageDialog(this, "Invalid credentials! Use demo buttons above or register a new user.", "Login Failed", JOptionPane.ERROR_MESSAGE);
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

        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.", "Weak Password", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Mismatch", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean success = authController.register(username, password, role);
        if (success) {
            JOptionPane.showMessageDialog(this, "Account created successfully! You can now log in.", "Account Registered", JOptionPane.INFORMATION_MESSAGE);
            registerUsernameField.setText("");
            registerPasswordField.setText("");
            registerConfirmPasswordField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Registration failed. Username already exists.", "Duplicate User", JOptionPane.ERROR_MESSAGE);
        }
    }
}
