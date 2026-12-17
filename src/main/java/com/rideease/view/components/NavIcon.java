package com.rideease.view.components;

import java.awt.*;
import javax.swing.Icon;

/** Compact navigation marks drawn in the sidebar's current foreground. */
public record NavIcon(String name) implements Icon {
    @Override public int getIconWidth() { return 19; }
    @Override public int getIconHeight() { return 19; }

    @Override public void paintIcon(Component item, Graphics source, int x, int y) {
        Graphics2D g = Ui.smooth(source);
        g.translate(x, y);
        g.setColor(item.getForeground());
        g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (name) {
            case "Overview" -> {
                for (int a : new int[]{1, 11}) {
                    for (int b : new int[]{1, 11}) {
                        g.drawRoundRect(a, b, 6, 6, 2, 2);
                    }
                }
            }
            case "Vehicles", "Book a ride" -> {
                g.drawRoundRect(1, 8, 16, 7, 3, 3);
                g.drawPolyline(new int[]{3, 5, 13, 15}, new int[]{8, 3, 3, 8}, 4);
                g.drawLine(4, 11, 5, 11);
                g.drawLine(13, 11, 14, 11);
                g.drawLine(4, 16, 4, 17);
                g.drawLine(14, 16, 14, 17);
            }
            case "Locations", "Routes" -> {
                g.drawArc(2, 1, 14, 14, -35, 250);
                g.drawPolyline(new int[]{3, 9, 15}, new int[]{12, 18, 12}, 3);
                g.drawOval(7, 6, 4, 4);
            }
            case "Reports" -> {
                g.drawLine(2, 17, 17, 17);
                g.setStroke(new BasicStroke(3));
                g.drawLine(4, 13, 4, 9);
                g.drawLine(10, 13, 10, 3);
                g.drawLine(16, 13, 16, 6);
            }
            case "My rides", "Bookings" -> {
                g.drawOval(1, 1, 16, 16);
                g.drawLine(9, 5, 9, 10);
                g.drawLine(9, 10, 13, 12);
            }
            case "Pricing" -> {
                g.setFont(Ui.font(18, true));
                g.drawString("\u20b9", 4, 16);
            }
            default -> {
                g.drawOval(5, 1, 8, 8);
                g.drawArc(1, 12, 16, 10, 0, 180);
            }
        }
        g.dispose();
    }
}
