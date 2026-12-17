package com.rideease;

import com.rideease.controller.*;
import com.rideease.enums.Role;
import com.rideease.exception.RideEaseException;
import com.rideease.repository.*;
import com.rideease.service.BookingService;
import com.rideease.service.AdminService;
import com.rideease.view.admin.AdminPanel;
import com.rideease.view.Dashboard;
import com.rideease.view.customer.*;
import com.rideease.model.User;
import com.rideease.service.AuthService;
import com.rideease.view.auth.LoginPanel;
import com.rideease.view.components.Ui;
import java.awt.*;
import javax.swing.*;

public final class Main {
    private final JFrame frame = new JFrame("RideEase");
    private final AuthService session;
    private final AuthController auth;
    private final boolean adminOnly;

    private Main(AuthService session, boolean adminOnly) {
        this.session = session;
        this.auth = new AuthController(session);
        this.adminOnly = adminOnly;
    }

    public static void main(String[] args) {
        boolean adminOnly = args.length == 1 && "--admin".equals(args[0]);
        if (args.length > 0 && !adminOnly) {
            System.err.println("Usage: java -jar RideEase.jar [--admin]");
            return;
        }
        // Resolve the local profile policy before starting Swing, off the EDT.
        FileUserRepository users = new FileUserRepository();
        AuthService session;
        try {
            session = adminOnly ? AuthService.localAdmin(users) : new AuthService(users);
        } catch (RideEaseException ex) {
            System.err.println(ex.getMessage());
            return;
        }
        SwingUtilities.invokeLater(() -> {
            Ui.install();
            new Main(session, adminOnly).start();
        });
    }

    private void start() {
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(900, 650));
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setSize(Math.min(1366, screen.width), Math.min(850, screen.height));
        frame.setLocationRelativeTo(null);
        if (adminOnly) {
            frame.setTitle("RideEase - Local admin");
            dashboard(session.requireAdmin());
        } else {
            login();
        }
        frame.setVisible(true);
    }

    private void login() {
        auth.logout();
        show(new LoginPanel(auth, this::dashboard));
    }

    private void dashboard(User user) {
        Dashboard home = adminOnly
                ? new Dashboard(user, "Exit", () -> {
                    auth.logout();
                    frame.dispose();
                })
                : new Dashboard(user, this::login);
        show(home.root());
        var catalog = new FileCatalogRepository();
        var bookings = new FileBookingRepository();
        var rides = new BookingController(new BookingService(session, catalog, bookings));
        if (user.role() == Role.CUSTOMER) {
            HistoryPanel history = new HistoryPanel(home, rides, false);
            home.link("Book a ride", () -> rides.search(home.root(), options -> {
                Runnable refresh = () -> home.open("Book a ride");
                JPanel content = Ui.panel(new BorderLayout());
                Runnable back = () -> home.page("Where are you going?", content);
                RidePanel search = new RidePanel(options, choice ->
                        home.page("Review ride", new ReviewPanel(choice).view(rides, back, booked ->
                                history.receipt(booked, true))), refresh);
                content.add(search.view());
                back.run();
            }));
            home.link("My rides", history::open);
            home.link("My profile", () -> home.page("My profile", Ui.north(Ui.card(24,
                    Ui.stack(14, Ui.heading(user.name()), Ui.text(user.email()), Ui.text(user.phone()))))));
            home.open("Book a ride");
        } else {
            var admin = new AdminService(session, catalog, new FileUserRepository(), bookings);
            new AdminPanel(home, new AdminController(admin), rides);
            home.open("Overview");
        }
    }

    private void show(JPanel panel) {
        frame.setContentPane(panel);
        frame.revalidate();
        frame.repaint();
    }
}
