package com.rideease.model;

import java.math.BigDecimal;

/** Changing a price creates a new tariff, leaving past bookings intact. */
public record Tariff(BigDecimal baseFare, BigDecimal pricePerKm) {
    public Tariff {
        baseFare = ModelChecks.money(baseFare);
        pricePerKm = ModelChecks.money(pricePerKm);
    }
}
