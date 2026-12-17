package com.rideease.model;

import java.math.BigDecimal;
import java.util.List;

public final class SUV extends Cab {
    public SUV() {
        this(6, new Tariff(BigDecimal.valueOf(90), BigDecimal.valueOf(18)));
    }

    public SUV(int capacity, Tariff tariff) {
        super("SUV", capacity, tariff);
    }

    @Override
    public List<String> includedServices() {
        return List.of("AC", "Water", "Extra space");
    }
}
