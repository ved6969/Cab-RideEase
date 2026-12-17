package com.rideease.model;

import java.util.Objects;

/** An individual vehicle in the fleet. Activity is distinct from being free for a ride. */
public record Vehicle(long id, String vehicleNumber, String model, Cab category, boolean active) {
    public Vehicle {
        ModelChecks.requireId(id);
        vehicleNumber = ModelChecks.text(vehicleNumber, "Vehicle number");
        model = ModelChecks.text(model, "Vehicle model");
        Objects.requireNonNull(category, "Cab category");
    }
}
