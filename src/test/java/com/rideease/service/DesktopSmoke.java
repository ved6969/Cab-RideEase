package com.rideease.service;

import com.rideease.Main;
import com.rideease.repository.FileBookingRepository;
import com.rideease.repository.FileUserRepository;
import com.rideease.enums.BookingStatus;
import com.rideease.view.SwingChecks;
import java.awt.*;
import java.nio.file.*;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import javax.swing.*;
import javax.swing.text.JTextComponent;

/** Interactive desktop integration check using only RideEase's own Swing controls and temporary files. */
public final class DesktopSmoke {
    private static JFrame app;
    private static final String SECRET = "fixture for a local test";

    public static void main(String[] args) throws Exception {
        if (!DesktopSmoke.class.desiredAssertionStatus() || GraphicsEnvironment.isHeadless()) {
            throw new IllegalStateException("Run with -ea on a desktop.");
        }
        Path temp = Files.createTempDirectory("rideease-desktop-");
        System.setProperty("user.home", temp.toString());
        try {
            Main.main(new String[]{"--admin"});
            await("direct admin overview", () -> {
                for (Frame f : Frame.getFrames()) {
                    if (f instanceof JFrame window && "RideEase - Local admin".equals(f.getTitle())
                            && f.isShowing()) {
                        app = window;
                        return hasText("Recent rides");
                    }
                }
                return false;
            });
            assert onEdt(() -> button("Sign in") == null && button("Vehicles") != null);
            click("Pricing");
            await("direct pricing", () -> button("Edit selected") != null);
            click("Exit");
            await("direct exit", () -> !app.isDisplayable());
            assert Files.notExists(temp.resolve(".rideease/profiles.dat"));
            app = null;
            System.out.println("Passed: direct admin overview, pricing, exit and no stored profile.");
            var auth = new AuthService(new FileUserRepository());
            auth.provisionAdmin("Test Owner", "admin@example.org", "0000000001", SECRET.toCharArray());
            Main.main(new String[0]);
            await("window", () -> {
                for (Frame f : Frame.getFrames()) {
                    if (f instanceof JFrame window && "RideEase".equals(f.getTitle()) && f.isShowing()) {
                        app = window;
                        return true;
                    }
                }
                return false;
            });
            click("Create customer account");
            fill("Full name", "Demo Customer");
            fill("Mobile number", "0000000002");
            fill("Email address", "customer@example.org");
            fill("Password", SECRET);
            fill("Confirm password", SECRET);
            click("Create account");
            await("registration", () -> button("Sign in") != null);
            fill("Password", SECRET);
            click("Sign in");
            click("Select Sedan");
            onEdt(() -> {
                find(app, JCheckBox.class, c -> c.getText().startsWith("Extra luggage")).doClick(0);
                return null;
            });
            click("Confirm booking");
            await("booking confirmation", () -> button("Save receipt") != null);
            var store = new FileBookingRepository();
            assert store.findAll().getFirst().fare().total().toPlainString().equals("320.00");
            click("My rides");
            showFirstReceipt();
            click("Cancel ride");
            confirm();
            await("cancellation", () -> button("View receipt") != null);
            assert store.findAll().getFirst().status() == BookingStatus.CANCELLED;
            click("Book a ride");
            click("Select Mini");
            click("Confirm booking");
            await("second booking", () -> button("Save receipt") != null);
            click("Sign out");
            click("Admin");
            fill("Email address", "admin@example.org");
            fill("Password", SECRET);
            click("Sign in");
            click("Bookings");
            showFirstReceipt();
            click("Complete ride");
            confirm();
            await("completion", () -> button("View receipt") != null);
            assert store.findAll().getLast().status() == BookingStatus.COMPLETED;
            click("Reports");
            await("report", () -> hasText("\u20b9190.00"));
            click("Pricing");
            await("pricing table", () -> button("Edit selected") != null);
            onEdt(() -> {
                find(app, JTable.class, table -> table.isShowing()).setRowSelectionInterval(0, 0);
                return null;
            });
            click("Edit selected");
            fill("Base fare (INR)", "45");
            click("Save changes");
            await("pricing saved", () -> button("Edit selected") != null);
            assert new com.rideease.repository.FileCatalogRepository().load().categories().getFirst()
                    .tariff().baseFare().toPlainString().equals("45.00");
            click("Sign out");
            await("signed out", () -> button("Sign in") != null);
            System.out.println("Desktop passed: signup, customer login, extra, receipt, cancellation, "
                    + "rebooking, admin login, completion, reports, pricing and logout.");
        } finally {
            onEdt(() -> {
                for (Window window : Window.getWindows()) {
                    window.dispose();
                }
                return null;
            });
            Path data = temp.resolve(".rideease");
            for (String file : new String[]{"bookings.dat", "profiles.dat", "catalog.dat"}) {
                Files.deleteIfExists(data.resolve(file));
                Files.deleteIfExists(data.resolve(file + ".lock"));
            }
            Files.deleteIfExists(data);
            Files.deleteIfExists(temp);
        }
    }

    private static JButton button(String label) {
        return SwingChecks.button(app, label);
    }

    private static boolean hasText(String value) {
        return find(app, JLabel.class, c -> value.equals(c.getText())) != null;
    }

    private static void click(String label) throws Exception {
        await(label, () -> button(label) != null && button(label).isShowing());
        SwingUtilities.invokeLater(() -> button(label).doClick(0));
    }

    private static void showFirstReceipt() throws Exception {
        await("ride table", () -> button("View receipt") != null);
        onEdt(() -> {
            JTable table = find(app, JTable.class, c -> c.isShowing());
            assert table.getTableHeader().isShowing();
            table.setRowSelectionInterval(0, 0);
            return null;
        });
        click("View receipt");
    }

    private static void confirm() throws Exception {
        await("confirmation dialog", () -> {
            for (Window window : Window.getWindows()) {
                if (window instanceof JDialog d && d.isShowing()) {
                    JOptionPane pane = find(d, JOptionPane.class, p -> p.getOptionType() == JOptionPane.YES_NO_OPTION);
                    if (pane != null) {
                        pane.setValue(JOptionPane.YES_OPTION);
                        return true;
                    }
                }
            }
            return false;
        });
    }

    private static void fill(String label, String value) throws Exception {
        await(label, () -> {
            var field = find(app, JTextComponent.class,
                    c -> c.isShowing() && label.equals(c.getAccessibleContext().getAccessibleName()));
            if (field == null) {
                return false;
            }
            field.setText(value);
            return true;
        });
    }

    private static <T> T find(Container parent, Class<T> type, Predicate<T> match) {
        for (Component c : parent.getComponents()) {
            if (type.isInstance(c) && match.test(type.cast(c))) {
                return type.cast(c);
            }
            if (c instanceof Container nested) {
                T found = find(nested, type, match);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void await(String step, BooleanSupplier condition) throws Exception {
        long end = System.nanoTime() + 20_000_000_000L;
        while (System.nanoTime() < end) {
            if (onEdt(() -> (app == null || app.isEnabled() || step.equals("confirmation dialog")) && condition.getAsBoolean())) {
                return;
            }
            Thread.sleep(50);
        }
        throw new AssertionError("Timed out at " + step);
    }

    private static <T> T onEdt(Callable<T> task) throws Exception {
        FutureTask<T> future = new FutureTask<>(task);
        SwingUtilities.invokeAndWait(future);
        return future.get();
    }
}
