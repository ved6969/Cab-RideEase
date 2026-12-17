package com.rideease.view;

import com.rideease.model.Customer;
import com.rideease.repository.FileCatalogRepository;
import com.rideease.service.RideOptions;
import com.rideease.view.Dashboard;
import com.rideease.view.components.Ui;
import com.rideease.view.customer.RidePanel;
import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;

public final class RideTest {
    public static void main(String[] args) throws Exception {
        var temp = Files.createTempDirectory("rides-");
        var c = new FileCatalogRepository(temp).load();
        Files.delete(temp);
        RideOptions available = new RideOptions(c, c.vehicles(), c.drivers());
        assert available.offers(c.route(1, 5), 5).size() == 1;
        assert available.offers(c.route(5, 1), 2).getFirst().category().name().equals("Mini");
        assert new RideOptions(c, c.vehicles(), List.of()).offers(c.route(1, 5), 2).isEmpty();
        SwingUtilities.invokeAndWait(() -> {
            Ui.install();
            var home = new Dashboard(new Customer(1, "Demo", "demo@example.org", "0000000001"), () -> {});
            var result = new AtomicReference<RidePanel.Choice>();
            RidePanel ride = new RidePanel(available, result::set, () -> {});
            home.link("Book a ride", () -> home.page("Where are you going?", ride.view()));
            home.open("Book a ride");
            SwingChecks.render(home.root(), "rides", 1200, 800);
            SwingChecks.button(home.root(), "Swap").doClick();
            SwingChecks.button(home.root(), "Select Sedan").doClick();
            assert result.get().route().equals(c.route(5, 1));
            SwingChecks.button(home.root(), "Dark mode").doClick();
            SwingChecks.render(home.root(), "rides-dark", 900, 650);
        });
        System.out.println("Passed: offers, capacity filtering, swap and cab selection.");
    }
}
