package com.rideease.model;

import com.rideease.enums.BookingStatus;
import com.rideease.enums.PaymentMethod;
import com.rideease.enums.Role;
import com.rideease.exception.CabUnavailableException;
import com.rideease.exception.DriverUnavailableException;
import com.rideease.exception.InvalidBookingStatusException;
import com.rideease.exception.InvalidFareException;
import com.rideease.exception.InvalidLocationException;
import com.rideease.exception.InvalidUserException;
import com.rideease.exception.PassengerLimitException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Run with java -ea so that every assertion is checked. */
public final class ModelTest {
    private static final Customer CUSTOMER = new Customer(1, " Demo ", "ride@example.org", "0000000001");
    private static final Vehicle CAR = new Vehicle(1, "DEMO-002", "City", new Sedan(), true);
    private static final Driver DRIVER = new Driver(1, "Driver", "0000000002", "DL-1", true);
    private static final Location KATRAJ = new Location(1, "Katraj");
    private static final Location WAKAD = new Location(5, "Wakad");
    private static final Route TRIP = new Route(KATRAJ, WAKAD, BigDecimal.valueOf(15));
    private static final ExtraService BAG = new ExtraService(1, "Extra luggage", BigDecimal.valueOf(50));
    private static final ExtraService SEAT = new ExtraService(2, "Child seat", BigDecimal.valueOf(75));

    public static void main(String[] args) {
        if (!ModelTest.class.desiredAssertionStatus()) {
            throw new IllegalStateException("Run ModelTest with -ea.");
        }
        profiles();
        routes();
        categories();
        fares();
        assignments();
        lifecycle();
        System.out.println("Passed: profiles, routes, categories, fares, assignments and booking lifecycle.");
    }

    private static void profiles() {
        User admin = new Admin(2, "Admin", "admin@example.org", "0000000003");
        assert admin.role() == Role.ADMIN;
        assert CUSTOMER.role() == Role.CUSTOMER;
        assert CUSTOMER.name().equals("Demo");
        expect(InvalidUserException.class, () -> new Customer(1, " ", CUSTOMER.email(), CUSTOMER.phone()));
        expect(InvalidUserException.class, () -> new Customer(1, "A", "bad-email", CUSTOMER.phone()));
        expect(InvalidUserException.class, () -> new Customer(1, "A", CUSTOMER.email(), "123"));
    }

    private static void routes() {
        Route back = TRIP.reversed();
        assert back.pickup().equals(WAKAD) && back.drop().equals(KATRAJ);
        assert back.distanceKm().equals(TRIP.distanceKm());
        assert back.reversed().equals(TRIP);
        expect(InvalidLocationException.class, () -> new Route(KATRAJ, new Location(1, "Alias"), BigDecimal.ONE));
        expect(InvalidLocationException.class, () -> new Route(KATRAJ, WAKAD, BigDecimal.ZERO));
        expect(InvalidLocationException.class, () -> new Route(null, WAKAD, BigDecimal.ONE));
    }

    private static void categories() {
        List<Cab> cabs = List.of(new Mini(), new Sedan(), new SUV(), new Luxury());
        List<String> totals = cabs.stream()
                .map(cab -> cab.quote(TRIP, List.of()).total().toPlainString())
                .toList();
        assert totals.equals(List.of("190.00", "270.00", "360.00", "525.00")) : totals;
        assert cabs.stream().filter(c -> c.canSeat(5)).map(Cab::name).toList().equals(List.of("SUV"));
        assert cabs.stream().noneMatch(c -> c.canSeat(0) || c.canSeat(7));
        assert new SUV().canSeat(6);
        assert cabs.stream().allMatch(c -> c.includedServices().contains("AC"));
        assert cabs.stream().filter(c -> c.includedServices().contains("Wi-Fi"))
                .map(Cab::name).toList().equals(List.of("Luxury"));
    }

    private static void fares() {
        List<ExtraService> extras = new ArrayList<>(List.of(BAG));
        Booking confirmed = book(CAR, DRIVER, 2, extras);
        extras.add(SEAT);
        assert confirmed.fare().total().equals(new BigDecimal("320.00"));
        assert confirmed.fare().distanceCharge().equals(new BigDecimal("210.00"));
        assert confirmed.fare().extrasTotal().equals(new BigDecimal("50.00"));
        expect(UnsupportedOperationException.class, () -> confirmed.fare().extras().clear());

        Cab sedan = CAR.category();
        assert sedan.quote(TRIP.reversed(), extras).total().equals(new BigDecimal("395.00"));
        Cab repriced = new Sedan(4, new Tariff(BigDecimal.valueOf(80), BigDecimal.valueOf(16)));
        assert repriced.quote(TRIP, List.of(BAG)).total().equals(new BigDecimal("370.00"));
        assert confirmed.fare().total().equals(new BigDecimal("320.00"));

        Route shortTrip = new Route(KATRAJ, WAKAD, new BigDecimal("1.50"));
        Tariff fractional = new Tariff(BigDecimal.ZERO, new BigDecimal("1.01"));
        assert new FareBreakdown(shortTrip, fractional, List.of()).total().equals(new BigDecimal("1.52"));
        expect(InvalidFareException.class, () -> sedan.quote(TRIP, List.of(BAG, BAG)));
        expect(InvalidFareException.class, () -> new Tariff(BigDecimal.ONE.negate(), BigDecimal.ONE));
        expect(InvalidFareException.class, () -> new ExtraService(2, "Seat", new BigDecimal("1.001")));
    }

    private static void assignments() {
        Vehicle inactive = new Vehicle(2, "DEMO-003", "City", new Sedan(), false);
        Driver offDuty = new Driver(2, "Driver", "0000000003", "DL-2", false);
        expect(CabUnavailableException.class, () -> book(inactive, DRIVER, 1, List.of()));
        expect(DriverUnavailableException.class, () -> book(CAR, offDuty, 1, List.of()));
        expect(PassengerLimitException.class, () -> book(CAR, DRIVER, 5, List.of()));
        expect(PassengerLimitException.class, () -> book(CAR, DRIVER, 0, List.of()));
    }

    private static void lifecycle() {
        Booking first = book(CAR, DRIVER, 4, List.of());
        assert first.status() == BookingStatus.CONFIRMED;
        assert first.customer().id() == CUSTOMER.id() && first.route().equals(TRIP);
        first.complete();
        expect(InvalidBookingStatusException.class, first::cancel);
        expect(InvalidBookingStatusException.class, first::complete);
        assert first.status() == BookingStatus.COMPLETED;

        Booking second = book(CAR, DRIVER, 1, List.of());
        second.cancel();
        expect(InvalidBookingStatusException.class, second::complete);
        expect(InvalidBookingStatusException.class, second::cancel);
        assert second.status() == BookingStatus.CANCELLED;
    }

    private static Booking book(Vehicle car, Driver driver, int passengers, List<ExtraService> extras) {
        return new Booking(1, CUSTOMER, car, driver, TRIP, passengers, extras, PaymentMethod.CASH, Instant.EPOCH);
    }

    private static void expect(Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            if (type.isInstance(ex)) {
                return;
            }
            throw new AssertionError("Expected " + type.getSimpleName(), ex);
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
