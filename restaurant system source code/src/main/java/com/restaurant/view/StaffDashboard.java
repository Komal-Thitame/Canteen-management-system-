package com.restaurant.view;

import com.restaurant.controller.OrderController;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;
import java.util.List;

public class StaffDashboard extends JFrame {
    private User currentUser;
    private OrderController orderController;
    private List<Order> liveOrders;

    // UI Components
    private JTable ordersTable;
    private DefaultTableModel ordersModel;
    private JTextArea detailsArea;
    
    private JButton prepareBtn;
    private JButton readyBtn;
    private JButton completeBtn;

    public StaffDashboard(User user) {
        this.currentUser = user;
        this.orderController = new OrderController();

        prepareGUI();
        refreshOrdersList();
    }

    private void prepareGUI() {
        setTitle("Staff Portal - Canteen Order Processing");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(230, 126, 34)); // Orange/Staff Theme
        headerPanel.setPreferredSize(new Dimension(950, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("Canteen Kitchen & Order Processing");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        logoutPanel.setOpaque(false);
        
        JLabel staffInfo = new JLabel("Logged in: " + currentUser.getUsername() + " (Staff)");
        staffInfo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        staffInfo.setForeground(Color.WHITE);
        logoutPanel.add(staffInfo);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        logoutPanel.add(logoutBtn);
        headerPanel.add(logoutPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Main Split Pane (Left: Active Orders, Right: Order Detail & Actions)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(550);
        splitPane.setResizeWeight(0.6);

        // Left Panel: Orders list table
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBorder(BorderFactory.createTitledBorder("Active / Live Orders Queue"));
        
        JPanel listControl = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshBtn = new JButton("Refresh Queue");
        refreshBtn.addActionListener(e -> refreshOrdersList());
        listControl.add(refreshBtn);
        listPanel.add(listControl, BorderLayout.NORTH);

        String[] columns = {"Order ID", "Token No", "Time Placed", "Total (Rs)", "Payment", "Status"};
        ordersModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        ordersTable = new JTable(ordersModel);
        ordersTable.setRowHeight(25);
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                handleOrderSelection();
            }
        });
        
        JScrollPane listScroll = new JScrollPane(ordersTable);
        listPanel.add(listScroll, BorderLayout.CENTER);
        splitPane.setLeftComponent(listPanel);

        // Right Panel: Details area and Transition Buttons
        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBorder(BorderFactory.createTitledBorder("Order Detail & Processing Controls"));

        detailsArea = new JTextArea();
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        detailsArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JScrollPane detailScroll = new JScrollPane(detailsArea);
        detailPanel.add(detailScroll, BorderLayout.CENTER);

        // Action Buttons panel
        JPanel actionPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        prepareBtn = new JButton("Start Preparing 🍳");
        prepareBtn.setBackground(new Color(52, 152, 219));
        prepareBtn.setForeground(Color.WHITE);
        prepareBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        prepareBtn.setEnabled(false);
        prepareBtn.addActionListener(e -> updateStatus("PREPARING"));
        actionPanel.add(prepareBtn);

        readyBtn = new JButton("Mark as Ready to Pick Up 🔔");
        readyBtn.setBackground(new Color(46, 204, 113));
        readyBtn.setForeground(Color.WHITE);
        readyBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        readyBtn.setEnabled(false);
        readyBtn.addActionListener(e -> updateStatus("READY"));
        actionPanel.add(readyBtn);

        completeBtn = new JButton("Complete Order (Picked Up) ✅");
        completeBtn.setBackground(new Color(127, 140, 141));
        completeBtn.setForeground(Color.WHITE);
        completeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        completeBtn.setEnabled(false);
        completeBtn.addActionListener(e -> updateStatus("COMPLETED"));
        actionPanel.add(completeBtn);

        detailPanel.add(actionPanel, BorderLayout.SOUTH);
        splitPane.setRightComponent(detailPanel);

        add(splitPane, BorderLayout.CENTER);
    }

    private void refreshOrdersList() {
        ordersModel.setRowCount(0);
        detailsArea.setText("");
        disableAllActionButtons();
        
        liveOrders = orderController.getLiveOrders();
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm:ss a");

        for (Order order : liveOrders) {
            ordersModel.addRow(new Object[]{
                order.getOrderId(),
                order.getTokenNumber(),
                sdf.format(order.getOrderDate()),
                String.format("%.2f", order.getTotalAmount()),
                order.getPaymentMethod(),
                order.getStatus()
            });
        }
    }

    private void handleOrderSelection() {
        int row = ordersTable.getSelectedRow();
        if (row == -1) {
            detailsArea.setText("");
            disableAllActionButtons();
            return;
        }

        int orderId = (int) ordersTable.getValueAt(row, 0);
        Order order = liveOrders.stream().filter(o -> o.getOrderId() == orderId).findFirst().orElse(null);
        if (order == null) return;

        List<OrderItem> items = orderController.getOrderItems(orderId);
        
        // Build receipt-like representation
        StringBuilder sb = new StringBuilder();
        sb.append("=========================================\n");
        sb.append("         ORDER PROCESSING DETAILS        \n");
        sb.append("=========================================\n");
        sb.append("Order ID: ").append(order.getOrderId()).append("\n");
        sb.append("Token No: ").append(order.getTokenNumber()).append("\n");
        sb.append("Payment:  ").append(order.getPaymentMethod()).append("\n");
        sb.append("Status:   ").append(order.getStatus()).append("\n");
        sb.append("-----------------------------------------\n");
        sb.append(String.format("%-25s %-10s\n", "Item Name", "Quantity"));
        sb.append("-----------------------------------------\n");
        for (OrderItem item : items) {
            sb.append(String.format("%-25s %-10d\n", item.getFoodName(), item.getQuantity()));
        }
        sb.append("=========================================\n");
        
        detailsArea.setText(sb.toString());

        // Update action button states based on current order status
        updateActionButtons(order.getStatus());
    }

    private void updateActionButtons(String status) {
        disableAllActionButtons();
        switch (status.toUpperCase()) {
            case "PENDING":
                prepareBtn.setEnabled(true);
                break;
            case "PREPARING":
                readyBtn.setEnabled(true);
                break;
            case "READY":
                completeBtn.setEnabled(true);
                break;
        }
    }

    private void disableAllActionButtons() {
        prepareBtn.setEnabled(false);
        readyBtn.setEnabled(false);
        completeBtn.setEnabled(false);
    }

    private void updateStatus(String status) {
        int row = ordersTable.getSelectedRow();
        if (row == -1) return;

        int orderId = (int) ordersTable.getValueAt(row, 0);
        boolean success = orderController.updateOrderStatus(orderId, status);
        if (success) {
            JOptionPane.showMessageDialog(this, "Order status updated to: " + status, "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshOrdersList();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update order status.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
