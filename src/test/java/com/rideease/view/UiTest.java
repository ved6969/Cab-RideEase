package com.rideease.view;

import com.rideease.view.components.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

public final class UiTest {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Ui.install();
            JButton button = Ui.primary("Confirm");
            JPanel card = Ui.card(18, Ui.stack(6, Ui.field("Name", Ui.input(new JTextField())), button));
            card.setSize(340, 180);
            card.doLayout();
            var image = new BufferedImage(340, 180, BufferedImage.TYPE_INT_RGB);
            var pen = image.createGraphics();
            for (String type : new String[]{"Mini", "Sedan", "SUV", "Luxury"}) {
                card.printAll(pen);
                assert image.getRGB(30, 12) == Ui.surface().getRGB();
                new CarIcon(type, 300).paintIcon(card, pen, 0, 0);
                assert image.getRGB(150, 60) != Ui.surface().getRGB();
                Ui.toggle(card);
                assert button.getForeground().equals(java.awt.Color.WHITE);
            }
            pen.dispose();
        });
        System.out.println("Passed: light and dark cards, input and four Java2D vehicles.");
    }
}
