package com.rideease.model;

import java.math.BigDecimal;
import java.util.List;

public final class Mini extends Cab {
    public Mini() {
        this(4, new Tariff(BigDecimal.valueOf(40), BigDecimal.valueOf(10)));
    }

    public Mini(int capacity, Tariff tariff) {
        super("Mini", capacity, tariff);
    }

    @Override
    public List<String> includedServices() {
        return List.of("AC");
    }
}
