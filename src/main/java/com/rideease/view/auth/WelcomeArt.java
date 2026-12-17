package com.rideease.view.auth;

import com.rideease.view.components.CarIcon;
import com.rideease.view.components.Ui;
import java.awt.*;
import java.io.Serial;
import javax.swing.JPanel;

final class WelcomeArt extends JPanel {
    @Serial private static final long serialVersionUID = 1L;

    WelcomeArt() {
        setBackground(Ui.NAVY);
        putClientProperty("fixed", true);
    }

    @Override protected void paintComponent(Graphics source) {
        super.paintComponent(source);
        Graphics2D g = Ui.smooth(source);
        int w = getWidth();
        int h = getHeight();
        g.setPaint(new GradientPaint(0, 0, Ui.NAVY, w, h, new Color(0x125148)));
        g.fillRect(0, 0, w, h);
        int x = w / 10;
        g.setFont(Ui.font(23, true));
        g.setColor(Ui.MINT);
        g.drawString("RideEase", x, 62);
        g.setColor(Color.WHITE);
        g.setFont(Ui.font(Math.min(54, w / 11), true));
        g.drawString("Your ride.", x, h / 4);
        g.drawString("Your way.", x, h / 4 + 60);
        int road = h * 4 / 5;
        g.setColor(new Color(0x86EACD));
        int sun = Math.min(w / 3, h / 4);
        g.fillOval(w * 3 / 5, road - sun - 90, sun, sun);
        for (int i = 0; i < w; i += 36) {
            int building = 55 + (i * 7) % 131;
            g.setColor(new Color(0x1A4550));
            g.fillRect(i, road - building, 35, building);
            g.setColor(new Color(0x428481));
            for (int j = 12; j < building; j += 17) {
                g.fillRect(i + 7, road - building + j, 6, 6);
                g.fillRect(i + 21, road - building + j, 6, 6);
            }
        }
        g.setColor(new Color(0x101F31));
        g.fillRect(0, road, w, h - road);
        CarIcon car = new CarIcon("Mini", w * 4 / 5);
        car.paintIcon(this, g, x, road - car.getIconHeight() + 38);
        g.setFont(Ui.font(14, true));
        g.setColor(Ui.MINT);
        g.drawString("PUNE    /    LOCAL RIDES", x, h - 40);
        g.dispose();
    }
}
