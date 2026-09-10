package com.restaurant.view;

import com.restaurant.controller.MenuController;
import com.restaurant.controller.OrderController;
import com.restaurant.model.Feedback;
import com.restaurant.model.FoodItem;
import com.restaurant.model.Order;
import com.restaurant.model.User;
import com.restaurant.util.CSVExporter;
import com.restaurant.view.components.CustomBarChart;
import com.restaurant.view.components.SidebarNav;
import com.restaurant.view.components.StatMetricCard;
import com.restaurant.view.style.UIStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

/**
 * Modern Executive Administration Portal
 * Features left sidebar drawer, CardLayout, KPI Metric cards, custom analytics charts,
 * menu CRUD, stock management, CSV exports, and feedback monitoring.
 */
public class AdminDashboard extends JFrame {
    private User currentUser;
    private MenuController menuController;
    private OrderController orderController;

    private CardLayout cardLayout;
    private JPanel mainContentPanel;

    // Menu Tab components
    private JTable menuTable;
    private DefaultTableModel menuModel;
    private List<FoodItem> foodList;
    private JTextField menuSearchField;

    // Inventory Tab components
    private JTable inventoryTable;
    private DefaultTableModel inventoryModel;
    private List<FoodItem> lowStockList;

    // KPI Cards
    private StatMetricCard revCard;
    private StatMetricCard ordersCard;
    private StatMetricCard alertsCard;
    private StatMetricCard itemsCard;
    private CustomBarChart chartComponent;
    private JTable reportTable;
    private DefaultTableModel reportModel;

    // Feedback
    private JTable feedbackTable;
    private DefaultTableModel feedbackModel;

    public AdminDashboard(User user) {
        this.currentUser = user;
        this.menuController = new MenuController();
        this.orderController = new OrderController();

        prepareGUI();
        refreshAllData();
    }

    private void prepareGUI() {
        setTitle("SmartCanteen - Executive Administration Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. Modern Left Sidebar Navigation
        SidebarNav sidebar = new SidebarNav("Admin Console", currentUser, this::switchView, () -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });

        sidebar.addNavItem("Executive KPI", "ANALYTICS", "📊");
        sidebar.addNavItem("Menu Management", "MENU", "🍲");
        sidebar.addNavItem("Inventory Alerts", "INVENTORY", "⚠️");
        sidebar.addNavItem("Order Audit Log", "AUDIT", "🧾");
        sidebar.addNavItem("User Reviews", "FEEDBACK", "⭐");

        add(sidebar, BorderLayout.WEST);

        // 2. Main Center CardLayout Panel
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        mainContentPanel.add(createAnalyticsPanel(), "ANALYTICS");
        mainContentPanel.add(createMenuPanel(), "MENU");
        mainContentPanel.add(createInventoryPanel(), "INVENTORY");
        mainContentPanel.add(createAuditPanel(), "AUDIT");
        mainContentPanel.add(createFeedbackPanel(), "FEEDBACK");

        add(mainContentPanel, BorderLayout.CENTER);
    }

    private void switchView(String cardKey) {
        cardLayout.show(mainContentPanel, cardKey);
        refreshAllData();
    }

    private void refreshAllData() {
        refreshKPIAndAnalytics();
        refreshMenuTab();
        refreshInventoryTab();
        refreshFeedbackTab();
    }

    // -------------------------------------------------------------
    // CARD 1: KPI Analytics & Executive Dashboard
    // -------------------------------------------------------------
    private JPanel createAnalyticsPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));

        // Top: 4 Stat KPI Cards
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setPreferredSize(new Dimension(0, 95));

        revCard = new StatMetricCard("Total Revenue", "₹0.00", "+5% from completed orders", UIStyle.SUCCESS, "💰");
        ordersCard = new StatMetricCard("Total Orders", "0", "All-time placed orders", UIStyle.PRIMARY, "📦");
        alertsCard = new StatMetricCard("Low Stock Alerts", "0", "Items with stock <= 10", UIStyle.DANGER, "⚠️");
        itemsCard = new StatMetricCard("Menu Catalog", "0", "Total active food items", UIStyle.INFO, "🍔");

        kpiGrid.add(revCard);
        kpiGrid.add(ordersCard);
        kpiGrid.add(alertsCard);
        kpiGrid.add(itemsCard);
        panel.add(kpiGrid, BorderLayout.NORTH);

        // Center: Chart + Recent Orders
        JPanel centerSplit = new JPanel(new GridLayout(1, 2, 16, 0));

        // Left: Bar chart
        chartComponent = new CustomBarChart(null);
        chartComponent.setBorder(BorderFactory.createTitledBorder("Sales Breakdown by Category"));
        centerSplit.add(chartComponent);

        // Right: Recent transactions
        JPanel transPanel = new JPanel(new BorderLayout(8, 8));
        transPanel.setBorder(BorderFactory.createTitledBorder("Recent Transactions Log"));

        String[] transCols = {"ID", "Date/Time", "Payment", "Amount (₹)", "Status"};
        reportModel = new DefaultTableModel(transCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        reportTable = new JTable(reportModel);
        reportTable.setRowHeight(26);
        reportTable.setFont(UIStyle.FONT_BODY);
        transPanel.add(new JScrollPane(reportTable), BorderLayout.CENTER);

        JButton exportBtn = UIStyle.createPrimaryButton("Export Sales to CSV 📄");
        exportBtn.addActionListener(e -> {
            List<Order> orders = orderController.getAllOrders();
            if (orders.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No order records found to export.", "Empty Report", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String destDir = System.getProperty("user.home") + File.separator + "CampusCanteenExports";
            String path = CSVExporter.exportOrders(orders, destDir);
            if (path != null) {
                JOptionPane.showMessageDialog(this, "Sales Report exported successfully to:\n" + path, "Export Success", JOptionPane.INFORMATION_MESSAGE);
                try {
                    File file = new File(path);
                    if (file.exists() && Desktop.isDesktopSupported()) Desktop.getDesktop().open(file);
                } catch (Exception ignored) {}
            }
        });
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnBar.add(exportBtn);
        transPanel.add(btnBar, BorderLayout.SOUTH);

        centerSplit.add(transPanel);
        panel.add(centerSplit, BorderLayout.CENTER);

        return panel;
    }

    // -------------------------------------------------------------
    // CARD 2: Menu Management Panel
    // -------------------------------------------------------------
    private JPanel createMenuPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));

        // Top Filter Bar
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBox.add(new JLabel("🔍 Search Item:"));
        menuSearchField = new JTextField(15);
        menuSearchField.setFont(UIStyle.FONT_BODY);
        menuSearchField.setPreferredSize(new Dimension(180, 32));
        menuSearchField.addCaretListener(e -> filterMenuTable());
        searchBox.add(menuSearchField);
        topBar.add(searchBox, BorderLayout.WEST);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton addBtn = UIStyle.createSuccessButton("+ Add New Item");
        addBtn.addActionListener(e -> showAddDialog());
        actionBtns.add(addBtn);

        JButton editBtn = UIStyle.createPrimaryButton("✏️ Edit Selected");
        editBtn.addActionListener(e -> showEditDialog());
        actionBtns.add(editBtn);

        JButton delBtn = new JButton("🗑️ Delete");
        delBtn.setFont(UIStyle.FONT_BOLD_BODY);
        delBtn.setBackground(UIStyle.DANGER);
        delBtn.setForeground(Color.WHITE);
        delBtn.setFocusPainted(false);
        delBtn.addActionListener(e -> handleDeleteFoodItem());
        actionBtns.add(delBtn);

        topBar.add(actionBtns, BorderLayout.EAST);
        panel.add(topBar, BorderLayout.NORTH);

        // Center Table
        String[] cols = {"ID", "Item Name", "Category", "Price (₹)", "Stock Count", "Availability"};
        menuModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        menuTable = new JTable(menuModel);
        menuTable.setRowHeight(28);
        menuTable.setFont(UIStyle.FONT_BODY);
        panel.add(new JScrollPane(menuTable), BorderLayout.CENTER);

        return panel;
    }

    // -------------------------------------------------------------
    // CARD 3: Inventory Alerts Panel
    // -------------------------------------------------------------
    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));

        // Warning banner
        JPanel banner = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        banner.setBackground(new Color(254, 243, 199)); // Light Amber
        banner.setBorder(BorderFactory.createLineBorder(new Color(245, 158, 11), 1));
        JLabel warnLabel = new JLabel("⚠️  CRITICAL STOCK ALERT: Items with quantity ≤ 10 require immediate replenishment.");
        warnLabel.setFont(UIStyle.FONT_BOLD_BODY);
        warnLabel.setForeground(new Color(180, 83, 9));
        banner.add(warnLabel);
        panel.add(banner, BorderLayout.NORTH);

        // Inventory table
        String[] cols = {"Item ID", "Item Name", "Category", "Current Stock"};
        inventoryModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        inventoryTable = new JTable(inventoryModel);
        inventoryTable.setRowHeight(28);
        inventoryTable.setFont(UIStyle.FONT_BODY);
        panel.add(new JScrollPane(inventoryTable), BorderLayout.CENTER);

        // Restock bar
        JPanel restockBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        restockBar.add(new JLabel("Add Units:"));
        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(50, 10, 500, 10));
        qtySpinner.setPreferredSize(new Dimension(80, 30));
        restockBar.add(qtySpinner);

        JButton restockBtn = UIStyle.createSuccessButton("Restock Selected Item 📦");
        restockBtn.addActionListener(e -> handleAddStock((int) qtySpinner.getValue()));
        restockBar.add(restockBtn);
        panel.add(restockBar, BorderLayout.SOUTH);

        return panel;
    }

    // -------------------------------------------------------------
    // CARD 4: Audit & All Transactions Panel
    // -------------------------------------------------------------
    private JPanel createAuditPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createTitledBorder("Financial & Ordering Audit Trail"));

        String[] cols = {"Tx ID", "Order / User ID", "Type", "Amount (₹)", "Description", "Date/Time"};
        DefaultTableModel auditModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable auditTable = new JTable(auditModel);
        auditTable.setRowHeight(26);
        auditTable.setFont(UIStyle.FONT_BODY);
        panel.add(new JScrollPane(auditTable), BorderLayout.CENTER);

        JButton exportLedgerBtn = UIStyle.createPrimaryButton("Export Full Ledger to CSV 📄");
        exportLedgerBtn.addActionListener(e -> {
            List<com.restaurant.model.Transaction> list = orderController.getAllTransactions();
            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No transaction records found to export.", "Empty Ledger", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String destDir = System.getProperty("user.home") + File.separator + "CampusCanteenExports";
            String path = CSVExporter.exportTransactions(list, destDir);
            if (path != null) {
                JOptionPane.showMessageDialog(this, "Ledger exported to:\n" + path, "Export Success", JOptionPane.INFORMATION_MESSAGE);
                try {
                    File file = new File(path);
                    if (file.exists() && Desktop.isDesktopSupported()) Desktop.getDesktop().open(file);
                } catch (Exception ignored) {}
            }
        });
        JPanel botBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botBar.add(exportLedgerBtn);
        panel.add(botBar, BorderLayout.SOUTH);

        return panel;
    }

    // -------------------------------------------------------------
    // CARD 5: User Feedback Panel
    // -------------------------------------------------------------
    private JPanel createFeedbackPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createTitledBorder("Customer Satisfaction & Feedback"));

        String[] cols = {"Review ID", "Order ID", "Student Username", "Rating", "Comments"};
        feedbackModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        feedbackTable = new JTable(feedbackModel);
        feedbackTable.setRowHeight(28);
        feedbackTable.setFont(UIStyle.FONT_BODY);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        feedbackTable.getColumnModel().getColumn(3).setCellRenderer(center);

        panel.add(new JScrollPane(feedbackTable), BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshBtn = UIStyle.createSecondaryButton("🔄 Refresh Reviews");
        refreshBtn.addActionListener(e -> refreshFeedbackTab());
        btnBar.add(refreshBtn);
        panel.add(btnBar, BorderLayout.SOUTH);

        return panel;
    }

    // -------------------------------------------------------------
    // Data Refresh Handlers
    // -------------------------------------------------------------
    private void refreshKPIAndAnalytics() {
        double totalRev = orderController.getTotalRevenue();
        int totalOrd = orderController.getTotalOrdersCount();
        int stockAlertsCount = menuController.getLowStockItems(10).size();
        int catalogCount = menuController.getAllFoodItems().size();

        revCard.setValue(String.format("₹%.2f", totalRev));
        ordersCard.setValue(String.valueOf(totalOrd));
        alertsCard.setValue(String.valueOf(stockAlertsCount));
        itemsCard.setValue(String.valueOf(catalogCount));

        // Graph
        Map<String, Double> categorySales = orderController.getSalesByCategory();
        chartComponent.setData(categorySales);

        // Table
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

    private void refreshMenuTab() {
        foodList = menuController.getAllFoodItems();
        filterMenuTable();
    }

    private void filterMenuTable() {
        menuModel.setRowCount(0);
        String search = menuSearchField != null ? menuSearchField.getText().toLowerCase().trim() : "";
        for (FoodItem item : foodList) {
            if (search.isEmpty() || item.getfName().toLowerCase().contains(search) || item.getfCategory().toLowerCase().contains(search)) {
                menuModel.addRow(new Object[]{
                    item.getfId(),
                    item.getfName(),
                    item.getfCategory(),
                    String.format("%.2f", item.getfPrize()),
                    item.getfQuantity(),
                    item.isfAvailability() ? "Available" : "Unavailable"
                });
            }
        }
    }

    private void refreshInventoryTab() {
        inventoryModel.setRowCount(0);
        lowStockList = menuController.getLowStockItems(10);
        for (FoodItem item : lowStockList) {
            inventoryModel.addRow(new Object[]{
                item.getfId(),
                item.getfName(),
                item.getfCategory(),
                item.getfQuantity()
            });
        }
    }

    private void refreshFeedbackTab() {
        feedbackModel.setRowCount(0);
        List<Feedback> feedbackList = orderController.getAllFeedback();
        for (Feedback fb : feedbackList) {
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

    // -------------------------------------------------------------
    // Menu CRUD Dialogs
    // -------------------------------------------------------------
    private void showAddDialog() {
        JDialog dialog = new JDialog(this, "Add New Food Item", true);
        dialog.setSize(380, 340);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameF = new JTextField(15);
        JComboBox<String> catF = new JComboBox<>(new String[]{"Breakfast", "Lunch", "Snacks", "Beverages"});
        JTextField priceF = new JTextField(10);
        JTextField stockF = new JTextField(10);
        JCheckBox availF = new JCheckBox("Available for Ordering", true);

        gbc.gridx = 0; gbc.gridy = 0; dialog.add(new JLabel("Item Name:"), gbc);
        gbc.gridx = 1; dialog.add(nameF, gbc);
        gbc.gridx = 0; gbc.gridy = 1; dialog.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; dialog.add(catF, gbc);
        gbc.gridx = 0; gbc.gridy = 2; dialog.add(new JLabel("Price (₹):"), gbc);
        gbc.gridx = 1; dialog.add(priceF, gbc);
        gbc.gridx = 0; gbc.gridy = 3; dialog.add(new JLabel("Initial Stock:"), gbc);
        gbc.gridx = 1; dialog.add(stockF, gbc);
        gbc.gridx = 0; gbc.gridy = 4; dialog.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; dialog.add(availF, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        JButton saveBtn = UIStyle.createSuccessButton("Save Item");
        saveBtn.addActionListener(e -> {
            try {
                String name = nameF.getText().trim();
                String category = (String) catF.getSelectedItem();
                double price = Double.parseDouble(priceF.getText().trim());
                int stock = Integer.parseInt(stockF.getText().trim());
                boolean avail = availF.isSelected();

                if (name.isEmpty() || price <= 0 || stock < 0) {
                    JOptionPane.showMessageDialog(dialog, "Please enter valid item details.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                FoodItem item = new FoodItem(0, name, category, price, stock, avail);
                boolean success = menuController.addFoodItem(item);
                if (success) {
                    JOptionPane.showMessageDialog(dialog, "Food item added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add food item. Name might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Price and Stock must be valid numbers.", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        dialog.add(saveBtn, gbc);
        dialog.setVisible(true);
    }

    private void showEditDialog() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int fId = (int) menuTable.getValueAt(selectedRow, 0);
        FoodItem item = foodList.stream().filter(f -> f.getfId() == fId).findFirst().orElse(null);
        if (item == null) return;

        JDialog dialog = new JDialog(this, "Edit Food Item", true);
        dialog.setSize(380, 340);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameF = new JTextField(item.getfName(), 15);
        JComboBox<String> catF = new JComboBox<>(new String[]{"Breakfast", "Lunch", "Snacks", "Beverages"});
        catF.setSelectedItem(item.getfCategory());
        JTextField priceF = new JTextField(String.valueOf(item.getfPrize()), 10);
        JTextField stockF = new JTextField(String.valueOf(item.getfQuantity()), 10);
        JCheckBox availF = new JCheckBox("Available for Ordering", item.isfAvailability());

        gbc.gridx = 0; gbc.gridy = 0; dialog.add(new JLabel("Item Name:"), gbc);
        gbc.gridx = 1; dialog.add(nameF, gbc);
        gbc.gridx = 0; gbc.gridy = 1; dialog.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; dialog.add(catF, gbc);
        gbc.gridx = 0; gbc.gridy = 2; dialog.add(new JLabel("Price (₹):"), gbc);
        gbc.gridx = 1; dialog.add(priceF, gbc);
        gbc.gridx = 0; gbc.gridy = 3; dialog.add(new JLabel("Stock:"), gbc);
        gbc.gridx = 1; dialog.add(stockF, gbc);
        gbc.gridx = 0; gbc.gridy = 4; dialog.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; dialog.add(availF, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        JButton updateBtn = UIStyle.createPrimaryButton("Update Item");
        updateBtn.addActionListener(e -> {
            try {
                String name = nameF.getText().trim();
                String category = (String) catF.getSelectedItem();
                double price = Double.parseDouble(priceF.getText().trim());
                int stock = Integer.parseInt(stockF.getText().trim());
                boolean avail = availF.isSelected();

                item.setfName(name);
                item.setfCategory(category);
                item.setfPrize(price);
                item.setfQuantity(stock);
                item.setfAvailability(avail);

                boolean success = menuController.updateFoodItem(item);
                if (success) {
                    JOptionPane.showMessageDialog(dialog, "Item updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshAllData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to update item.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Price and Stock must be valid numbers.", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        dialog.add(updateBtn, gbc);
        dialog.setVisible(true);
    }

    private void handleDeleteFoodItem() {
        int selectedRow = menuTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int fId = (int) menuTable.getValueAt(selectedRow, 0);
        String name = (String) menuTable.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete '" + name + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = menuController.deleteFoodItem(fId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Item deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            } else {
                JOptionPane.showMessageDialog(this, "Could not delete item.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleAddStock(int qtyToAdd) {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a low-stock item from the table.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int fId = (int) inventoryTable.getValueAt(selectedRow, 0);
        FoodItem item = lowStockList.stream().filter(f -> f.getfId() == fId).findFirst().orElse(null);
        if (item == null) return;

        item.setfQuantity(item.getfQuantity() + qtyToAdd);
        if (item.getfQuantity() > 0) item.setfAvailability(true);

        boolean success = menuController.updateFoodItem(item);
        if (success) {
            JOptionPane.showMessageDialog(this, "Stock added successfully!", "Stock Updated", JOptionPane.INFORMATION_MESSAGE);
            refreshAllData();
        }
    }
}
