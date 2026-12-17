package com.rideease.model;

import java.math.BigDecimal;
import java.util.List;

public final class Luxury extends Cab {
    public Luxury() {
        this(4, new Tariff(BigDecimal.valueOf(150), BigDecimal.valueOf(25)));
    }

    public Luxury(int capacity, Tariff tariff) {
        super("Luxury", capacity, tariff);
    }

    @Override
    public List<String> includedServices() {
        return List.of("AC", "Water", "Wi-Fi", "Premium seating");
    }
}
