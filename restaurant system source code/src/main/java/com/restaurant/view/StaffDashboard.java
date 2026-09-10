package com.restaurant.view;

import com.restaurant.controller.OrderController;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.User;
import com.restaurant.view.components.SidebarNav;
import com.restaurant.view.components.StatusBadge;
import com.restaurant.view.style.UIStyle;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Modern Kitchen Display System (KDS) & Order Processing
 * Features auto-refreshing live queue, status transitions, and itemized ticket view.
 */
public class StaffDashboard extends JFrame {
    private User currentUser;
    private OrderController orderController;
    private List<Order> liveOrders;

    // UI Components
    private JTable ordersTable;
    private DefaultTableModel ordersModel;
    private JTextArea detailsArea;
    private JLabel tokenHeaderLabel;
    
    private JButton prepareBtn;
    private JButton readyBtn;
    private JButton completeBtn;
    private Timer autoRefreshTimer;

    public StaffDashboard(User user) {
        this.currentUser = user;
        this.orderController = new OrderController();

        prepareGUI();
        refreshOrdersList();
        startAutoRefresh();
    }

    private void prepareGUI() {
        setTitle("SmartCanteen - Kitchen Display System (KDS)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. Sidebar Navigation
        SidebarNav sidebar = new SidebarNav("Kitchen Display", currentUser, card -> {}, () -> {
            stopAutoRefresh();
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        sidebar.addNavItem("Live Kitchen KDS", "KDS", "👨‍🍳");
        add(sidebar, BorderLayout.WEST);

        // 2. Main Content Split View
        JPanel mainContent = new JPanel(new BorderLayout(12, 12));
        mainContent.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        JLabel pageTitle = new JLabel("Live Kitchen Queue (Auto-Refreshing ⚡)");
        pageTitle.setFont(UIStyle.FONT_TITLE);
        topBar.add(pageTitle, BorderLayout.WEST);

        JButton manualRefresh = UIStyle.createSecondaryButton("🔄 Refresh Now");
        manualRefresh.addActionListener(e -> refreshOrdersList());
        topBar.add(manualRefresh, BorderLayout.EAST);
        mainContent.add(topBar, BorderLayout.NORTH);

        // Split view
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(580);
        splitPane.setResizeWeight(0.55);

        // Left: Queue table
        JPanel listPanel = new JPanel(new BorderLayout(8, 8));
        listPanel.setBorder(BorderFactory.createTitledBorder("Active Orders Queue"));

        String[] cols = {"Order ID", "Token #", "Order Time", "Payment", "Status"};
        ordersModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        ordersTable = new JTable(ordersModel);
        ordersTable.setRowHeight(28);
        ordersTable.setFont(UIStyle.FONT_BODY);

        // Custom status badge renderer
        ordersTable.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                String status = value != null ? value.toString() : "";
                return new StatusBadge(status);
            }
        });

        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) displaySelectedOrderDetails();
        });

        listPanel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);
        splitPane.setLeftComponent(listPanel);

        // Right: Order ticket & Actions
        JPanel detailContainer = new JPanel(new BorderLayout(10, 10));
        detailContainer.setBorder(BorderFactory.createTitledBorder("Order Preparation Ticket"));

        // Header for token
        JPanel tokenPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        tokenHeaderLabel = new JLabel("Select an order to view preparation ticket");
        tokenHeaderLabel.setFont(UIStyle.FONT_SUBTITLE);
        tokenPanel.add(tokenHeaderLabel);
        detailContainer.add(tokenPanel, BorderLayout.NORTH);

        detailsArea = new JTextArea();
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        detailsArea.setEditable(false);
        detailsArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        detailContainer.add(new JScrollPane(detailsArea), BorderLayout.CENTER);

        // Preparation Actions
        JPanel actionsPanel = new JPanel(new GridLayout(3, 1, 6, 8));
        actionsPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        prepareBtn = UIStyle.createPrimaryButton("🍳 Start Cooking (Mark PREPARING)");
        prepareBtn.setEnabled(false);
        prepareBtn.addActionListener(e -> updateStatus("PREPARING"));
        actionsPanel.add(prepareBtn);

        readyBtn = UIStyle.createSuccessButton("🔔 Food Ready for Pickup (Mark READY)");
        readyBtn.setEnabled(false);
        readyBtn.addActionListener(e -> updateStatus("READY"));
        actionsPanel.add(readyBtn);

        completeBtn = new JButton("✅ Handover / Finished (Mark COMPLETED)");
        completeBtn.setFont(UIStyle.FONT_BOLD_BODY);
        completeBtn.setBackground(new Color(15, 23, 42));
        completeBtn.setForeground(Color.WHITE);
        completeBtn.setEnabled(false);
        completeBtn.setFocusPainted(false);
        completeBtn.addActionListener(e -> updateStatus("COMPLETED"));
        actionsPanel.add(completeBtn);

        detailContainer.add(actionsPanel, BorderLayout.SOUTH);
        splitPane.setRightComponent(detailContainer);

        mainContent.add(splitPane, BorderLayout.CENTER);
        add(mainContent, BorderLayout.CENTER);
    }

    private void startAutoRefresh() {
        // Auto-refresh every 8 seconds
        autoRefreshTimer = new Timer(8000, e -> refreshOrdersList());
        autoRefreshTimer.start();
    }

    private void stopAutoRefresh() {
        if (autoRefreshTimer != null && autoRefreshTimer.isRunning()) {
            autoRefreshTimer.stop();
        }
    }

    private void refreshOrdersList() {
        int selectedRow = ordersTable.getSelectedRow();
        int selectedOrderId = -1;
        if (selectedRow != -1 && liveOrders != null && selectedRow < liveOrders.size()) {
            selectedOrderId = liveOrders.get(selectedRow).getOrderId();
        }

        ordersModel.setRowCount(0);
        liveOrders = orderController.getActiveQueueOrders();
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a");

        int rowToSelect = -1;
        for (int i = 0; i < liveOrders.size(); i++) {
            Order o = liveOrders.get(i);
            ordersModel.addRow(new Object[]{
                o.getOrderId(),
                "Token #" + o.getTokenNumber(),
                sdf.format(o.getOrderDate()),
                o.getPaymentMethod(),
                o.getStatus()
            });
            if (o.getOrderId() == selectedOrderId) rowToSelect = i;
        }

        if (rowToSelect != -1) {
            ordersTable.setRowSelectionInterval(rowToSelect, rowToSelect);
        } else if (!liveOrders.isEmpty() && selectedRow == -1) {
            ordersTable.setRowSelectionInterval(0, 0);
        } else if (liveOrders.isEmpty()) {
            detailsArea.setText("\n  No active pending orders in queue right now. Great job!");
            tokenHeaderLabel.setText("Queue Empty");
            prepareBtn.setEnabled(false);
            readyBtn.setEnabled(false);
            completeBtn.setEnabled(false);
        }
    }

    private void displaySelectedOrderDetails() {
        int row = ordersTable.getSelectedRow();
        if (row == -1 || liveOrders == null || row >= liveOrders.size()) return;

        Order order = liveOrders.get(row);
        tokenHeaderLabel.setText(String.format("ORDER #%d  |  TOKEN #%d", order.getOrderId(), order.getTokenNumber()));

        StringBuilder sb = new StringBuilder();
        sb.append("Order ID:       ").append(order.getOrderId()).append("\n");
        sb.append("Token Number:   Token #").append(order.getTokenNumber()).append("\n");
        sb.append("Customer:       ").append(order.getCustomerUsername() != null ? order.getCustomerUsername() : "Student").append("\n");
        sb.append("Current Status: ").append(order.getStatus()).append("\n");
        sb.append("Payment Mode:   ").append(order.getPaymentMethod()).append("\n");
        sb.append("Total Amount:   ₹").append(String.format("%.2f", order.getTotalAmount())).append("\n");
        sb.append("================================================\n");
        sb.append("ITEMS TO PREPARE:\n");
        sb.append("================================================\n");

        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (OrderItem item : order.getItems()) {
                sb.append(String.format(" [x%d]  %-22s (₹%.2f each)\n", item.getQuantity(), item.getFoodName(), item.getPrice()));
            }
        } else {
            sb.append(" (No item breakdown available)\n");
        }
        sb.append("================================================\n");

        detailsArea.setText(sb.toString());

        // Enable relevant progression button
        String status = order.getStatus().toUpperCase();
        prepareBtn.setEnabled("PENDING".equals(status));
        readyBtn.setEnabled("PREPARING".equals(status));
        completeBtn.setEnabled("READY".equals(status));
    }

    private void updateStatus(String newStatus) {
        int row = ordersTable.getSelectedRow();
        if (row == -1 || liveOrders == null || row >= liveOrders.size()) return;

        Order order = liveOrders.get(row);
        boolean success = orderController.updateOrderStatus(order.getOrderId(), newStatus);
        if (success) {
            refreshOrdersList();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update order status.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
