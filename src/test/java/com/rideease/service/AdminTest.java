package com.rideease.service;

import com.rideease.enums.*;
import com.rideease.exception.AuthorizationException;
import com.rideease.model.*;
import static com.rideease.service.TestData.expect;

public final class AdminTest {
    public static void main(String[] args) throws Exception {
        try (var t = new TestData()) {
            AdminService admin = new AdminService(t.auth, t.catalog, t.users, t.history);
            expect(AuthorizationException.class, admin::load);
            expect(AuthorizationException.class, () -> admin.vehicle(0, "TEST", "New", "Mini", true));
            var c = t.catalog.load();
            Vehicle mini = c.vehicles().getFirst();
            Booking ride = t.rides.confirm(mini, 3, mini.category().quote(c.route(1, 5), c.extras()), PaymentMethod.CASH);
            t.login(t.owner);
            assert admin.load().customers().size() == 1;
            t.rides.transition(ride.id(), BookingStatus.COMPLETED);
            assert admin.load().bookings().getFirst().status() == BookingStatus.COMPLETED;
            admin.vehicle(0, "TEST", "New", "Mini", true);
            admin.driver(0, "New", "1111111111", "LIC5", true);
            expect(IllegalArgumentException.class, () -> admin.vehicle(0, "test", "New", "Mini", true));
            admin.driver(5, "Changed", "2222222222", "LIC5", false);
            admin.vehicle(5, "TEST", "Updated", "SUV", false);
            Catalog after = admin.load().catalog();
            assert after.vehicles().size() == 5 && !after.vehicles().getLast().active();
            assert after.drivers().size() == 5 && !after.drivers().getLast().active();
            t.login(t.rider);
            assert t.rides.options().vehicles().size() == 4;
            assert t.rides.options().drivers().size() == 4;
            System.out.println("Passed: admin permissions, fleet changes, driver availability and ride completion.");
        }
    }
}
