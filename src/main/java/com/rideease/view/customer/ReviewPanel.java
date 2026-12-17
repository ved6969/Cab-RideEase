package com.rideease.view.customer;

import com.rideease.controller.BookingController;
import com.rideease.enums.PaymentMethod;
import com.rideease.model.*;
import com.rideease.view.components.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.*;

public final class ReviewPanel {
    private final RidePanel.Choice choice;
    private final Map<JCheckBox, ExtraService> selected = new LinkedHashMap<>();
    private final JLabel total = Ui.title("");
    private final JLabel fees = Ui.text("");

    public ReviewPanel(RidePanel.Choice choice) {
        this.choice = choice;
    }

    public JComponent view(BookingController controller, Runnable back, Consumer<Booking> done) {
        Cab cab = choice.vehicle().category();
        Route route = choice.route();
        FareBreakdown base = quote();
        JPanel options = Ui.grid(1, 10);
        for (ExtraService extra : choice.extras()) {
            JCheckBox box = new JCheckBox(extra.name() + "     + \u20b9" + extra.price());
            box.setOpaque(false);
            box.addActionListener(e -> update());
            selected.put(box, extra);
            options.add(box);
        }
        JComboBox<String> payment = Ui.input(new JComboBox<>(new String[]{"Cash", "UPI (simulation)"}));
        JButton cancel = Ui.secondary("Back");
        cancel.addActionListener(e -> back.run());
        JButton submit = Ui.primary("Confirm booking");
        submit.addActionListener(e -> controller.confirm(submit, choice.vehicle(), choice.passengers(), quote(),
                payment.getSelectedIndex() == 0 ? PaymentMethod.CASH : PaymentMethod.UPI_DEMO, done));
        JPanel details = Ui.card(22, Ui.north(Ui.stack(16, Ui.heading(cab.name()),
                new JLabel(new CarIcon(cab.name(), 224)),
                Ui.text(route.pickup().name() + "  \u2192  " + route.drop().name()),
                Ui.hint(route.distanceKm() + " km    /    Passengers  " + choice.passengers()),
                Ui.tag("OPTIONAL SERVICES"), options, Ui.field("Payment method", payment))));
        JPanel summary = Ui.card(22, Ui.north(Ui.stack(22, Ui.heading("Fare breakdown"),
                Ui.between(Ui.text("Base fare"), Ui.text("\u20b9" + base.tariff().baseFare())),
                Ui.between(Ui.text("Travel at \u20b9" + base.tariff().pricePerKm() + "/km"),
                        Ui.text("\u20b9" + base.distanceCharge())),
                Ui.between(Ui.text("Extras"), fees), new JSeparator(),
                Ui.between(Ui.heading("Total"), total), submit, cancel)));
        update();
        return Ui.scroll(Ui.north(Ui.grid(2, 16, details, summary)));
    }

    private FareBreakdown quote() {
        return choice.vehicle().category().quote(choice.route(), selected.entrySet().stream()
                .filter(e -> e.getKey().isSelected()).map(Map.Entry::getValue).toList());
    }

    private void update() {
        FareBreakdown fare = quote();
        total.setText("\u20b9" + fare.total());
        fees.setText("\u20b9" + fare.extrasTotal());
    }
}
