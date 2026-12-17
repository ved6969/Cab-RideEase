package com.rideease.service;

import com.rideease.enums.*;
import com.rideease.exception.InvalidFareException;
import com.rideease.model.*;
import java.time.Instant;
import java.util.List;
import static com.rideease.service.TestData.expect;

public final class ReportTest {
    public static void main(String[] args) throws Exception {
        try (var t = new TestData()) {
            var admin = new AdminService(t.auth, t.catalog, t.users, t.history);
            Catalog c = t.catalog.load();
            Route way = c.route(1, 5);
            for (int i = 0; i < 3; i++) {
                Vehicle v = c.vehicles().get(i);
                t.rides.confirm(v, 2, v.category().quote(way, List.of()), PaymentMethod.CASH);
            }
            t.login(t.owner);
            t.rides.transition(1, BookingStatus.COMPLETED);
            t.rides.transition(3, BookingStatus.CANCELLED);
            admin.pricing("Mini", "55.50", "12");
            admin.location(0, "Pune Demo");
            admin.distance(11, 1, "7.50", true);
            admin.distance(1, 11, "8.25", false);
            expect(IllegalArgumentException.class, () -> admin.distance(11, 1, "9", true));
            expect(IllegalArgumentException.class, () -> admin.pricing("Mini", "-20", "12"));
            var info = admin.load();
            assert info.catalog().route(11, 1).distanceKm().toPlainString().equals("8.25");
            var report = RevenueReport.since(info.bookings(), Instant.MIN);
            assert report.completed() == 1 && report.total().toPlainString().equals("190.00");
            assert RevenueReport.since(info.bookings(), Instant.MAX).completed() == 0;
            t.login(t.rider);
            var mini = c.vehicles().getFirst();
            expect(InvalidFareException.class, () ->
                    t.rides.confirm(mini, 1, mini.category().quote(way, List.of()), PaymentMethod.CASH));
            assert t.rides.options().catalog().vehicles().getFirst().category().quote(way, List.of())
                    .total().toPlainString().equals("235.50");
            System.out.println("Passed: editable prices, route pairs, stale quotes and completed-only reports.");
        }
    }
}
