package com.rideease.service;

import com.rideease.enums.BookingStatus;
import com.rideease.enums.PaymentMethod;
import com.rideease.exception.*;
import java.time.Instant;
import com.rideease.model.*;
import com.rideease.repository.BookingRepository;
import com.rideease.repository.CatalogRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class BookingService {
    private final AuthService auth;
    private final CatalogRepository catalogs;
    private final BookingRepository bookings;

    public BookingService(AuthService auth, CatalogRepository catalogs, BookingRepository bookings) {
        this.auth = auth;
        this.catalogs = catalogs;
        this.bookings = bookings;
    }

    public List<Booking> history() {
        var user = auth.currentUser().orElseThrow(() -> new AuthenticationException("Sign in first."));
        List<Booking> result = user instanceof Admin ? bookings.findAll() : bookings.findByCustomer(user.id());
        return result.reversed();
    }

    public void transition(long id, BookingStatus status) {
        Booking booking = bookings.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Booking does not exist."));
        auth.requireBookingAccess(booking);
        if (status == BookingStatus.COMPLETED) {
            auth.requireAdmin();
        }
        bookings.updateStatus(id, status);
    }

    public RideOptions options() {
        auth.requireCustomer();
        return available(catalogs.load(), bookings.findAll());
    }

    public Booking confirm(Vehicle selected, int passengers, FareBreakdown quote, PaymentMethod payment) {
        Customer customer = auth.requireCustomer();
        Catalog catalog = catalogs.load();
        List<Booking> history = bookings.findAll();
        RideOptions options = available(catalog, history);
        Vehicle vehicle = options.vehicles().stream().filter(v -> v.id() == selected.id()).findFirst()
                .orElseThrow(() -> new CabUnavailableException("Cab is unavailable. Refresh the list of rides."));
        if (options.drivers().isEmpty()) {
            throw new DriverUnavailableException("No drivers are available. Please try again later.");
        }
        Route route = catalog.route(quote.route().pickup().id(), quote.route().drop().id());
        Cab cab = vehicle.category();
        if (!cab.name().equals(selected.category().name()) || !catalog.extras().containsAll(quote.extras())
                || !cab.quote(route, quote.extras()).equals(quote)) {
            throw new InvalidFareException("Your quote has changed. Refresh the list of rides and review the fare.");
        }
        long lastId = history.stream().mapToLong(Booking::id).max().orElse(0);
        Booking booking = new Booking(Math.incrementExact(lastId), customer, vehicle, options.drivers().getFirst(),
                route, passengers, quote.extras(), payment, Instant.now());
        bookings.save(booking);
        return booking;
    }

    private RideOptions available(Catalog catalog, List<Booking> history) {
        Set<Long> busyCars = new HashSet<>();
        Set<Long> busyDrivers = new HashSet<>();
        for (Booking b : history) {
            if (b.status() == BookingStatus.CONFIRMED) {
                busyCars.add(b.vehicle().id());
                busyDrivers.add(b.driver().id());
            }
        }
        return new RideOptions(catalog,
                catalog.vehicles().stream().filter(v -> v.active() && !busyCars.contains(v.id())).toList(),
                catalog.drivers().stream().filter(d -> d.active() && !busyDrivers.contains(d.id())).toList());
    }
}
