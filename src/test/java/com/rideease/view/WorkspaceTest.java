package com.rideease.view;

import com.rideease.controller.*;
import com.rideease.enums.PaymentMethod;
import com.rideease.service.*;
import com.rideease.view.admin.AdminPanel;
import com.rideease.view.components.Ui;
import com.rideease.view.customer.*;
import javax.swing.*;

public final class WorkspaceTest {
    public static void main(String[] args) throws Exception {
        try (var t = new TestData()) {
            var catalog = t.catalog.load();
            var car = catalog.vehicles().get(1);
            var route = catalog.route(1, 5);
            var receipt = t.rides.confirm(car, 2, car.category().quote(route, catalog.extras()), PaymentMethod.CASH);
            t.login(t.owner);
            var service = new AdminService(t.auth, t.catalog, t.users, t.history);
            var summary = service.load();
            SwingUtilities.invokeAndWait(() -> {
                Ui.install();
                var ctrl = new BookingController(t.rides);
                var dashboard = new Dashboard(t.owner, () -> {});
                var admin = new AdminPanel(dashboard, new AdminController(service), ctrl);
                dashboard.page("Overview", admin.overview(summary));
                SwingChecks.render(dashboard.root(), "admin", 900, 610);
                JButton logout = SwingChecks.button(dashboard.root(), "Sign out");
                JButton bookings = SwingChecks.button(dashboard.root(), "Bookings");
                var bottom = SwingUtilities.convertPoint(bookings, 0, bookings.getHeight(), dashboard.root());
                assert bottom.y <= logout.getY() : bottom;
                var history = new HistoryPanel(dashboard, ctrl, true);
                dashboard.page("Bookings", history.list(summary.bookings()));
                SwingChecks.render(dashboard.root(), "history", 1000, 700);
                history.receipt(receipt, false);
                SwingChecks.render(dashboard.root(), "receipt", 1000, 700);
                assert SwingChecks.button(dashboard.root(), "Complete ride") != null;
                var choice = new RidePanel.Choice(car, route, 2, catalog.extras());
                var review = new ReviewPanel(choice).view(ctrl, () -> {}, ignored -> {});
                dashboard.page("Review ride", review);
                SwingChecks.button(dashboard.root(), "Dark mode").doClick();
                SwingChecks.render(dashboard.root(), "review", 1000, 700);
                assert SwingChecks.button(dashboard.root(), "Confirm booking").getWidth() > 100;
            });
        }
        System.out.println("Passed: compact admin navigation, history, receipt and review rendering.");
    }
}
