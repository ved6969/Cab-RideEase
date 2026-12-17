package com.rideease.service;

import com.rideease.exception.*;
import com.rideease.enums.PaymentMethod;
import com.rideease.model.*;
import java.util.List;
import static com.rideease.service.TestData.expect;

public final class BookingTest {
    public static void main(String[] args) throws Exception {
        try (var data = new TestData()) {
            BookingService service = data.rides;
            Catalog c = service.options().catalog();
            Vehicle car = c.vehicles().get(1);
            Route trip = c.route(1, 5);
            FareBreakdown fare = car.category().quote(trip, c.extras());
            expect(InvalidFareException.class, () -> service.confirm(car, 2,
                    new Mini().quote(trip, List.of()), PaymentMethod.CASH));
            expect(PassengerLimitException.class, () -> service.confirm(car, 5, fare, PaymentMethod.CASH));
            Booking booking = service.confirm(car, 2, fare, PaymentMethod.UPI_DEMO);
            assert booking.id() == 1 && booking.fare().total().toPlainString().equals("395.00");
            assert service.options().drivers().size() == 3;
            assert service.options().offers(trip, 2).size() == 3;
            expect(CabUnavailableException.class, () -> service.confirm(car, 2, fare, PaymentMethod.CASH));
            assert data.history.findAll().size() == 1;
            data.login(data.owner);
            expect(AuthorizationException.class, service::options);
            System.out.println("Passed: quote checks, payment, availability and repeat confirmation.");
        }
    }
}
