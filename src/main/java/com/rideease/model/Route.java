package com.rideease.model;

import com.rideease.exception.InvalidLocationException;
import java.math.BigDecimal;

/** A trip in the customer's chosen direction with the predefined distance. */
public record Route(Location pickup, Location drop, BigDecimal distanceKm) {
    public Route {
        if (pickup == null || drop == null || pickup.id() == drop.id()) {
            throw new InvalidLocationException("Choose two different locations.");
        }
        if (distanceKm == null || distanceKm.signum() <= 0
                || distanceKm.stripTrailingZeros().scale() > 2) {
            throw new InvalidLocationException("Distance must be positive with at most two decimal places.");
        }
        distanceKm = distanceKm.setScale(2);
    }

    public Route reversed() {
        return new Route(drop, pickup, distanceKm);
    }
}
