package com.restaurant.view;

import com.restaurant.controller.MenuController;
import com.restaurant.controller.OrderController;
import com.restaurant.model.FoodItem;
import com.restaurant.model.Feedback;
import com.restaurant.model.Order;
import com.restaurant.model.User;
import com.restaurant.view.components.CustomBarChart;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

public class AdminDashboard extends JFrame {
    private User currentUser;
    private MenuController menuController;
    private OrderController orderController;

    // Menu Tab components
    private JTable menuTable;
    private DefaultTableModel menuModel;
    private List<FoodItem> foodList;

    // Inventory Tab components
    private JTable inventoryTable;
    private DefaultTableModel inventoryModel;
    private List<FoodItem> lowStockList;

    // Reports Tab components
    private JLabel revLabel;
    private JLabel countLabel;
    private JLabel stockAlertLabel;
    private JTable reportTable;
    private DefaultTableModel reportModel;
    private CustomBarChart chartComponent;

    // Feedback Tab components
    private JTable feedbackTable;
    private DefaultTableModel feedbackModel;

    public AdminDashboard(User user) {
        this.currentUser = user;
        this.menuController = new MenuController();
        this.orderController = new OrderController();

        prepareGUI();
        refreshMenuTab();
        refreshInventoryTab();
        refreshReportsTab();
        refreshFeedbackTab();
    }

    private void prepareGUI() {
        setTitle("Administration Portal - Canteen Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(192, 57, 43)); // Admin Crimson
        headerPanel.setPreferredSize(new Dimension(950, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel welcomeLabel = new JLabel("Canteen Administration Dashboard");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcomeLabel.setForeground(Color.WHITE);
        headerPanel.add(welcomeLabel, BorderLayout.WEST);

        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        logoutPanel.setOpaque(false);
        
        JLabel adminLabel = new JLabel("Welcome, Admin");
        adminLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        adminLabel.setForeground(Color.WHITE);
        logoutPanel.add(adminLabel);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        logoutPanel.add(logoutBtn);

        JButton themeBtn = new JButton("🌓");
        themeBtn.setToolTipText("Toggle Dark/Light Mode");
        themeBtn.addActionListener(e -> com.restaurant.util.ThemeManager.toggleTheme());
        logoutPanel.add(themeBtn);

        headerPanel.add(logoutPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Tabbed Pane
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        tabbedPane.addTab("Manage Menu", createMenuTab());
        tabbedPane.addTab("Inventory Alerts", createInventoryTab());
        tabbedPane.addTab("Daily Sales Report", createReportsTab());
        tabbedPane.addTab("User Feedback", createFeedbackTabPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // Tab 1: Menu Management Panel
    private JPanel createMenuTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Center: JTable of food items
        String[] columns = {"ID", "Item Name", "Category", "Price (Rs.)", "Stock Count", "Availability"};
        menuModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        menuTable = new JTable(menuModel);
        menuTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        menuTable.setRowHeight(25);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(menuTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // South: Control buttons (Add, Edit, Delete)
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        JButton addBtn = new JButton("Add Food Item");
        addBtn.setBackground(new Color(39, 174, 96));
        addBtn.setForeground(Color.WHITE);
        addBtn.addActionListener(e -> showAddDialog());
        controlPanel.add(addBtn);

        JButton editBtn = new JButton("Edit Selected");
        editBtn.setBackground(new Color(41, 128, 185));
        editBtn.setForeground(Color.WHITE);
        editBtn.addActionListener(e -> showEditDialog());
        controlPanel.add(editBtn);

        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.setBackground(new Color(192, 57, 43));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.addActionListener(e -> handleDeleteFoodItem());
        controlPanel.add(deleteBtn);

        panel.add(controlPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Tab 2: Inventory Panel
    private JPanel createInventoryTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top info bar
        JPanel infoBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        JLabel alertIconLabel = new JLabel("⚠️ Items listed below are running low in stock (Count <= 10):");
        alertIconLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        alertIconLabel.setForeground(new Color(230, 126, 34));
        infoBar.add(alertIconLabel);
        panel.add(infoBar, BorderLayout.NORTH);

        // Center table
        String[] columns = {"ID", "Item Name", "Category", "Current Stock"};
        inventoryModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        inventoryTable = new JTable(inventoryModel);
        inventoryTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        inventoryTable.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(inventoryTable);
        panel.add(scroll, BorderLayout.CENTER);

        // South: Restock option
        JPanel restockPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        restockPanel.add(new JLabel("Add Quantity:"));
        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(50, 10, 500, 10));
        qtySpinner.setPreferredSize(new Dimension(80, 25));
        restockPanel.add(qtySpinner);

        JButton restockBtn = new JButton("Add Stock");
        restockBtn.setBackground(new Color(39, 174, 96));
        restockBtn.setForeground(Color.WHITE);
        restockBtn.addActionListener(e -> handleAddStock((int) qtySpinner.getValue()));
        restockPanel.add(restockBtn);
        panel.add(restockPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Tab 3: Sales Report Panel
    private JPanel createReportsTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 10, 10, 10);

        // 1. Metric Cards
        JPanel cardPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        cardPanel.setPreferredSize(new Dimension(900, 80));

        JPanel revCard = createMetricCard("TOTAL REVENUE", "Rs. 0.00", new Color(46, 204, 113));
        revLabel = (JLabel) revCard.getClientProperty("valueLabel");
        cardPanel.add(revCard);

        JPanel countCard = createMetricCard("TOTAL ORDERS PLACED", "0", new Color(52, 152, 219));
        countLabel = (JLabel) countCard.getClientProperty("valueLabel");
        cardPanel.add(countCard);

        JPanel stockCard = createMetricCard("LOW STOCK ALERTS", "0", new Color(230, 126, 34));
        stockAlertLabel = (JLabel) stockCard.getClientProperty("valueLabel");
        cardPanel.add(stockCard);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 1.0; gbc.weighty = 0.15;
        panel.add(cardPanel, gbc);

        // 2. Custom Graph Chart Component
        chartComponent = new CustomBarChart(null);
        chartComponent.setBorder(BorderFactory.createTitledBorder("Sales by Category Graph"));
        gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.55; gbc.weighty = 0.85;
        panel.add(chartComponent, gbc);

        // 3. Transactions Table List
        JPanel transPanel = new JPanel(new BorderLayout());
        transPanel.setBorder(BorderFactory.createTitledBorder("Recent Transactions Log"));
        
        String[] transCols = {"Order ID", "Date", "Method", "Amount (Rs.)", "Status"};
        reportModel = new DefaultTableModel(transCols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        reportTable = new JTable(reportModel);
        reportTable.setRowHeight(22);
        JScrollPane scrollTrans = new JScrollPane(reportTable);
        transPanel.add(scrollTrans, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton exportBtn = new JButton("Export to CSV 📄");
        exportBtn.addActionListener(e -> {
            List<Order> orders = orderController.getAllOrders();
            if (orders.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No transaction data to export.", "Empty Report", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String destDir = System.getProperty("user.home") + java.io.File.separator + "CampusCanteenExports";
            String path = com.restaurant.util.CSVExporter.exportOrders(orders, destDir);
            if (path != null) {
                JOptionPane.showMessageDialog(this, "Sales Report exported successfully to:\n" + path, "Export Success", JOptionPane.INFORMATION_MESSAGE);
                try {
                    java.io.File file = new java.io.File(path);
                    if (file.exists() && java.awt.Desktop.isDesktopSupported()) {
                        java.awt.Desktop.getDesktop().open(file);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Failed to export report to CSV.", "Export Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(exportBtn);
        transPanel.add(buttonPanel, BorderLayout.SOUTH);

        gbc.gridx = 1; gbc.weightx = 0.45;
        panel.add(transPanel, gbc);

        return panel;
    }

    private JPanel createMetricCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titleLbl.setForeground(new Color(255, 255, 255, 200));
        card.add(titleLbl, BorderLayout.NORTH);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valLbl.setForeground(Color.WHITE);
        card.add(valLbl, BorderLayout.CENTER);

        card.putClientProperty("valueLabel", valLbl);
        return card;
    }

    // Tab 4: Feedback Tab Panel
    private JPanel createFeedbackTabPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID", "Order ID", "Username", "Rating", "Comments"};
        feedbackModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        feedbackTable = new JTable(feedbackModel);
        feedbackTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        feedbackTable.setRowHeight(25);
        
        // Custom center alignment for Rating
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        feedbackTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JScrollPane scroll = new JScrollPane(feedbackTable);
        panel.add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshBtn = new JButton("Refresh Reviews");
        refreshBtn.addActionListener(e -> refreshFeedbackTab());
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Refresh Logics
    private void refreshMenuTab() {
        menuModel.setRowCount(0);
        foodList = menuController.getAllFoodItems();
        for (FoodItem item : foodList) {
            menuModel.addRow(new Object[]{
                item.getfId(),
                item.getfName(),
                item.getfCategory(),
                String.format("%.2f", item.getfPrize()),
                item.getfQuantity(),
                item.isfAvailability() ? "Available" : "Not Available"
            });
        }
    }

    private void refreshInventoryTab() {
        inventoryModel.setRowCount(0);
        lowStockList = menuController.getLowStockItems(10); // Threshold of 10
        for (FoodItem item : lowStockList) {
            inventoryModel.addRow(new Object[]{
                item.getfId(),
                item.getfName(),
                item.getfCategory(),
                item.getfQuantity()
            });
        }
    }

    private void refreshReportsTab() {
        // Metrics
        double totalRev = orderController.getTotalRevenue();
        int totalOrd = orderController.getTotalOrdersCount();
        int stockAlertsCount = menuController.getLowStockItems(10).size();

        revLabel.setText(String.format("Rs. %.2f", totalRev));
        countLabel.setText(String.valueOf(totalOrd));
        stockAlertLabel.setText(String.valueOf(stockAlertsCount));

        // Graph
        Map<String, Double> categorySales = orderController.getSalesByCategory();
        chartComponent.setData(categorySales);

        // Transaction History list
        reportModel.setRowCount(0);
        List<Order> allOrders = orderController.getAllOrders();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM hh:mm a");
        for (Order order : allOrders) {
            reportModel.addRow(new Object[]{
                order.getOrderId(),
                sdf.format(order.getOrderDate()),
                order.getPaymentMethod(),
                String.format("%.2f", order.getTotalAmount()),
                order.getStatus()
            });
        }
    }

    private void refreshFeedbackTab() {
        feedbackModel.setRowCount(0);
        List<Feedback> feedbackList = orderController.getAllFeedback();
        for (Feedback fb : feedbackList) {
            // Render stars for rating
            StringBuilder stars = new StringBuilder();
            for (int i = 0; i < fb.getRating(); i++) stars.append("⭐");
            
            feedbackModel.addRow(new Object[]{
                fb.getFeedbackId(),
                fb.getOrderId(),
                fb.getUsername(),
                stars.toString(),
                fb.getComments()
            });
        }
    }

    // CRUD Handlers
    private void showAddDialog() {
        JDialog addDialog = new JDialog(this, "Add New Food Item", true);
        addDialog.setSize(350, 320);
        addDialog.setLocationRelativeTo(this);
        addDialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameF = new JTextField(15);
        JComboBox<String> catF = new JComboBox<>(new String[]{"Breakfast", "Lunch", "Snacks", "Beverages"});
        JTextField priceF = new JTextField(10);
        JTextField stockF = new JTextField(10);
        JCheckBox availF = new JCheckBox("Available", true);

        gbc.gridx = 0; gbc.gridy = 0; addDialog.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; addDialog.add(nameF, gbc);

        gbc.gridx = 0; gbc.gridy = 1; addDialog.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; addDialog.add(catF, gbc);

        gbc.gridx = 0; gbc.gridy = 2; addDialog.add(new JLabel("Price (Rs):"), gbc);
        gbc.gridx = 1; addDialog.add(priceF, gbc);

        gbc.gridx = 0; gbc.gridy = 3; addDialog.add(new JLabel("Initial Stock:"), gbc);
        gbc.gridx = 1; addDialog.add(stockF, gbc);

        gbc.gridx = 0; gbc.gridy = 4; addDialog.add(new JLabel("Availability:"), gbc);
        gbc.gridx = 1; addDialog.add(availF, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.insets = new Insets(15, 8, 8, 8);
        JButton saveBtn = new JButton("Save Item");
        saveBtn.setBackground(new Color(39, 174, 96));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> {
            try {
                String name = nameF.getText().trim();
                String category = (String) catF.getSelectedItem();
                double price = Double.parseDouble(priceF.getText().trim());
                int stock = Integer.parseInt(stockF.getText().trim());
                boolean avail = availF.isSelected();

                if (name.isEmpty() || price <= 0 || stock < 0) {
                    JOptionPane.showMessageDialog(addDialog, "Please enter valid item details.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                FoodItem item = new FoodItem(0, name, category, price, stock, avail);
                boolean success = menuController.addFoodItem(item);
                if (success) {
                    JOptionPane.showMessageDialog(addDialog, "Food item added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    addDialog.dispose();
                    refreshMenuTab();
                    refreshInventoryTab();
                } else {
                    JOptionPane.showMessageDialog(addDialog, "Failed to add food item. Duplicate name might exist.", "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(addDialog, "Price and Stock must be valid numbers.", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        addDialog.add(saveBtn, gbc);

        addDialog.setVisible(true);
    }

    private void showEditDialog() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a food item to edit.", "Select Item", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int fId = (int) menuTable.getValueAt(selectedRow, 0);
        FoodItem item = foodList.stream().filter(f -> f.getfId() == fId).findFirst().orElse(null);
        if (item == null) return;

        JDialog editDialog = new JDialog(this, "Edit Food Item", true);
        editDialog.setSize(350, 320);
        editDialog.setLocationRelativeTo(this);
        editDialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameF = new JTextField(item.getfName(), 15);
        JComboBox<String> catF = new JComboBox<>(new String[]{"Breakfast", "Lunch", "Snacks", "Beverages"});
        catF.setSelectedItem(item.getfCategory());
        JTextField priceF = new JTextField(String.valueOf(item.getfPrize()), 10);
        JTextField stockF = new JTextField(String.valueOf(item.getfQuantity()), 10);
        JCheckBox availF = new JCheckBox("Available", item.isfAvailability());

        gbc.gridx = 0; gbc.gridy = 0; editDialog.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; editDialog.add(nameF, gbc);

        gbc.gridx = 0; gbc.gridy = 1; editDialog.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; editDialog.add(catF, gbc);

        gbc.gridx = 0; gbc.gridy = 2; editDialog.add(new JLabel("Price (Rs):"), gbc);
        gbc.gridx = 1; editDialog.add(priceF, gbc);

        gbc.gridx = 0; gbc.gridy = 3; editDialog.add(new JLabel("Stock:"), gbc);
        gbc.gridx = 1; editDialog.add(stockF, gbc);

        gbc.gridx = 0; gbc.gridy = 4; editDialog.add(new JLabel("Availability:"), gbc);
        gbc.gridx = 1; editDialog.add(availF, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.insets = new Insets(15, 8, 8, 8);
        JButton updateBtn = new JButton("Update Item");
        updateBtn.setBackground(new Color(41, 128, 185));
        updateBtn.setForeground(Color.WHITE);
        updateBtn.addActionListener(e -> {
            try {
                String name = nameF.getText().trim();
                String category = (String) catF.getSelectedItem();
                double price = Double.parseDouble(priceF.getText().trim());
                int stock = Integer.parseInt(stockF.getText().trim());
                boolean avail = availF.isSelected();

                if (name.isEmpty() || price <= 0 || stock < 0) {
                    JOptionPane.showMessageDialog(editDialog, "Please enter valid item details.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                item.setfName(name);
                item.setfCategory(category);
                item.setfPrize(price);
                item.setfQuantity(stock);
                item.setfAvailability(avail);

                boolean success = menuController.updateFoodItem(item);
                if (success) {
                    JOptionPane.showMessageDialog(editDialog, "Food item updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    editDialog.dispose();
                    refreshMenuTab();
                    refreshInventoryTab();
                    refreshReportsTab();
                } else {
                    JOptionPane.showMessageDialog(editDialog, "Failed to update food item.", "Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(editDialog, "Price and Stock must be valid numbers.", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        editDialog.add(updateBtn, gbc);

        editDialog.setVisible(true);
    }

    private void handleDeleteFoodItem() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a food item to delete.", "Select Item", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int fId = (int) menuTable.getValueAt(selectedRow, 0);
        String name = (String) menuTable.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete '" + name + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = menuController.deleteFoodItem(fId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Item deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshMenuTab();
                refreshInventoryTab();
                refreshReportsTab();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete item.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleAddStock(int qtyToAdd) {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a low-stock item from the list.", "Select Item", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int fId = (int) inventoryTable.getValueAt(selectedRow, 0);
        FoodItem item = lowStockList.stream().filter(f -> f.getfId() == fId).findFirst().orElse(null);
        if (item == null) return;

        item.setfQuantity(item.getfQuantity() + qtyToAdd);
        if (item.getfQuantity() > 0) {
            item.setfAvailability(true);
        }

        boolean success = menuController.updateFoodItem(item);
        if (success) {
            JOptionPane.showMessageDialog(this, "Stock added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshMenuTab();
            refreshInventoryTab();
            refreshReportsTab();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update stock.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
