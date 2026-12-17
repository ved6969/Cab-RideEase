package com.rideease.view;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.*;

public final class SwingChecks {
    private SwingChecks() {}

    public static JButton button(Container parent, String text) {
        for (Component c : parent.getComponents()) {
            if (c instanceof JButton b && text.equals(b.getText())) {
                return b;
            }
            if (c instanceof Container nested) {
                JButton found = button(nested, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    public static void render(JComponent panel, String name, int width, int height) {
        panel.setSize(width, height);
        layout(panel);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        panel.printAll(g);
        g.dispose();
        try {
            Path dir = Files.createDirectories(Path.of("out", "previews"));
            ImageIO.write(image, "png", dir.resolve(name + ".png").toFile());
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private static void layout(Container parent) {
        parent.doLayout();
        for (Component c : parent.getComponents()) {
            if (c instanceof Container child) {
                layout(child);
            }
        }
    }
}
