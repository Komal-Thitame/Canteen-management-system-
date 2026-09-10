package com.restaurant.view.components;

import com.restaurant.view.style.UIStyle;
import javax.swing.*;
import java.awt.*;

/**
 * Modern pill-shaped badge component for statuses and roles
 */
public class StatusBadge extends JLabel {

    private Color badgeColor;
    private Color textColor;

    public StatusBadge(String text) {
        super(text, SwingConstants.CENTER);
        setFont(UIStyle.FONT_BADGE);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        updateStyleByStatus(text);
    }

    public void updateStyleByStatus(String status) {
        setText(status != null ? status.toUpperCase() : "");
        String s = status != null ? status.toUpperCase().trim() : "";
        switch (s) {
            case "PENDING":
                badgeColor = new Color(254, 243, 199); // Light Amber
                textColor = new Color(180, 83, 9);    // Dark Amber
                break;
            case "PREPARING":
                badgeColor = new Color(224, 242, 254); // Light Sky
                textColor = new Color(3, 105, 161);   // Dark Sky
                break;
            case "READY":
                badgeColor = new Color(209, 250, 229); // Light Emerald
                textColor = new Color(4, 120, 87);     // Dark Emerald
                break;
            case "COMPLETED":
                badgeColor = new Color(241, 245, 249); // Light Slate
                textColor = new Color(71, 85, 105);   // Slate
                break;
            case "ADMIN":
                badgeColor = new Color(254, 226, 226); // Light Rose
                textColor = new Color(185, 28, 28);
                break;
            case "STUDENT":
                badgeColor = new Color(237, 233, 254); // Light Violet
                textColor = new Color(109, 40, 217);
                break;
            case "STAFF":
                badgeColor = new Color(254, 240, 138); // Light Yellow
                textColor = new Color(133, 77, 14);
                break;
            default:
                badgeColor = new Color(241, 245, 249);
                textColor = new Color(100, 116, 139);
                break;
        }
        setForeground(textColor);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(badgeColor != null ? badgeColor : new Color(241, 245, 249));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
        super.paintComponent(g);
    }
}
