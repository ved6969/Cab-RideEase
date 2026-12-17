package com.rideease.view.admin;

import com.rideease.controller.*;
import com.rideease.model.*;
import com.rideease.service.AdminService;
import com.rideease.service.AdminService.Data;
import com.rideease.view.Dashboard;
import com.rideease.view.components.Ui;
import com.rideease.view.customer.HistoryPanel;
import java.awt.BorderLayout;
import java.util.function.Function;
import java.util.function.IntConsumer;
import javax.swing.*;

public final class AdminPanel {
    private final Dashboard home;
    private final AdminController controller;

    public AdminPanel(Dashboard home, AdminController controller, BookingController bookings) {
        this.home = home;
        this.controller = controller;
        link("Overview", this::overview);
        link("Vehicles", this::vehicles);
        link("Drivers", this::drivers);
        link("Pricing", this::pricing);
        link("Locations", this::locations);
        link("Routes", this::routes);
        link("Customers", this::customers);
        link("Reports", Reports::view);
        home.link("Bookings", new HistoryPanel(home, bookings, true)::open);
    }

    private void link(String title, Function<Data, JComponent> view) {
        home.link(title, () -> controller.load(home.root(), d -> home.page(title, view.apply(d))));
    }

    public JComponent overview(Data data) {
        var c = data.catalog();
        JPanel stats = Ui.grid(4, 10, metric("Bookings", data.bookings().size()),
                metric("Customers", data.customers().size()), metric("Vehicles", c.vehicles().size()),
                metric("Drivers", c.drivers().size()));
        Object[][] rows = data.bookings().stream().limit(8).map(b -> new Object[]{"#" + b.id(),
                b.customer().name(), b.vehicle().category().name(), "\u20b9" + b.fare().total(),
                b.status().name()}).toArray(Object[][]::new);
        JPanel panel = Ui.panel(new BorderLayout(0, 15));
        panel.add(Ui.stack(22, stats, Ui.heading("Recent rides")), BorderLayout.NORTH);
        panel.add(rows.length == 0 ? Ui.north(Ui.card(20, Ui.hint("No rides booked yet.")))
                : Ui.scroll(Ui.table(new String[]{"Ride", "Customer", "Cab", "Fare", "Status"}, rows)));
        return panel;
    }

    private JPanel metric(String title, long value) {
        return Ui.card(16, Ui.stack(6, Ui.hint(title), Ui.title(Long.toString(value))));
    }

    private JComponent customers(Data data) {
        Object[][] rows = data.customers().stream().map(u -> new Object[]{u.id(), u.name(), u.email(), u.phone()})
                .toArray(Object[][]::new);
        return Ui.scroll(Ui.table(new String[]{"ID", "Customer", "Email", "Phone"}, rows));
    }

    private JComponent vehicles(Data data) {
        var cars = data.catalog().vehicles();
        Object[][] rows = cars.stream().map(v -> new Object[]{v.vehicleNumber(), v.model(),
                v.category().name(), v.active() ? "Active" : "Disabled"}).toArray(Object[][]::new);
        return editorList(new String[]{"Registration", "Model", "Category", "Status"}, rows, "Add vehicle", index -> {
            Vehicle old = index < 0 ? null : cars.get(index);
            var plate = entry(old == null ? "" : old.vehicleNumber());
            var model = entry(old == null ? "" : old.model());
            var type = Ui.input(new JComboBox<>(data.catalog().categories().stream()
                    .map(Cab::name).toArray(String[]::new)));
            if (old != null) {
                type.setSelectedItem(old.category().name());
            }
            var active = new JCheckBox("Active", old == null || old.active());
            edit("Vehicles", Ui.stack(14, Ui.field("Registration", plate), Ui.field("Model", model),
                    Ui.field("Category", type), active), () -> {
                String number = plate.getText();
                String vehicleModel = model.getText();
                String category = (String) type.getSelectedItem();
                boolean enabled = active.isSelected();
                return service -> service.vehicle(old == null ? 0 : old.id(), number, vehicleModel, category, enabled);
            });
        });
    }

    private JComponent drivers(Data data) {
        var list = data.catalog().drivers();
        Object[][] rows = list.stream().map(d -> new Object[]{d.name(), d.phone(), d.licenseNumber(),
                d.active() ? "Active" : "Disabled"}).toArray(Object[][]::new);
        return editorList(new String[]{"Name", "Phone", "Licence", "Status"}, rows, "Add driver", index -> {
            Driver old = index < 0 ? null : list.get(index);
            var name = entry(old == null ? "" : old.name());
            var phone = entry(old == null ? "" : old.phone());
            var licence = entry(old == null ? "" : old.licenseNumber());
            var active = new JCheckBox("Active", old == null || old.active());
            edit("Drivers", Ui.stack(14, Ui.field("Name", name), Ui.field("Mobile number", phone),
                    Ui.field("Licence", licence), active), () -> {
                String driver = name.getText();
                String mobile = phone.getText();
                String number = licence.getText();
                boolean enabled = active.isSelected();
                return service -> service.driver(old == null ? 0 : old.id(), driver, mobile, number, enabled);
            });
        });
    }

    private JComponent pricing(Data data) {
        var types = data.catalog().categories();
        Object[][] rows = types.stream().map(t -> new Object[]{t.name(), t.capacity(),
                t.tariff().baseFare(), t.tariff().pricePerKm()}).toArray(Object[][]::new);
        return editorList(new String[]{"Cab type", "Seats", "Base (INR)", "INR per km"}, rows, null, index -> {
            Cab cab = types.get(index);
            var base = entry(cab.tariff().baseFare().toPlainString());
            var rate = entry(cab.tariff().pricePerKm().toPlainString());
            edit("Pricing", Ui.stack(14, Ui.heading(cab.name()), Ui.field("Base fare (INR)", base),
                    Ui.field("Price per km (INR)", rate), Ui.hint("Confirmed rides keep their original price.")), () -> {
                String first = base.getText();
                String second = rate.getText();
                return service -> service.pricing(cab.name(), first, second);
            });
        });
    }

    private JComponent locations(Data data) {
        var places = data.catalog().locations();
        Object[][] rows = places.stream().map(p -> new Object[]{p.id(), p.name()}).toArray(Object[][]::new);
        return editorList(new String[]{"ID", "Location"}, rows, "Add location", i -> {
            var name = entry(i < 0 ? "" : places.get(i).name());
            edit("Locations", Ui.stack(12, Ui.field("Name", name),
                    Ui.hint("Add distances under Routes to connect a new location.")), () -> {
                String value = name.getText();
                return service -> service.location(i < 0 ? 0 : places.get(i).id(), value);
            });
        });
    }

    private JComponent routes(Data data) {
        var routes = data.catalog().routes();
        var places = data.catalog().locations();
        String[] names = places.stream().map(Location::name).toArray(String[]::new);
        Object[][] rows = routes.stream().map(r -> new Object[]{r.pickup().name(), r.drop().name(),
                r.distanceKm()}).toArray(Object[][]::new);
        return editorList(new String[]{"Location A", "Location B", "Distance (km)"}, rows, "Add route", i -> {
            var a = Ui.input(new JComboBox<>(names));
            var b = Ui.input(new JComboBox<>(names));
            var km = entry(i < 0 ? "" : routes.get(i).distanceKm().toPlainString());
            if (i >= 0) {
                a.setSelectedItem(routes.get(i).pickup().name());
                b.setSelectedItem(routes.get(i).drop().name());
                a.setEnabled(false);
                b.setEnabled(false);
            }
            edit("Routes", Ui.stack(14, Ui.grid(2, 10, Ui.field("Location A", a), Ui.field("Location B", b)),
                    Ui.field("Distance in km (both directions)", km)), () -> {
                int start = places.get(a.getSelectedIndex()).id();
                int end = places.get(b.getSelectedIndex()).id();
                String value = km.getText();
                return service -> service.distance(start, end, value, i < 0);
            });
        });
    }

    private JTextField entry(String value) {
        return Ui.input(new JTextField(value));
    }

    private JComponent editorList(String[] headers, Object[][] rows, String addLabel, IntConsumer open) {
        JTable table = Ui.table(headers, rows);
        JButton change = Ui.secondary("Edit selected");
        change.addActionListener(e -> {
            int index = table.getSelectedRow();
            if (index < 0) {
                Tasks.error(home.root(), "Select a row to edit.");
            } else {
                open.accept(table.convertRowIndexToModel(index));
            }
        });
        JPanel actions = Ui.row(6, change);
        if (addLabel != null) {
            JButton add = Ui.primary(addLabel);
            add.addActionListener(e -> open.accept(-1));
            actions.add(add);
        }
        JPanel panel = Ui.panel(new BorderLayout(0, 16));
        panel.add(actions, BorderLayout.NORTH);
        panel.add(Ui.scroll(table));
        return panel;
    }

    private void edit(String page, JPanel form,
                      java.util.function.Supplier<java.util.function.Consumer<AdminService>> action) {
        JButton save = Ui.primary("Save changes");
        JButton cancel = Ui.secondary("Cancel");
        cancel.addActionListener(e -> home.open(page));
        save.addActionListener(e -> controller.edit(save, action.get(), () -> {
            home.notifySaved();
            home.open(page);
        }));
        home.page(page, Ui.scroll(Ui.north(Ui.card(24, Ui.stack(20, form, Ui.row(6, save, cancel))))));
    }
}
