package com.rideease.model;

import com.rideease.exception.InvalidLocationException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/** The current admin-editable data. Bookings keep separate historical snapshots. */
public record Catalog(List<Cab> categories, List<Vehicle> vehicles, List<Driver> drivers,
                      List<Location> locations, List<Route> routes, List<ExtraService> extras) {
    public Catalog {
        categories = List.copyOf(categories);
        drivers = List.copyOf(drivers);
        locations = List.copyOf(locations);
        extras = List.copyOf(extras);
        Map<String, Cab> byName = unique(categories, Cab::name);
        Map<Integer, Location> byId = unique(locations, Location::id);
        unique(vehicles, Vehicle::id);
        unique(vehicles, v -> v.vehicleNumber().toUpperCase(Locale.ROOT));
        unique(drivers, Driver::id);
        unique(drivers, d -> d.licenseNumber().toUpperCase(Locale.ROOT));
        unique(locations, l -> l.name().toLowerCase(Locale.ROOT));
        unique(extras, ExtraService::id);

        // Editing a category or location updates every reference in the current catalog.
        vehicles = vehicles.stream().map(v -> new Vehicle(v.id(), v.vehicleNumber(), v.model(),
                require(byName, v.category().name()), v.active())).toList();
        routes = routes.stream().map(r -> new Route(require(byId, r.pickup().id()),
                require(byId, r.drop().id()), r.distanceKm())).toList();
        unique(routes, r -> List.of(Math.min(r.pickup().id(), r.drop().id()),
                Math.max(r.pickup().id(), r.drop().id())));
    }

    public Route route(int pickupId, int dropId) {
        for (Route route : routes) {
            if (route.pickup().id() == pickupId && route.drop().id() == dropId) {
                return route;
            }
            if (route.pickup().id() == dropId && route.drop().id() == pickupId) {
                return route.reversed();
            }
        }
        throw new InvalidLocationException("Choose two locations with a predefined route.");
    }

    private static <K, V> Map<K, V> unique(List<V> values, Function<V, K> key) {
        Map<K, V> index = new HashMap<>();
        for (V value : values) {
            if (index.put(key.apply(value), value) != null) {
                throw new IllegalArgumentException("Duplicate catalog entry for " + value.getClass().getSimpleName());
            }
        }
        return index;
    }

    private static <K, V> V require(Map<K, V> index, K key) {
        V result = index.get(key);
        if (result == null) {
            throw new IllegalArgumentException("Missing catalog reference: " + key);
        }
        return result;
    }
}
