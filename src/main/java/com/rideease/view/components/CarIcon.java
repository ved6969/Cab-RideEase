package com.rideease.view.components;

import java.awt.*;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/** Scalable side profiles for the four cab categories, drawn in Java2D. */
public record CarIcon(String type, int width) implements Icon {
    @Override public int getIconWidth() { return width; }
    @Override public int getIconHeight() { return width * 2 / 5; }

    @Override
    public void paintIcon(Component c, Graphics graphics, int x, int y) {
        Graphics2D g = Ui.smooth(graphics);
        g.translate(x, y);
        g.scale(width / 300.0, width / 300.0);
        boolean suv = type.equals("SUV");
        boolean mini = type.equals("Mini");
        Color paint = switch (type) {
            case "Mini" -> new Color(0x2BB698);
            case "Sedan" -> new Color(0x608CDA);
            case "SUV" -> new Color(0xE7A644);
            default -> new Color(0x61648C);
        };
        g.setColor(new Color(0, 15, 30, 38));
        g.fillOval(15, 95, 270, 14);
        if (mini) {
            g.translate(20, 0);
            g.scale(.86, 1);
        }
        int roof = suv ? 8 : mini ? 15 : 22;
        int back = suv || mini ? 40 : 84;
        Path2D body = new Path2D.Double();
        body.moveTo(14, 84);
        body.lineTo(18, 54);
        body.lineTo(back, roof + 5);
        body.quadTo(120, roof - 6, 167, roof + 2);
        body.quadTo(184, roof + 5, 221, 48);
        body.quadTo(278, 52, 283, 66);
        body.lineTo(288, 87);
        body.quadTo(270, 96, 16, 91);
        body.closePath();
        g.setPaint(new GradientPaint(0, roof, paint.brighter(), 0, 97, paint.darker()));
        g.fill(body);
        g.setColor(paint.darker());
        g.draw(body);
        g.setPaint(new GradientPaint(0, 10, new Color(0x547886), 8, 53, new Color(0x0F253B)));
        g.fillPolygon(new int[]{back + 6, 117, 123, suv || mini ? 32 : 50},
                new int[]{roof + 9, roof + 6, 47, 46}, 4);
        g.fillPolygon(new int[]{125, 164, 177, 210, 132},
                new int[]{roof + 6, roof + 8, roof + 12, 48, 47}, 5);
        g.setColor(new Color(255, 255, 255, 125));
        g.drawLine(24, 54, 253, 57);
        g.setColor(new Color(0x193345));
        g.fillRoundRect(105, 58, 14, 3, 3, 3);
        g.fillRoundRect(141, 58, 14, 3, 3, 3);
        g.fillRoundRect(81, 85, 132, 5, 4, 4);
        g.fillRoundRect(193, 45, 18, 8, 8, 8);
        g.setColor(new Color(0xFF685E));
        g.fillRoundRect(16, 58, 20, 8, 6, 6);
        g.setColor(new Color(0xFFFADE));
        g.fillPolygon(new int[]{253, 277, 282, 263}, new int[]{59, 61, 70, 68}, 4);
        for (int hub : new int[]{60, 233}) {
            int radius = suv ? 24 : 21;
            g.setColor(new Color(0x101D2C));
            g.fillOval(hub - radius, 84 - radius, radius * 2, radius * 2);
            g.setColor(new Color(0xCED9E0));
            g.fillOval(hub - 13, 71, 26, 26);
            g.setColor(new Color(0x425669));
            g.fillOval(hub - 10, 74, 20, 20);
            g.setStroke(new BasicStroke(2));
            g.setColor(Color.WHITE);
            for (int i = 0; i < 6; i++) {
                g.drawLine(hub, 84, hub, 73);
                g.rotate(Math.PI / 3, hub, 84);
            }
        }
        g.dispose();
    }
}
