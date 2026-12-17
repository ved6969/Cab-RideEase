package com.rideease.view.customer;

import com.rideease.controller.BookingController;
import com.rideease.controller.Tasks;
import com.rideease.enums.BookingStatus;
import com.rideease.enums.PaymentMethod;
import com.rideease.model.Booking;
import com.rideease.view.Dashboard;
import com.rideease.view.components.Ui;
import java.awt.*;
import java.nio.file.*;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.TableRowSorter;

public final class HistoryPanel {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH)
            .withZone(ZoneId.systemDefault());
    private final Dashboard home;
    private final BookingController rides;
    private final boolean admin;
    private final String title;

    public HistoryPanel(Dashboard home, BookingController rides, boolean admin) {
        this.home = home;
        this.rides = rides;
        this.admin = admin;
        title = admin ? "Bookings" : "My rides";
    }

    public void open() {
        rides.history(home.root(), bookings -> home.page(title, list(bookings)));
    }

    public JComponent list(List<Booking> bookings) {
        if (bookings.isEmpty()) {
            return Ui.north(Ui.card(24, Ui.heading("No rides yet")));
        }
        String[] names = {"Ride", "Customer", "Pickup", "Drop-off", "Cab", "Fare", "Status"};
        Object[][] rows = bookings.stream().map(b -> new Object[]{"#" + b.id(), b.customer().name(),
                b.route().pickup().name(), b.route().drop().name(), b.vehicle().category().name(),
                "\u20b9" + b.fare().total(), b.status().name()}).toArray(Object[][]::new);
        JTable table = Ui.table(names, rows);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(6).setPreferredWidth(110);
        var sorter = new TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);
        JTextField query = Ui.input(new JTextField());
        JComboBox<String> status = Ui.input(new JComboBox<>(new String[]{"All statuses", "CONFIRMED", "COMPLETED", "CANCELLED"}));
        Runnable filter = () -> {
            String value = query.getText().strip().toLowerCase(Locale.ROOT);
            sorter.setRowFilter(new RowFilter<>() {
                @Override public boolean include(Entry<? extends javax.swing.table.TableModel, ? extends Integer> e) {
                    if (status.getSelectedIndex() > 0 && !e.getStringValue(6).equals(status.getSelectedItem())) {
                        return false;
                    }
                    for (int i = 0; i < e.getValueCount(); i++) {
                        if (e.getStringValue(i).toLowerCase(Locale.ROOT).contains(value)) {
                            return true;
                        }
                    }
                    return false;
                }
            });
        };
        JButton search = Ui.secondary("Search");
        query.addActionListener(e -> filter.run());
        search.addActionListener(e -> filter.run());
        status.addActionListener(e -> filter.run());
        JButton receipt = Ui.primary("View receipt");
        receipt.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                Tasks.error(home.root(), "Select a ride first.");
                return;
            }
            receipt(bookings.get(table.convertRowIndexToModel(row)), false);
        });
        JPanel p = Ui.panel(new BorderLayout(0, 16));
        p.add(Ui.between(Ui.grid(2, 8, query, status), Ui.row(5, search, receipt)), BorderLayout.NORTH);
        p.add(Ui.scroll(table));
        return p;
    }

    public void receipt(Booking booking, boolean fresh) {
        String summary = receiptText(booking);
        JTextArea text = new JTextArea(summary);
        text.setEditable(false);
        text.setFont(Ui.font(16, false));
        text.setForeground(Ui.ink());
        text.setBackground(Ui.surface());
        JButton back = Ui.secondary(title);
        back.addActionListener(e -> home.open(title));
        JButton save = Ui.secondary("Save receipt");
        save.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new java.io.File("RideEase-" + booking.id() + ".txt"));
            if (chooser.showSaveDialog(home.root()) == JFileChooser.APPROVE_OPTION) {
                Path file = chooser.getSelectedFile().toPath();
                Tasks.run(save, () -> {
                    try {
                        return Files.writeString(file, summary, StandardOpenOption.CREATE_NEW);
                    } catch (java.io.IOException ex) {
                        throw new com.rideease.exception.StorageException(
                                "Choose a writable location and a new file name.", ex);
                    }
                }, path -> JOptionPane.showMessageDialog(home.root(), "Saved " + path.getFileName()));
            }
        });
        JPanel actions = Ui.row(6, back, save);
        if (booking.status() == BookingStatus.CONFIRMED) {
            actions.add(action(booking, "Cancel ride", BookingStatus.CANCELLED));
            if (admin) {
                actions.add(action(booking, "Complete ride", BookingStatus.COMPLETED));
            }
        }
        home.page(fresh ? "Booking confirmed" : "Ride #" + booking.id(),
                Ui.scroll(Ui.north(Ui.card(24, Ui.stack(14, Ui.tag(booking.status().name()), text, actions)))));
    }

    private JButton action(Booking b, String label, BookingStatus next) {
        JButton button = Ui.primary(label);
        button.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(home.root(), label + " #" + b.id() + "?", label,
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                rides.transition(button, b.id(), next, this::open);
            }
        });
        return button;
    }

    public static String receiptText(Booking b) {
        var f = b.fare();
        StringBuilder out = new StringBuilder("RideEase   /   #").append(b.id()).append("   /   ")
                .append(b.status()).append("   /   ").append(DATE.format(b.bookedAt())).append("\n\n")
                .append(b.customer().name()).append("    /    Passengers: ").append(b.passengers()).append("\n")
                .append(b.route().pickup().name()).append("  ->  ").append(b.route().drop().name())
                .append("    /    ").append(b.route().distanceKm()).append(" km\n")
                .append(b.vehicle().category().name()).append("    /    ").append(b.vehicle().model())
                .append("    /    ").append(b.vehicle().vehicleNumber()).append("\nDriver: ")
                .append(b.driver().name()).append("    /    ").append(b.driver().phone()).append("\n\n")
                .append("Base fare:  INR ").append(f.tariff().baseFare()).append("\n")
                .append("Travel at INR ").append(f.tariff().pricePerKm()).append("/km:  INR ")
                .append(f.distanceCharge()).append("\n");
        f.extras().forEach(extra -> out.append(extra.name()).append(":  INR ").append(extra.price()).append("\n"));
        return out.append("\nTotal fare:  INR ").append(f.total()).append("    /    ")
                .append(b.paymentMethod() == PaymentMethod.CASH ? "Cash" : "UPI (simulation)").toString();
    }
}
