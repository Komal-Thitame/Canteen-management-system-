package com.restaurant.view.components;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class CustomBarChart extends JPanel {
    private Map<String, Double> data;

    public CustomBarChart(Map<String, Double> data) {
        this.data = data;
        setBackground(Color.WHITE);
    }

    public void setData(Map<String, Double> data) {
        this.data = data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data == null || data.isEmpty()) {
            g.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            g.drawString("No data available to display.", getWidth() / 2 - 80, getHeight() / 2);
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int padding = 40;
        int width = getWidth() - (2 * padding);
        int height = getHeight() - (2 * padding) - 20; // Extra room for category labels

        // Find max value for scaling
        double maxVal = 0.0;
        for (double val : data.values()) {
            if (val > maxVal) maxVal = val;
        }
        if (maxVal == 0.0) maxVal = 1.0;

        int numBars = data.size();
        int barWidth = (width / numBars) - 30;
        if (barWidth < 10) barWidth = 10;

        // Draw Axes
        g2.setColor(Color.LIGHT_GRAY);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(padding, getHeight() - padding, padding + width, getHeight() - padding); // X Axis
        g2.drawLine(padding, padding, padding, getHeight() - padding); // Y Axis

        // Colors for bars
        Color[] barColors = {
            new Color(41, 128, 185), // Soft Blue
            new Color(46, 204, 113), // Soft Green
            new Color(230, 126, 34), // Soft Orange
            new Color(155, 89, 182), // Soft Purple
            new Color(241, 196, 15)  // Soft Yellow
        };

        int x = padding + 20;
        int colorIdx = 0;

        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));

        for (Map.Entry<String, Double> entry : data.entrySet()) {
            String category = entry.getKey();
            double value = entry.getValue();

            // Calculate height of bar
            int barHeight = (int) ((value / maxVal) * height);
            int y = getHeight() - padding - barHeight;

            // Draw grid line
            g2.setColor(new Color(240, 240, 240));
            g2.drawLine(padding, y, padding + width, y);

            // Draw Bar with Gradient
            GradientPaint gp = new GradientPaint(
                x, y, barColors[colorIdx % barColors.length],
                x, y + barHeight, barColors[colorIdx % barColors.length].darker()
            );
            g2.setPaint(gp);
            g2.fillRoundRect(x, y, barWidth, barHeight, 8, 8); // Modern rounded bars

            // Draw Value on Top of Bar
            g2.setColor(Color.DARK_GRAY);
            String valStr = String.format("Rs. %.1f", value);
            int valStrWidth = g2.getFontMetrics().stringWidth(valStr);
            g2.drawString(valStr, x + (barWidth / 2) - (valStrWidth / 2), y - 5);

            // Draw Category Name at Bottom
            int catStrWidth = g2.getFontMetrics().stringWidth(category);
            g2.drawString(category, x + (barWidth / 2) - (catStrWidth / 2), getHeight() - padding + 15);

            // Increment
            x += barWidth + 30;
            colorIdx++;
        }
    }
}
