package com.restaurant.view.components;

import com.restaurant.view.style.UIStyle;
import javax.swing.*;
import java.awt.*;

/**
 * Modern KPI Metric Card for Analytics & Admin dashboard
 */
public class StatMetricCard extends JPanel {

    private JLabel titleLabel;
    private JLabel valueLabel;
    private JLabel subtitleLabel;
    private Color accentColor;

    public StatMetricCard(String title, String initialValue, String subtitle, Color accentColor, String iconEmoji) {
        this.accentColor = accentColor;
        setLayout(new BorderLayout(12, 8));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        // Top row: Title + Icon badge
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setFont(UIStyle.FONT_BADGE);
        titleLabel.setForeground(UIStyle.TEXT_MUTED);
        topPanel.add(titleLabel, BorderLayout.WEST);

        JLabel iconLabel = new JLabel(iconEmoji);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        topPanel.add(iconLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Center: Bold value
        valueLabel = new JLabel(initialValue);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(new Color(15, 23, 42));
        add(valueLabel, BorderLayout.CENTER);

        // Bottom: Subtitle / helper note
        if (subtitle != null && !subtitle.isEmpty()) {
            subtitleLabel = new JLabel(subtitle);
            subtitleLabel.setFont(UIStyle.FONT_CAPTION);
            subtitleLabel.setForeground(accentColor);
            add(subtitleLabel, BorderLayout.SOUTH);
        }
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setSubtitle(String subtitle) {
        if (subtitleLabel != null) {
            subtitleLabel.setText(subtitle);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Left accent indicator bar
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(accentColor);
        g2.fillRoundRect(0, 4, 4, getHeight() - 8, 4, 4);
        g2.dispose();
    }
}
