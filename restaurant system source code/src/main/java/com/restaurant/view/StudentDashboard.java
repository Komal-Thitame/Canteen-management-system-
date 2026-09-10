package com.restaurant.view;

import com.restaurant.controller.MenuController;
import com.restaurant.controller.OrderController;
import com.restaurant.model.FoodItem;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.Transaction;
import com.restaurant.model.User;
import com.restaurant.util.CSVExporter;
import com.restaurant.util.PDFReceiptGenerator;
import com.restaurant.view.components.SidebarNav;
import com.restaurant.view.components.StatusBadge;
import com.restaurant.view.style.UIStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Modern Student Portal
 * Features left sidebar drawer, menu filtering with quick category pills,
 * live side-cart with dynamic tax calculation, quick wallet recharge chips,
 * transaction ledger with CSV export, and digital receipt modal.
 */
public class StudentDashboard extends JFrame {
    private User currentUser;
    private MenuController menuController;
    private OrderController orderController;

    private CardLayout cardLayout;
    private JPanel mainContentPanel;

    // Browse & Cart State
    private List<OrderItem> cartItems;
    private List<FoodItem> currentMenuList;
    private String activeCategoryFilter = "ALL";

    // Menu UI
    private JTable menuTable;
    private DefaultTableModel menuModel;
    private JTextField searchField;

    // Cart UI
    private JTable cartTable;
    private DefaultTableModel cartModel;
    private JLabel subtotalLabel;
    private JLabel taxLabel;
    private JLabel totalLabel;
    private JComboBox<String> paymentMethodBox;

    // Wallet UI
    private JLabel walletBalanceLabel;
    private JTextField walletRechargeField;
    private JTable txTable;
    private DefaultTableModel txModel;
    private List<Transaction> txList;

    // History UI
    private JTable historyTable;
    private DefaultTableModel historyModel;
    private List<Order> userOrdersList;

    public StudentDashboard(User user) {
        this.currentUser = user;
        this.menuController = new MenuController();
        this.orderController = new OrderController();
        this.cartItems = new ArrayList<>();
        this.currentMenuList = new ArrayList<>();

        prepareGUI();
        refreshMenuList();
        refreshHistoryList();
        refreshTransactionList();
    }

    private void prepareGUI() {
        setTitle("SmartCanteen - Student Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. Sidebar Navigation
        SidebarNav sidebar = new SidebarNav("Student Portal", currentUser, this::switchView, () -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });

        sidebar.addNavItem("Browse & Order", "ORDER", "🍽️");
        sidebar.addNavItem("My Wallet & Ledger", "WALLET", "💳");
        sidebar.addNavItem("Order History", "HISTORY", "📜");
        sidebar.addLogoutButton(() -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });

        add(sidebar, BorderLayout.WEST);

        // 2. Main Content Area with Top Header Bar
        JPanel rightContainer = new JPanel(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        JLabel titleLbl = new JLabel("🎓 Student Dining & Ordering Portal");
        titleLbl.setFont(UIStyle.FONT_TITLE);
        topBar.add(titleLbl, BorderLayout.WEST);

        JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));

        JButton backBtn = new JButton("⬅️ Back to Login");
        backBtn.setFont(UIStyle.FONT_BOLD_BODY);
        backBtn.setBackground(new Color(239, 68, 68));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        topActions.add(backBtn);

        topBar.add(topActions, BorderLayout.EAST);
        rightContainer.add(topBar, BorderLayout.NORTH);

        // 3. Card Content Panel
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        mainContentPanel.add(createOrderPanel(), "ORDER");
        mainContentPanel.add(createWalletPanel(), "WALLET");
        mainContentPanel.add(createHistoryPanel(), "HISTORY");

        rightContainer.add(mainContentPanel, BorderLayout.CENTER);
        add(rightContainer, BorderLayout.CENTER);
    }

    private void switchView(String cardKey) {
        cardLayout.show(mainContentPanel, cardKey);
        if ("ORDER".equals(cardKey)) refreshMenuList();
        if ("WALLET".equals(cardKey)) refreshTransactionList();
        if ("HISTORY".equals(cardKey)) refreshHistoryList();
    }

    // -------------------------------------------------------------
    // CARD 1: Browse Menu & Active Cart Panel
    // -------------------------------------------------------------
    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));

        // LEFT: Menu Browser (Search + Category Pills + Menu Table)
        JPanel menuContainer = new JPanel(new BorderLayout(10, 10));

        // Top Filter Controls
        JPanel filterHeader = new JPanel(new BorderLayout(10, 8));

        // Live Search Bar
        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBox.add(new JLabel("🔍 Search Menu:"));
        searchField = new JTextField(15);
        searchField.setFont(UIStyle.FONT_BODY);
        searchField.setPreferredSize(new Dimension(180, 32));
        searchField.addCaretListener(e -> filterMenu());
        searchBox.add(searchField);
        filterHeader.add(searchBox, BorderLayout.WEST);

        // Category Filter Pills
        JPanel pillsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        String[] cats = {"ALL", "Breakfast", "Lunch", "Snacks", "Beverages"};
        for (String c : cats) {
            JButton pill = new JButton(c);
            pill.setFont(UIStyle.FONT_CAPTION);
            pill.setFocusPainted(false);
            pill.setCursor(new Cursor(Cursor.HAND_CURSOR));
            pill.addActionListener(e -> {
                activeCategoryFilter = c;
                filterMenu();
            });
            pillsPanel.add(pill);
        }
        filterHeader.add(pillsPanel, BorderLayout.EAST);
        menuContainer.add(filterHeader, BorderLayout.NORTH);

        // Menu Table
        String[] menuCols = {"ID", "Item Name", "Category", "Price (₹)", "Stock", "Available"};
        menuModel = new DefaultTableModel(menuCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        menuTable = new JTable(menuModel);
        menuTable.setRowHeight(28);
        menuTable.setFont(UIStyle.FONT_BODY);
        menuContainer.add(new JScrollPane(menuTable), BorderLayout.CENTER);

        // Add to cart bar
        JPanel addBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        addBar.add(new JLabel("Quantity:"));
        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        qtySpinner.setPreferredSize(new Dimension(65, 32));
        addBar.add(qtySpinner);

        JButton addToCartBtn = UIStyle.createPrimaryButton("+ Add to Cart");
        addToCartBtn.addActionListener(e -> {
            int selectedRow = menuTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select an item from the menu.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int fId = (int) menuTable.getValueAt(selectedRow, 0);
            int qty = (int) qtySpinner.getValue();

            FoodItem selectedItem = currentMenuList.stream().filter(f -> f.getfId() == fId).findFirst().orElse(null);
            if (selectedItem == null || !selectedItem.isfAvailability() || selectedItem.getfQuantity() <= 0) {
                JOptionPane.showMessageDialog(this, "Item is currently out of stock.", "Out of Stock", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (qty > selectedItem.getfQuantity()) {
                JOptionPane.showMessageDialog(this, "Only " + selectedItem.getfQuantity() + " units available in stock.", "Stock Limit Exceeded", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Check if already in cart
            boolean exists = false;
            for (OrderItem oi : cartItems) {
                if (oi.getfId() == selectedItem.getfId()) {
                    if (oi.getQuantity() + qty > selectedItem.getfQuantity()) {
                        JOptionPane.showMessageDialog(this, "Cannot add more. Reached available stock limit.", "Stock Limit", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    oi.setQuantity(oi.getQuantity() + qty);
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                cartItems.add(new OrderItem(0, 0, selectedItem.getfId(), selectedItem.getfName(), qty, selectedItem.getfPrize()));
            }
            refreshCartTable();
        });
        addBar.add(addToCartBtn);
        menuContainer.add(addBar, BorderLayout.SOUTH);

        panel.add(menuContainer, BorderLayout.CENTER);

        // RIGHT: Cart Panel (Live Side-Cart Drawer)
        JPanel cartContainer = new JPanel(new BorderLayout(8, 8));
        cartContainer.setPreferredSize(new Dimension(320, 0));
        cartContainer.setBorder(BorderFactory.createTitledBorder("🛒 Current Order Cart"));

        String[] cartCols = {"Item", "Qty", "Price", "Total (₹)"};
        cartModel = new DefaultTableModel(cartCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(24);
        cartContainer.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        // Cart Actions & Checkout
        JPanel checkoutBox = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JButton removeBtn = new JButton("Remove Item");
        removeBtn.setFont(UIStyle.FONT_CAPTION);
        removeBtn.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row != -1) {
                cartItems.remove(row);
                refreshCartTable();
            }
        });
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        checkoutBox.add(removeBtn, gbc);

        gbc.gridy = 1; gbc.gridwidth = 1;
        checkoutBox.add(new JLabel("Subtotal:"), gbc);
        gbc.gridx = 1;
        subtotalLabel = new JLabel("₹0.00");
        checkoutBox.add(subtotalLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        checkoutBox.add(new JLabel("GST Tax (5%):"), gbc);
        gbc.gridx = 1;
        taxLabel = new JLabel("₹0.00");
        checkoutBox.add(taxLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        JLabel totText = new JLabel("Net Total:");
        totText.setFont(UIStyle.FONT_BOLD_BODY);
        checkoutBox.add(totText, gbc);
        gbc.gridx = 1;
        totalLabel = new JLabel("₹0.00");
        totalLabel.setFont(UIStyle.FONT_BOLD_BODY);
        totalLabel.setForeground(UIStyle.PRIMARY);
        checkoutBox.add(totalLabel, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        checkoutBox.add(new JLabel("Pay Mode:"), gbc);
        gbc.gridx = 1;
        paymentMethodBox = new JComboBox<>(new String[]{"WALLET", "CASH ON COUNTER"});
        paymentMethodBox.setFont(UIStyle.FONT_BODY);
        checkoutBox.add(paymentMethodBox, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 6, 6, 6);
        JButton checkoutBtn = UIStyle.createSuccessButton("CONFIRM CHECKOUT  ➔");
        checkoutBtn.addActionListener(e -> handleCheckout());
        checkoutBox.add(checkoutBtn, gbc);

        cartContainer.add(checkoutBox, BorderLayout.SOUTH);
        panel.add(cartContainer, BorderLayout.EAST);

        return panel;
    }

    // -------------------------------------------------------------
    // CARD 2: Wallet & Ledger Panel
    // -------------------------------------------------------------
    private JPanel createWalletPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));

        // Top: Wallet Balance & Quick Recharge Card
        JPanel topBox = new JPanel(new BorderLayout(16, 12));
        topBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));

        JPanel balBox = new JPanel(new GridLayout(2, 1, 0, 4));
        balBox.setOpaque(false);
        JLabel balTitle = new JLabel("CURRENT PREPAID WALLET BALANCE");
        balTitle.setFont(UIStyle.FONT_BADGE);
        balTitle.setForeground(UIStyle.TEXT_MUTED);
        balBox.add(balTitle);

        walletBalanceLabel = new JLabel(String.format("₹%.2f", currentUser.getWalletBalance()));
        walletBalanceLabel.setFont(UIStyle.FONT_HERO);
        walletBalanceLabel.setForeground(UIStyle.PRIMARY);
        balBox.add(walletBalanceLabel);
        topBox.add(balBox, BorderLayout.WEST);

        // Recharge Form with Quick Amount Chips
        JPanel rechargeControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        rechargeControls.setOpaque(false);

        JButton chip100 = new JButton("+₹100");
        chip100.addActionListener(e -> walletRechargeField.setText("100"));
        JButton chip200 = new JButton("+₹200");
        chip200.addActionListener(e -> walletRechargeField.setText("200"));
        JButton chip500 = new JButton("+₹500");
        chip500.addActionListener(e -> walletRechargeField.setText("500"));

        rechargeControls.add(chip100);
        rechargeControls.add(chip200);
        rechargeControls.add(chip500);

        walletRechargeField = new JTextField(6);
        walletRechargeField.setFont(UIStyle.FONT_BODY);
        walletRechargeField.setPreferredSize(new Dimension(80, 32));
        rechargeControls.add(walletRechargeField);

        JButton rechargeBtn = UIStyle.createSuccessButton("Recharge ⚡");
        rechargeBtn.addActionListener(e -> handleRecharge());
        rechargeControls.add(rechargeBtn);

        topBox.add(rechargeControls, BorderLayout.EAST);
        panel.add(topBox, BorderLayout.NORTH);

        // Center: Transaction Ledger Table
        JPanel ledgerContainer = new JPanel(new BorderLayout(8, 8));
        ledgerContainer.setBorder(BorderFactory.createTitledBorder("Financial Transaction Ledger (Credits & Debits)"));

        String[] cols = {"Tx ID", "Amount (₹)", "Type", "Description", "Date / Time"};
        txModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        txTable = new JTable(txModel);
        txTable.setRowHeight(26);
        txTable.setFont(UIStyle.FONT_BODY);
        ledgerContainer.add(new JScrollPane(txTable), BorderLayout.CENTER);

        JButton exportBtn = UIStyle.createPrimaryButton("Export Ledger to CSV 📄");
        exportBtn.addActionListener(e -> {
            if (txList == null || txList.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No transaction history to export.", "Empty Ledger", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String destDir = System.getProperty("user.home") + File.separator + "CampusCanteenExports";
            String path = CSVExporter.exportTransactions(txList, destDir);
            if (path != null) {
                JOptionPane.showMessageDialog(this, "Transactions exported to:\n" + path, "Export Complete", JOptionPane.INFORMATION_MESSAGE);
                try {
                    File file = new File(path);
                    if (file.exists() && Desktop.isDesktopSupported()) Desktop.getDesktop().open(file);
                } catch (Exception ignored) {}
            }
        });
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bot.add(exportBtn);
        ledgerContainer.add(bot, BorderLayout.SOUTH);

        panel.add(ledgerContainer, BorderLayout.CENTER);
        return panel;
    }

    // -------------------------------------------------------------
    // CARD 3: Order History & Tracking Panel
    // -------------------------------------------------------------
    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));

        // Action Toolbar
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JButton refreshBtn = UIStyle.createSecondaryButton("🔄 Refresh Status");
        refreshBtn.addActionListener(e -> refreshHistoryList());
        bar.add(refreshBtn);

        JButton viewBillBtn = UIStyle.createPrimaryButton("👁️ View Digital Bill");
        viewBillBtn.addActionListener(e -> handleViewDigitalBill());
        bar.add(viewBillBtn);

        JButton downloadPdfBtn = new JButton("📄 Download PDF Receipt");
        downloadPdfBtn.setFont(UIStyle.FONT_BOLD_BODY);
        downloadPdfBtn.addActionListener(e -> handleReDownloadReceipt());
        bar.add(downloadPdfBtn);

        JButton reviewBtn = UIStyle.createSuccessButton("⭐ Submit Review");
        reviewBtn.addActionListener(e -> handleLeaveFeedback());
        bar.add(reviewBtn);

        panel.add(bar, BorderLayout.NORTH);

        // History Table
        String[] cols = {"Order ID", "Token Number", "Date/Time", "Payment Mode", "Total (₹)", "Current Status"};
        historyModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        historyTable = new JTable(historyModel);
        historyTable.setRowHeight(28);
        historyTable.setFont(UIStyle.FONT_BODY);

        // Custom status cell renderer
        historyTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                String status = value != null ? value.toString() : "";
                return new StatusBadge(status);
            }
        });

        panel.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        return panel;
    }

    // -------------------------------------------------------------
    // Checkout & Order Actions
    // -------------------------------------------------------------
    private void handleCheckout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty.", "Empty Cart", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double subtotal = 0;
        for (OrderItem oi : cartItems) subtotal += (oi.getPrice() * oi.getQuantity());
        double tax = subtotal * 0.05;
        double grandTotal = subtotal + tax;
        String payMethod = (String) paymentMethodBox.getSelectedItem();

        if ("WALLET".equals(payMethod) && currentUser.getWalletBalance() < grandTotal) {
            JOptionPane.showMessageDialog(this,
                String.format("Insufficient Wallet Balance!\nRequired: ₹%.2f\nCurrent Balance: ₹%.2f\nPlease recharge your wallet.", grandTotal, currentUser.getWalletBalance()),
                "Low Balance", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            String.format("Place order of ₹%.2f via %s?", grandTotal, payMethod),
            "Confirm Order", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Order placedOrder = orderController.placeOrder(currentUser, cartItems, payMethod);
                if (placedOrder != null) {
                    if ("WALLET".equals(payMethod)) {
                        walletBalanceLabel.setText(String.format("₹%.2f", currentUser.getWalletBalance()));
                    }

                    // Show Digital Bill Modal Preview
                    showDigitalBillDialog(placedOrder, new ArrayList<>(cartItems));

                    // Generate iText PDF
                    String destDir = System.getProperty("user.home") + File.separator + "CampusCanteenReceipts";
                    String pdfPath = PDFReceiptGenerator.generateReceipt(placedOrder, currentUser, cartItems, destDir);
                    if (pdfPath != null) {
                        try {
                            File f = new File(pdfPath);
                            if (f.exists() && Desktop.isDesktopSupported()) Desktop.getDesktop().open(f);
                        } catch (Exception ignored) {}
                    }

                    cartItems.clear();
                    refreshCartTable();
                    refreshMenuList();
                    refreshHistoryList();
                    refreshTransactionList();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Order failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showDigitalBillDialog(Order order, List<OrderItem> items) {
        JDialog billDialog = new JDialog(this, "Order Confirmed - Digital Bill", true);
        billDialog.setSize(380, 480);
        billDialog.setLocationRelativeTo(this);
        billDialog.setLayout(new BorderLayout());

        JPanel header = new JPanel(new GridLayout(3, 1, 0, 4));
        header.setBackground(new Color(16, 185, 129));
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("ORDER CONFIRMED ✅", SwingConstants.CENTER);
        title.setFont(UIStyle.FONT_TITLE);
        title.setForeground(Color.WHITE);
        header.add(title);

        JLabel token = new JLabel("TOKEN #" + order.getTokenNumber(), SwingConstants.CENTER);
        token.setFont(new Font("Segoe UI", Font.BOLD, 22));
        token.setForeground(Color.WHITE);
        header.add(token);

        JLabel sub = new JLabel("Show this token at the pickup counter", SwingConstants.CENTER);
        sub.setFont(UIStyle.FONT_CAPTION);
        sub.setForeground(new Color(236, 253, 245));
        header.add(sub);

        billDialog.add(header, BorderLayout.NORTH);

        // Bill details
        StringBuilder sb = new StringBuilder();
        sb.append("Order ID: ").append(order.getOrderId()).append("\n");
        sb.append("Payment:  ").append(order.getPaymentMethod()).append("\n");
        sb.append("Status:   ").append(order.getStatus()).append("\n");
        sb.append("------------------------------------------\n");
        for (OrderItem oi : items) {
            sb.append(String.format("%-18s x%-2d   ₹%.2f\n", oi.getFoodName(), oi.getQuantity(), oi.getPrice() * oi.getQuantity()));
        }
        sb.append("------------------------------------------\n");
        sb.append(String.format("Grand Total:             ₹%.2f\n", order.getTotalAmount()));

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setEditable(false);
        area.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        billDialog.add(new JScrollPane(area), BorderLayout.CENTER);

        JButton closeBtn = UIStyle.createPrimaryButton("Done / Close");
        closeBtn.addActionListener(e -> billDialog.dispose());
        JPanel bPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bPanel.add(closeBtn);
        billDialog.add(bPanel, BorderLayout.SOUTH);

        billDialog.setVisible(true);
    }

    private void handleViewDigitalBill() {
        int row = historyTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order from the table.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int orderId = (int) historyTable.getValueAt(row, 0);
        Order order = userOrdersList.stream().filter(o -> o.getOrderId() == orderId).findFirst().orElse(null);
        if (order != null) {
            showDigitalBillDialog(order, order.getItems());
        }
    }

    private void handleRecharge() {
        try {
            double amount = Double.parseDouble(walletRechargeField.getText().trim());
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Please enter a positive amount.", "Invalid Amount", JOptionPane.WARNING_MESSAGE);
                return;
            }
            boolean success = orderController.addWalletBalance(currentUser.getUserId(), amount);
            if (success) {
                currentUser.setWalletBalance(currentUser.getWalletBalance() + amount);
                walletBalanceLabel.setText(String.format("₹%.2f", currentUser.getWalletBalance()));
                walletRechargeField.setText("");
                JOptionPane.showMessageDialog(this, "Wallet recharged successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshTransactionList();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid numeric amount.", "Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void handleReDownloadReceipt() {
        int row = historyTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an order to re-download the receipt.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int orderId = (int) historyTable.getValueAt(row, 0);
        Order order = userOrdersList.stream().filter(o -> o.getOrderId() == orderId).findFirst().orElse(null);
        if (order != null) {
            String destDir = System.getProperty("user.home") + File.separator + "CampusCanteenReceipts";
            String path = PDFReceiptGenerator.generateReceipt(order, currentUser, order.getItems(), destDir);
            if (path != null) {
                JOptionPane.showMessageDialog(this, "Receipt generated at:\n" + path, "Receipt Downloaded", JOptionPane.INFORMATION_MESSAGE);
                try {
                    File f = new File(path);
                    if (f.exists() && Desktop.isDesktopSupported()) Desktop.getDesktop().open(f);
                } catch (Exception ignored) {}
            }
        }
    }

    private void handleLeaveFeedback() {
        int row = historyTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to review.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int orderId = (int) historyTable.getValueAt(row, 0);
        String status = (String) historyTable.getValueAt(row, 5);
        if (!"COMPLETED".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "You can only leave feedback on COMPLETED orders.", "Order Pending", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog fDialog = new JDialog(this, "Submit Review for Order #" + orderId, true);
        fDialog.setSize(360, 260);
        fDialog.setLocationRelativeTo(this);
        fDialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; fDialog.add(new JLabel("Star Rating:"), gbc);
        gbc.gridx = 1;
        JComboBox<Integer> ratingBox = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        fDialog.add(ratingBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1; fDialog.add(new JLabel("Comments:"), gbc);
        gbc.gridx = 1;
        JTextArea commentArea = new JTextArea(3, 14);
        fDialog.add(new JScrollPane(commentArea), gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton submitBtn = UIStyle.createPrimaryButton("Submit Review");
        submitBtn.addActionListener(e -> {
            boolean success = orderController.addFeedback(orderId, (int) ratingBox.getSelectedItem(), commentArea.getText().trim());
            if (success) {
                JOptionPane.showMessageDialog(fDialog, "Thank you for your review!", "Feedback Submitted", JOptionPane.INFORMATION_MESSAGE);
                fDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(fDialog, "You have already reviewed this order.", "Notice", JOptionPane.WARNING_MESSAGE);
            }
        });
        fDialog.add(submitBtn, gbc);
        fDialog.setVisible(true);
    }

    // -------------------------------------------------------------
    // Data Refresh Helpers
    // -------------------------------------------------------------
    private void refreshMenuList() {
        currentMenuList = menuController.getAllFoodItems();
        filterMenu();
    }

    private void filterMenu() {
        menuModel.setRowCount(0);
        String search = searchField != null ? searchField.getText().toLowerCase().trim() : "";
        for (FoodItem item : currentMenuList) {
            boolean matchesCat = "ALL".equalsIgnoreCase(activeCategoryFilter) || item.getfCategory().equalsIgnoreCase(activeCategoryFilter);
            boolean matchesSearch = search.isEmpty() || item.getfName().toLowerCase().contains(search);
            if (matchesCat && matchesSearch) {
                menuModel.addRow(new Object[]{
                    item.getfId(),
                    item.getfName(),
                    item.getfCategory(),
                    String.format("%.2f", item.getfPrize()),
                    item.getfQuantity(),
                    item.isfAvailability() ? "Yes" : "Out of Stock"
                });
            }
        }
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        double subtotal = 0;
        for (OrderItem oi : cartItems) {
            double lineTot = oi.getPrice() * oi.getQuantity();
            subtotal += lineTot;
            cartModel.addRow(new Object[]{
                oi.getFoodName(),
                oi.getQuantity(),
                String.format("%.2f", oi.getPrice()),
                String.format("%.2f", lineTot)
            });
        }
        double tax = subtotal * 0.05;
        double total = subtotal + tax;
        subtotalLabel.setText(String.format("₹%.2f", subtotal));
        taxLabel.setText(String.format("₹%.2f", tax));
        totalLabel.setText(String.format("₹%.2f", total));
    }

    private void refreshTransactionList() {
        if (txModel == null) return;
        txModel.setRowCount(0);
        txList = orderController.getUserTransactions(currentUser.getUserId());
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy hh:mm a");
        for (Transaction tx : txList) {
            txModel.addRow(new Object[]{
                tx.getTransactionId(),
                String.format("%.2f", tx.getAmount()),
                tx.getType(),
                tx.getDescription(),
                sdf.format(tx.getTimestamp())
            });
        }
    }

    private void refreshHistoryList() {
        if (historyModel == null) return;
        historyModel.setRowCount(0);
        userOrdersList = orderController.getUserOrders(currentUser.getUserId());
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM hh:mm a");
        for (Order o : userOrdersList) {
            historyModel.addRow(new Object[]{
                o.getOrderId(),
                "Token #" + o.getTokenNumber(),
                sdf.format(o.getOrderDate()),
                o.getPaymentMethod(),
                String.format("%.2f", o.getTotalAmount()),
                o.getStatus()
            });
        }
    }
}
