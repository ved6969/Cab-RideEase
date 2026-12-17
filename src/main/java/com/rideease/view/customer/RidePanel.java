package com.rideease.view.customer;

import com.rideease.exception.InvalidLocationException;
import com.rideease.model.*;
import com.rideease.service.RideOptions;
import com.rideease.view.components.CarIcon;
import com.rideease.view.components.Ui;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;

public final class RidePanel {
    public record Choice(Vehicle vehicle, Route route, int passengers, List<ExtraService> extras) {}

    private final RideOptions options;
    private final Consumer<Choice> choose;
    private final JComboBox<String> pickup;
    private final JComboBox<String> drop;
    private final JSpinner passengers = Ui.input(new JSpinner(new SpinnerNumberModel(1, 1, 99, 1)));
    private final JPanel results = Ui.panel(new BorderLayout());
    private final JPanel content;

    public RidePanel(RideOptions options, Consumer<Choice> choose, Runnable refresh) {
        this.options = options;
        this.choose = choose;
        String[] places = options.catalog().locations().stream().map(Location::name).toArray(String[]::new);
        pickup = Ui.input(new JComboBox<>(places));
        drop = Ui.input(new JComboBox<>(places));
        if (places.length > 1) {
            drop.setSelectedIndex(Math.min(4, places.length - 1));
        }
        JButton swap = Ui.secondary("Swap");
        swap.addActionListener(e -> {
            int index = pickup.getSelectedIndex();
            pickup.setSelectedIndex(drop.getSelectedIndex());
            drop.setSelectedIndex(index);
        });
        JButton reload = Ui.secondary("Refresh");
        reload.addActionListener(e -> refresh.run());
        JPanel controls = Ui.card(18, Ui.between(Ui.grid(3, 12, Ui.field("Pickup", pickup),
                Ui.field("Drop-off", drop), Ui.field("Passengers", passengers)), Ui.stack(5, swap, reload)));
        content = Ui.panel(new BorderLayout(0, 16));
        content.add(controls, BorderLayout.NORTH);
        content.add(results);
        pickup.addActionListener(e -> update());
        drop.addActionListener(e -> update());
        passengers.addChangeListener(e -> update());
        update();
    }

    public JComponent view() { return Ui.scroll(Ui.north(content)); }

    private void update() {
        results.removeAll();
        try {
            List<Location> locations = options.catalog().locations();
            if (locations.size() < 2) {
                throw new InvalidLocationException("No routes have been configured.");
            }
            int a = locations.get(pickup.getSelectedIndex()).id();
            int b = locations.get(drop.getSelectedIndex()).id();
            Route route = options.catalog().route(a, b);
            int count = (Integer) passengers.getValue();
            List<Vehicle> offers = options.offers(route, count);
            JPanel cards = Ui.grid(2, 14);
            for (Vehicle vehicle : offers) {
                cards.add(card(vehicle, route, count, vehicle == offers.getFirst()));
            }
            String km = route.distanceKm().stripTrailingZeros().toPlainString() + " km";
            JComponent list = offers.isEmpty()
                    ? Ui.card(20, Ui.text("No available cab fits this trip. Change the passenger count or refresh."))
                    : cards;
            results.add(Ui.stack(10, Ui.between(Ui.heading("Available rides"), Ui.tag(km)), list));
        } catch (InvalidLocationException ex) {
            results.add(Ui.card(20, Ui.text(ex.getMessage())));
        }
        results.revalidate();
        results.repaint();
    }

    private JPanel card(Vehicle vehicle, Route route, int count, boolean cheapest) {
        Cab cab = vehicle.category();
        var total = cab.quote(route, List.of()).total();
        JLabel illustration = new JLabel(new CarIcon(cab.name(), 184));
        JButton select = Ui.primary("Select " + cab.name());
        select.addActionListener(e -> choose.accept(new Choice(vehicle, route, count, options.catalog().extras())));
        String features = cab.capacity() + " seats   /   " + String.join(", ", cab.includedServices());
        return Ui.card(16, Ui.stack(6,
                Ui.between(Ui.heading(cab.name()), Ui.heading("\u20b9" + total.toPlainString())),
                illustration, Ui.hint(features), Ui.between(Ui.tag(cheapest ? "BEST PRICE" : ""), select)));
    }
}
