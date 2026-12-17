package com.rideease.service;

import com.rideease.model.*;
import com.rideease.repository.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToLongFunction;

public final class AdminService {
    public record Data(Catalog catalog, List<User> customers, List<Booking> bookings) {}

    private final AuthService session;
    private final CatalogRepository catalog;
    private final UserRepository users;
    private final BookingRepository bookings;

    public AdminService(AuthService session, CatalogRepository catalog,
                        UserRepository users, BookingRepository bookings) {
        this.session = session;
        this.catalog = catalog;
        this.users = users;
        this.bookings = bookings;
    }

    public Data load() {
        session.requireAdmin();
        return new Data(catalog.load(), users.findAll().stream().filter(Customer.class::isInstance).toList(),
                bookings.findAll().reversed());
    }

    /** Zero denotes a new entry. Existing IDs are never recycled. */
    public void vehicle(long id, String number, String model, String type, boolean active) {
        session.requireAdmin();
        catalog.update(c -> {
            Cab cab = c.categories().stream().filter(t -> t.name().equals(type)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Select an existing category."));
            long key = id == 0 ? next(c.vehicles(), Vehicle::id) : id;
            Vehicle vehicle = new Vehicle(key, number, model, cab, active);
            return new Catalog(c.categories(), replace(c.vehicles(), id, Vehicle::id, vehicle),
                    c.drivers(), c.locations(), c.routes(), c.extras());
        });
    }

    public void driver(long id, String name, String phone, String license, boolean active) {
        session.requireAdmin();
        catalog.update(c -> {
            long key = id == 0 ? next(c.drivers(), Driver::id) : id;
            Driver driver = new Driver(key, name, phone, license, active);
            return new Catalog(c.categories(), c.vehicles(), replace(c.drivers(), id, Driver::id, driver),
                    c.locations(), c.routes(), c.extras());
        });
    }

    public void pricing(String category, String base, String perKm) {
        session.requireAdmin();
        Tariff tariff = new Tariff(decimal(base), decimal(perKm));
        catalog.update(c -> {
            var types = new ArrayList<>(c.categories());
            Cab old = types.stream().filter(t -> t.name().equals(category)).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Unknown category."));
            int seats = old.capacity();
            Cab updated = switch (old) {
                case Mini ignored -> new Mini(seats, tariff);
                case Sedan ignored -> new Sedan(seats, tariff);
                case SUV ignored -> new SUV(seats, tariff);
                case Luxury ignored -> new Luxury(seats, tariff);
            };
            types.set(types.indexOf(old), updated);
            return new Catalog(types, c.vehicles(), c.drivers(), c.locations(), c.routes(), c.extras());
        });
    }

    public void location(int id, String name) {
        session.requireAdmin();
        catalog.update(c -> {
            int key = id == 0 ? Math.toIntExact(next(c.locations(), Location::id)) : id;
            var places = replace(c.locations(), id, Location::id, new Location(key, name));
            return new Catalog(c.categories(), c.vehicles(), c.drivers(), places, c.routes(), c.extras());
        });
    }

    public void distance(int start, int end, String km, boolean adding) {
        session.requireAdmin();
        catalog.update(c -> {
            int a = Math.min(start, end);
            int b = Math.max(start, end);
            Location pickup = c.locations().stream().filter(l -> l.id() == a).findFirst().orElseThrow();
            Location drop = c.locations().stream().filter(l -> l.id() == b).findFirst().orElseThrow();
            Route route = new Route(pickup, drop, decimal(km));
            var routes = new ArrayList<>(c.routes());
            boolean existed = routes.removeIf(r -> Math.min(r.pickup().id(), r.drop().id()) == a
                    && Math.max(r.pickup().id(), r.drop().id()) == b);
            if (adding == existed) {
                throw new IllegalArgumentException(adding ? "Route already exists. Edit it instead." : "Route missing.");
            }
            routes.add(route);
            return new Catalog(c.categories(), c.vehicles(), c.drivers(), c.locations(), routes, c.extras());
        });
    }

    private java.math.BigDecimal decimal(String input) {
        if (!input.strip().matches("[0-9]{1,8}(\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException("Enter a positive number or zero with up to two decimal places.");
        }
        return new java.math.BigDecimal(input.strip());
    }

    private static <T> long next(List<T> entries, ToLongFunction<T> key) {
        return Math.incrementExact(entries.stream().mapToLong(key).max().orElse(0));
    }

    private static <T> List<T> replace(List<T> values, long id, ToLongFunction<T> key, T entry) {
        var copy = new ArrayList<>(values);
        if (id == 0) {
            copy.add(entry);
            return copy;
        }
        for (int i = 0; i < copy.size(); i++) {
            if (key.applyAsLong(copy.get(i)) == id) {
                copy.set(i, entry);
                return copy;
            }
        }
        throw new IllegalArgumentException("That entry no longer exists. Refresh the list.");
    }
}
