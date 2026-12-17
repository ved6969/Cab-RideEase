package com.rideease.repository;

import com.rideease.model.Cab;
import com.rideease.model.Catalog;
import com.rideease.model.Driver;
import com.rideease.model.ExtraService;
import com.rideease.model.Location;
import com.rideease.model.Luxury;
import com.rideease.model.Mini;
import com.rideease.model.Route;
import com.rideease.model.SUV;
import com.rideease.model.Sedan;
import com.rideease.model.Vehicle;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** First-run data. Distances and driver details are illustrative. */
final class SampleCatalog {
    private SampleCatalog() {}

    static Catalog create() {
        List<Cab> categories = List.of(new Mini(), new Sedan(), new SUV(), new Luxury());
        List<Vehicle> vehicles = List.of(
                new Vehicle(1, "DEMO-001", "Swift", categories.get(0), true),
                new Vehicle(2, "DEMO-002", "City", categories.get(1), true),
                new Vehicle(3, "DEMO-003", "Scorpio", categories.get(2), true),
                new Vehicle(4, "DEMO-004", "E-Class", categories.get(3), true));
        List<Driver> drivers = List.of(
                new Driver(1, "Demo Driver A", "0000000001", "DEMO-DL-01", true),
                new Driver(2, "Demo Driver B", "0000000002", "DEMO-DL-02", true),
                new Driver(3, "Demo Driver C", "0000000003", "DEMO-DL-03", true),
                new Driver(4, "Demo Driver D", "0000000004", "DEMO-DL-04", true));
        List<Location> locations = List.of(
                new Location(1, "Katraj"),
                new Location(2, "Swargate"),
                new Location(3, "Pune Station"),
                new Location(4, "Hinjewadi"),
                new Location(5, "Wakad"),
                new Location(6, "Kothrud"),
                new Location(7, "Hadapsar"),
                new Location(8, "Viman Nagar"),
                new Location(9, "Shivajinagar"),
                new Location(10, "Baner"));
        List<ExtraService> extras = List.of(
                new ExtraService(1, "Extra luggage", BigDecimal.valueOf(50)),
                new ExtraService(2, "Child seat", BigDecimal.valueOf(75)));
        return new Catalog(categories, vehicles, drivers, locations, routes(locations), extras);
    }

    private static List<Route> routes(List<Location> locations) {
        // Each row lists distances to the locations after it in the list above.
        int[][] distances = {
            {8, 12, 20, 15, 11, 14, 20, 11, 16},
            {5, 21, 17, 7, 10, 13, 5, 12},
            {22, 19, 10, 9, 8, 5, 14},
            {6, 18, 30, 28, 18, 10},
            {14, 26, 23, 14, 6},
            {16, 18, 7, 10},
            {14, 13, 22},
            {12, 20},
            {9}
        };
        List<Route> routes = new ArrayList<>();
        for (int i = 0; i < distances.length; i++) {
            for (int j = 0; j < distances[i].length; j++) {
                routes.add(new Route(locations.get(i), locations.get(i + j + 1),
                        BigDecimal.valueOf(distances[i][j])));
            }
        }
        return routes;
    }
}
