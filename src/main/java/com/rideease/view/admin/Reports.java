package com.rideease.view.admin;

import com.rideease.service.AdminService.Data;
import com.rideease.service.RevenueReport;
import com.rideease.view.components.Ui;
import java.awt.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import javax.swing.*;

final class Reports {
    private Reports() {}

    static JComponent view(Data data) {
        JComboBox<String> range = Ui.input(new JComboBox<>(new String[]{"All time", "Last 7 days", "Last 30 days"}));
        JPanel body = Ui.panel(new BorderLayout());
        Runnable refresh = () -> {
            Instant start = switch (range.getSelectedIndex()) {
                case 1 -> Instant.now().minus(7, ChronoUnit.DAYS);
                case 2 -> Instant.now().minus(30, ChronoUnit.DAYS);
                default -> Instant.MIN;
            };
            var report = RevenueReport.since(data.bookings(), start);
            JPanel metrics = Ui.grid(2, 12, Ui.card(18, Ui.stack(8, Ui.hint("Completed revenue"),
                    Ui.title("\u20b9" + report.total()))), Ui.card(18, Ui.stack(8, Ui.hint("Completed rides"),
                    Ui.title(Integer.toString(report.completed())))));
            JPanel rows = Ui.grid(1, 16);
            for (var type : data.catalog().categories()) {
                String name = type.name();
                BigDecimal amount = report.revenue().getOrDefault(name, BigDecimal.ZERO.setScale(2));
                int count = report.rides().getOrDefault(name, 0);
                JProgressBar bar = new JProgressBar(0, 1000);
                bar.setValue(report.total().signum() == 0 ? 0 :
                        (int) Math.round(amount.doubleValue() * 1000 / report.total().doubleValue()));
                bar.setForeground(Ui.BRAND);
                bar.setBackground(Ui.tint());
                bar.setBorderPainted(false);
                bar.getAccessibleContext().setAccessibleName(name + " revenue share");
                rows.add(Ui.stack(5, Ui.between(Ui.text(name + "    /    " + count + " completed"),
                        Ui.heading("\u20b9" + amount)), bar));
            }
            body.removeAll();
            body.add(Ui.stack(18, metrics, Ui.card(20, Ui.stack(16, Ui.heading("Revenue by category"), rows))));
            body.revalidate();
            body.repaint();
        };
        range.addActionListener(e -> refresh.run());
        refresh.run();
        return Ui.scroll(Ui.north(Ui.stack(16, Ui.between(Ui.hint("Filter completed rides by booking date"), range), body)));
    }
}
