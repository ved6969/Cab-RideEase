package com.rideease.model;

import java.math.BigDecimal;
import java.util.List;

public final class Sedan extends Cab {
    public Sedan() {
        this(4, new Tariff(BigDecimal.valueOf(60), BigDecimal.valueOf(14)));
    }

    public Sedan(int capacity, Tariff tariff) {
        super("Sedan", capacity, tariff);
    }

    @Override
    public List<String> includedServices() {
        return List.of("AC", "Water");
    }
}
