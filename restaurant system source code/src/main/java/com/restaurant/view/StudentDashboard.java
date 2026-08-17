package com.restaurant.view;

import com.restaurant.controller.MenuController;
import com.restaurant.controller.OrderController;
import com.restaurant.model.FoodItem;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.Transaction;
import com.restaurant.model.User;
import com.restaurant.util.PDFReceiptGenerator;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class StudentDashboard extends JFrame {
    private User currentUser;
    private MenuController menuController;
    private OrderController orderController;
    
    // Browse/Cart State
    private List<OrderItem> cartItems;
    private List<FoodItem> currentMenuList;
    
    // UI Components
    private JTable menuTable;
    private DefaultTableModel menuModel;
    private JTable cartTable;
    private DefaultTableModel cartModel;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    
    private JLabel subtotalLabel;
    private JLabel taxLabel;
    private JLabel totalLabel;
    private JComboBox<String> paymentMethodBox;
    
    private JLabel walletBalanceLabel;
    private JTextField walletRechargeField;
    
    private JTable historyTable;
    private DefaultTableModel historyModel;
    private List<Order> userOrdersList;

    private JTable txTable;
    private DefaultTableModel txModel;
    private List<com.restaurant.model.Transaction> txList;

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
        setTitle("Student Portal - Canteen Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);

        // Sidebar/Header panel for User Details
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(41, 128, 185));
        headerPanel.setPreferredSize(new Dimension(950, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel welcomeLabel = new JLabel("Welcome, " + currentUser.getUsername() + " (Student)");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcomeLabel.setForeground(Color.WHITE);
        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        JPanel balancePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        balancePanel.setOpaque(false);
        
        JLabel balText = new JLabel(String.format("Wallet: Rs. %.2f", currentUser.getWalletBalance()));
        balText.setFont(new Font("Segoe UI", Font.BOLD, 16));
        balText.setForeground(Color.WHITE);
        balancePanel.add(balText);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        balancePanel.add(logoutBtn);
        headerPanel.add(balancePanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabbedPane.addTab("Order Food", createOrderFoodPanel(balText));
        tabbedPane.addTab("My Wallet", createWalletPanel(balText));
        tabbedPane.addTab("Order History & Reviews", createHistoryPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createOrderFoodPanel(JLabel headerBalLabel) {
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Menu Panel (Left side)
        JPanel menuPanel = new JPanel(new BorderLayout());
        menuPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Filters and Search
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.add(new JLabel("Search:"));
        searchField = new JTextField(12);
        searchField.addCaretListener(e -> filterMenu());
        filterPanel.add(searchField);

        filterPanel.add(new JLabel("Category:"));
        categoryFilter = new JComboBox<>(new String[]{"All", "Breakfast", "Lunch", "Snacks", "Beverages"});
        categoryFilter.addActionListener(e -> filterMenu());
        filterPanel.add(categoryFilter);

        menuPanel.add(filterPanel, BorderLayout.NORTH);

        // Menu Table
        String[] menuCols = {"ID", "Name", "Category", "Price", "Stock Status"};
        menuModel = new DefaultTableModel(menuCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        menuTable = new JTable(menuModel);
        menuTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        menuTable.setRowHeight(25);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane menuScroll = new JScrollPane(menuTable);
        menuPanel.add(menuScroll, BorderLayout.CENTER);

        // Add to Cart Control Panel
        JPanel addControlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        addControlPanel.add(new JLabel("Qty:"));
        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        qtySpinner.setPreferredSize(new Dimension(50, 25));
        addControlPanel.add(qtySpinner);

        JButton addToCartBtn = new JButton("Add to Cart");
        addToCartBtn.setBackground(new Color(39, 174, 96));
        addToCartBtn.setForeground(Color.WHITE);
        addToCartBtn.addActionListener(e -> {
            int selectedRow = menuTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a food item.", "Select Item", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int fId = (int) menuTable.getValueAt(selectedRow, 0);
            FoodItem selectedItem = currentMenuList.stream().filter(f -> f.getfId() == fId).findFirst().orElse(null);
            
            if (selectedItem == null) return;
            if (!selectedItem.isfAvailability() || selectedItem.getfQuantity() <= 0) {
                JOptionPane.showMessageDialog(this, "This item is out of stock.", "Out of Stock", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int qty = (int) qtySpinner.getValue();
            if (qty > selectedItem.getfQuantity()) {
                JOptionPane.showMessageDialog(this, "Only " + selectedItem.getfQuantity() + " items available in stock.", "Stock Limit", JOptionPane.WARNING_MESSAGE);
                return;
            }

            addToCart(selectedItem, qty);
            qtySpinner.setValue(1); // Reset
        });
        addControlPanel.add(addToCartBtn);
        menuPanel.add(addControlPanel, BorderLayout.SOUTH);

        mainPanel.add(menuPanel, BorderLayout.CENTER);

        // Shopping Cart Panel (Right side)
        JPanel cartPanel = new JPanel(new BorderLayout());
        cartPanel.setPreferredSize(new Dimension(340, 550));
        cartPanel.setBorder(BorderFactory.createTitledBorder("Shopping Cart"));

        String[] cartCols = {"Name", "Price", "Qty", "Total"};
        cartModel = new DefaultTableModel(cartCols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(25);
        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartPanel.add(cartScroll, BorderLayout.CENTER);

        // Cart details and checkout
        JPanel checkoutPanel = new JPanel(new GridBagLayout());
        checkoutPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);

        subtotalLabel = new JLabel("Subtotal: Rs. 0.00");
        taxLabel = new JLabel("GST/Tax (5%): Rs. 0.00");
        totalLabel = new JLabel("Total Amount: Rs. 0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        checkoutPanel.add(subtotalLabel, gbc);
        gbc.gridy = 1;
        checkoutPanel.add(taxLabel, gbc);
        gbc.gridy = 2;
        checkoutPanel.add(totalLabel, gbc);

        gbc.gridy = 3; gbc.gridwidth = 1;
        checkoutPanel.add(new JLabel("Payment:"), gbc);
        gbc.gridx = 1;
        paymentMethodBox = new JComboBox<>(new String[]{"Wallet", "Cash on Counter"});
        checkoutPanel.add(paymentMethodBox, gbc);

        // Buttons
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 1;
        JButton removeBtn = new JButton("Remove Selected");
        removeBtn.addActionListener(e -> {
            int selectedRow = cartTable.getSelectedRow();
            if (selectedRow != -1) {
                cartItems.remove(selectedRow);
                refreshCartTable();
            }
        });
        checkoutPanel.add(removeBtn, gbc);

        gbc.gridx = 1;
        JButton checkoutBtn = new JButton("Place Order");
        checkoutBtn.setBackground(new Color(41, 128, 185));
        checkoutBtn.setForeground(Color.WHITE);
        checkoutBtn.addActionListener(e -> {
            if (cartItems.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Your cart is empty.", "Cart Empty", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String pMethod = (String) paymentMethodBox.getSelectedItem();
            
            try {
                Order order = orderController.placeOrder(currentUser, cartItems, pMethod);
                
                // Update User Wallet balance UI
                headerBalLabel.setText(String.format("Wallet: Rs. %.2f", currentUser.getWalletBalance()));
                
                // Success message
                JOptionPane.showMessageDialog(this, 
                    "Order Placed Successfully!\nOrder ID: " + order.getOrderId() + 
                    "\nToken Number: " + order.getTokenNumber() + 
                    "\nTotal Cost: Rs. " + order.getTotalAmount(),
                    "Order Confirmed", JOptionPane.INFORMATION_MESSAGE);
                
                // Prompt download bill PDF
                int confirm = JOptionPane.showConfirmDialog(this, "Would you like to download and view the receipt PDF?", "Download Receipt", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    // Generate and open PDF
                    String destDir = System.getProperty("user.home") + File.separator + "CampusCanteenReceipts";
                    String pdfPath = PDFReceiptGenerator.generateReceipt(order, currentUser, cartItems, destDir);
                    try {
                        File pdfFile = new File(pdfPath);
                        if (pdfFile.exists() && Desktop.isDesktopSupported()) {
                            Desktop.getDesktop().open(pdfFile);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Error opening PDF receipt: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
                
                // Reset Cart & Menu Table
                cartItems.clear();
                refreshCartTable();
                refreshMenuList();
                refreshHistoryList();
                refreshTransactionList();
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Order Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        checkoutPanel.add(checkoutBtn, gbc);

        cartPanel.add(checkoutPanel, BorderLayout.SOUTH);
        mainPanel.add(cartPanel, BorderLayout.EAST);

        return mainPanel;
    }

    private JPanel createWalletPanel(JLabel headerBalLabel) {
        JPanel mainWalletPanel = new JPanel(new BorderLayout());

        // Top Panel: Wallet Balance & Recharge Form
        JPanel rechargePanel = new JPanel(new GridBagLayout());
        rechargePanel.setBorder(BorderFactory.createTitledBorder("Wallet Status & Recharge"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        walletBalanceLabel = new JLabel(String.format("Current Wallet Balance: Rs. %.2f", currentUser.getWalletBalance()));
        walletBalanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        walletBalanceLabel.setForeground(new Color(41, 128, 185));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        rechargePanel.add(walletBalanceLabel, gbc);

        gbc.gridy = 1; gbc.gridwidth = 1;
        rechargePanel.add(new JLabel("Enter Recharge Amount (Rs):"), gbc);
        
        gbc.gridx = 1;
        walletRechargeField = new JTextField(8);
        walletRechargeField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        rechargePanel.add(walletRechargeField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton rechargeBtn = new JButton("Recharge Wallet");
        rechargeBtn.setBackground(new Color(39, 174, 96));
        rechargeBtn.setForeground(Color.WHITE);
        rechargeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        rechargeBtn.setPreferredSize(new Dimension(180, 32));
        rechargeBtn.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(walletRechargeField.getText().trim());
                if (amount <= 0) {
                    JOptionPane.showMessageDialog(this, "Please enter a positive amount.", "Invalid Amount", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                boolean success = orderController.addWalletBalance(currentUser.getUserId(), amount);
                if (success) {
                    currentUser.setWalletBalance(currentUser.getWalletBalance() + amount);
                    walletBalanceLabel.setText(String.format("Current Wallet Balance: Rs. %.2f", currentUser.getWalletBalance()));
                    headerBalLabel.setText(String.format("Wallet: Rs. %.2f", currentUser.getWalletBalance()));
                    walletRechargeField.setText("");
                    JOptionPane.showMessageDialog(this, "Wallet recharged successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshTransactionList();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to recharge. Database error.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric amount.", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        rechargePanel.add(rechargeBtn, gbc);

        mainWalletPanel.add(rechargePanel, BorderLayout.NORTH);

        // Center Panel: Transaction Ledger Table
        JPanel ledgerPanel = new JPanel(new BorderLayout());
        ledgerPanel.setBorder(BorderFactory.createTitledBorder("Wallet Ledger & Transaction Log"));

        String[] txCols = {"Tx ID", "Amount (Rs)", "Type", "Description", "Timestamp"};
        txModel = new DefaultTableModel(txCols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        txTable = new JTable(txModel);
        txTable.setRowHeight(22);
        JScrollPane txScroll = new JScrollPane(txTable);
        ledgerPanel.add(txScroll, BorderLayout.CENTER);

        // Bottom Panel: CSV Export Button
        JPanel exportPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton exportCSVBtn = new JButton("Export Ledger to CSV 📄");
        exportCSVBtn.addActionListener(e -> {
            if (txList == null || txList.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No transaction history to export.", "Empty Ledger", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String destDir = System.getProperty("user.home") + File.separator + "CampusCanteenExports";
            String path = com.restaurant.util.CSVExporter.exportTransactions(txList, destDir);
            if (path != null) {
                JOptionPane.showMessageDialog(this, "Ledger exported successfully to:\n" + path, "Export Success", JOptionPane.INFORMATION_MESSAGE);
                try {
                    File file = new File(path);
                    if (file.exists() && Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().open(file);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Failed to export ledger to CSV.", "Export Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        exportPanel.add(exportCSVBtn);
        ledgerPanel.add(exportPanel, BorderLayout.SOUTH);

        mainWalletPanel.add(ledgerPanel, BorderLayout.CENTER);

        return mainWalletPanel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Control bar (Refresh & Actions)
        JPanel controlBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        JButton refreshBtn = new JButton("Refresh Status");
        refreshBtn.addActionListener(e -> refreshHistoryList());
        controlBar.add(refreshBtn);

        JButton viewReceiptBtn = new JButton("Re-download Receipt (PDF)");
        viewReceiptBtn.addActionListener(e -> handleReDownloadReceipt());
        controlBar.add(viewReceiptBtn);

        JButton feedbackBtn = new JButton("Submit Review");
        feedbackBtn.addActionListener(e -> handleLeaveFeedback());
        controlBar.add(feedbackBtn);

        panel.add(controlBar, BorderLayout.NORTH);

        // History Table
        String[] historyCols = {"Order ID", "Date", "Items Count", "Total Amount", "Token No", "Payment Method", "Status"};
        historyModel = new DefaultTableModel(historyCols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        historyTable = new JTable(historyModel);
        historyTable.setRowHeight(25);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(historyTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // Browse and Cart Logic
    private void refreshMenuList() {
        currentMenuList = menuController.getAllFoodItems();
        filterMenu();
    }

    private void filterMenu() {
        menuModel.setRowCount(0);
        String search = searchField.getText().toLowerCase().trim();
        String cat = (String) categoryFilter.getSelectedItem();

        for (FoodItem item : currentMenuList) {
            boolean matchesSearch = item.getfName().toLowerCase().contains(search);
            boolean matchesCategory = cat.equals("All") || item.getfCategory().equalsIgnoreCase(cat);

            if (matchesSearch && matchesCategory) {
                String stockStatus = item.isfAvailability() && item.getfQuantity() > 0 ? 
                        item.getfQuantity() + " left" : "OUT OF STOCK";
                
                menuModel.addRow(new Object[]{
                    item.getfId(),
                    item.getfName(),
                    item.getfCategory(),
                    String.format("%.2f", item.getfPrize()),
                    stockStatus
                });
            }
        }
    }

    private void addToCart(FoodItem food, int qty) {
        // Check if item is already in cart
        OrderItem existingItem = cartItems.stream().filter(item -> item.getfId() == food.getfId()).findFirst().orElse(null);
        if (existingItem != null) {
            int newQty = existingItem.getQuantity() + qty;
            if (newQty > food.getfQuantity()) {
                JOptionPane.showMessageDialog(this, "Only " + food.getfQuantity() + " items available in stock.", "Stock Limit", JOptionPane.WARNING_MESSAGE);
                return;
            }
            existingItem.setQuantity(newQty);
        } else {
            OrderItem oi = new OrderItem();
            oi.setfId(food.getfId());
            oi.setFoodName(food.getfName());
            oi.setQuantity(qty);
            oi.setPrice(food.getfPrize());
            cartItems.add(oi);
        }
        refreshCartTable();
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        double subtotal = 0;
        for (OrderItem item : cartItems) {
            double total = item.getPrice() * item.getQuantity();
            subtotal += total;
            cartModel.addRow(new Object[]{
                item.getFoodName(),
                String.format("%.2f", item.getPrice()),
                item.getQuantity(),
                String.format("%.2f", total)
            });
        }
        double tax = subtotal * 0.05;
        double total = subtotal + tax;

        subtotalLabel.setText(String.format("Subtotal: Rs. %.2f", subtotal));
        taxLabel.setText(String.format("GST/Tax (5%%): Rs. %.2f", tax));
        totalLabel.setText(String.format("Total Amount: Rs. %.2f", total));
    }

    private void refreshHistoryList() {
        historyModel.setRowCount(0);
        userOrdersList = orderController.getUserOrders(currentUser.getUserId());
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy hh:mm a");

        for (Order order : userOrdersList) {
            List<OrderItem> items = orderController.getOrderItems(order.getOrderId());
            int itemCount = items.stream().mapToInt(OrderItem::getQuantity).sum();

            historyModel.addRow(new Object[]{
                order.getOrderId(),
                sdf.format(order.getOrderDate()),
                itemCount,
                String.format("%.2f", order.getTotalAmount()),
                order.getTokenNumber(),
                order.getPaymentMethod(),
                order.getStatus()
            });
        }
    }

    private void handleReDownloadReceipt() {
        int row = historyTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order from the list.", "Select Order", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int orderId = (int) historyTable.getValueAt(row, 0);
        Order selectedOrder = userOrdersList.stream().filter(o -> o.getOrderId() == orderId).findFirst().orElse(null);
        if (selectedOrder == null) return;

        List<OrderItem> items = orderController.getOrderItems(orderId);
        String destDir = System.getProperty("user.home") + File.separator + "CampusCanteenReceipts";
        String pdfPath = PDFReceiptGenerator.generateReceipt(selectedOrder, currentUser, items, destDir);
        
        try {
            File pdfFile = new File(pdfPath);
            if (pdfFile.exists() && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(pdfFile);
                JOptionPane.showMessageDialog(this, "Receipt PDF re-downloaded and opened successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error opening PDF receipt: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLeaveFeedback() {
        int row = historyTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order from the list.", "Select Order", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int orderId = (int) historyTable.getValueAt(row, 0);
        String status = (String) historyTable.getValueAt(row, 6);

        if (!"COMPLETED".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "Feedback can only be submitted for completed orders.", "Not Allowed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Show Feedback Dialog
        JDialog fDialog = new JDialog(this, "Submit Feedback", true);
        fDialog.setSize(350, 250);
        fDialog.setLocationRelativeTo(this);
        fDialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        fDialog.add(new JLabel("Rating:"), gbc);

        gbc.gridx = 1;
        JComboBox<Integer> ratingBox = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        fDialog.add(ratingBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        fDialog.add(new JLabel("Comments:"), gbc);

        gbc.gridx = 1;
        JTextArea commentArea = new JTextArea(4, 15);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        JScrollPane areaScroll = new JScrollPane(commentArea);
        fDialog.add(areaScroll, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton submitBtn = new JButton("Submit Review");
        submitBtn.setBackground(new Color(41, 128, 185));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.addActionListener(e -> {
            int rating = (int) ratingBox.getSelectedItem();
            String comments = commentArea.getText().trim();
            
            boolean success = orderController.addFeedback(orderId, rating, comments);
            if (success) {
                JOptionPane.showMessageDialog(fDialog, "Thank you for your feedback!", "Feedback Submitted", JOptionPane.INFORMATION_MESSAGE);
                fDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(fDialog, "Failed to submit feedback. Check if you already reviewed this order.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        fDialog.add(submitBtn, gbc);

        fDialog.setVisible(true);
    }

    private void refreshTransactionList() {
        if (txModel == null) return;
        txModel.setRowCount(0);
        txList = orderController.getUserTransactions(currentUser.getUserId());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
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
}
