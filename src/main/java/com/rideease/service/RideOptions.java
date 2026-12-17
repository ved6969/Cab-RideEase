package com.rideease.service;

import com.rideease.model.*;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** An availability snapshot for instant comparisons without disk reads on the UI thread. */
public record RideOptions(Catalog catalog, List<Vehicle> vehicles, List<Driver> drivers) {
    public RideOptions {
        vehicles = List.copyOf(vehicles);
        drivers = List.copyOf(drivers);
    }

    public List<Vehicle> offers(Route route, int passengers) {
        if (drivers.isEmpty()) {
            return List.of();
        }
        Map<String, Vehicle> byCategory = new LinkedHashMap<>();
        for (Vehicle vehicle : vehicles) {
            if (vehicle.category().canSeat(passengers)) {
                byCategory.putIfAbsent(vehicle.category().name(), vehicle);
            }
        }
        return byCategory.values().stream()
                .sorted(Comparator.comparing(v -> v.category().quote(route, List.of()).total())).toList();
    }
}
