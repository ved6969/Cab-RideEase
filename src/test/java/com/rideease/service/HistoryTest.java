package com.rideease.service;

import com.rideease.enums.*;
import com.rideease.exception.*;
import com.rideease.model.*;
import com.rideease.view.customer.HistoryPanel;
import static com.rideease.service.TestData.expect;

public final class HistoryTest {
    public static void main(String[] args) throws Exception {
        try (var t = new TestData()) {
            Catalog c = t.catalog.load();
            Vehicle car = c.vehicles().get(1);
            Booking b = t.rides.confirm(car, 2, car.category().quote(c.route(5, 1), c.extras()), PaymentMethod.CASH);
            assert HistoryPanel.receiptText(b).contains("INR 395.00");
            assert t.rides.history().size() == 1;
            expect(AuthorizationException.class, () -> t.rides.transition(1, BookingStatus.COMPLETED));
            Customer other = t.auth.registerCustomer("Other", "second@example.org", "1111111111", t.password());
            t.login(other);
            assert t.rides.history().isEmpty();
            expect(AuthorizationException.class, () -> t.rides.transition(1, BookingStatus.CANCELLED));
            t.login(t.rider);
            t.rides.transition(1, BookingStatus.CANCELLED);
            assert t.rides.history().getFirst().status() == BookingStatus.CANCELLED;
            assert t.rides.options().vehicles().size() == 4;
            t.auth.logout();
            expect(AuthenticationException.class, t.rides::history);
            System.out.println("Passed: customer history isolation, cancellation, receipt and logout.");
        }
    }
}
