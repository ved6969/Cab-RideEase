package com.rideease.model;

import com.rideease.exception.PassengerLimitException;
import java.util.List;
import java.util.Objects;

/** A service category, shared by any number of physical vehicles. */
public abstract sealed class Cab permits Mini, Sedan, SUV, Luxury {
    private final String name;
    private final int capacity;
    private final Tariff tariff;

    protected Cab(String name, int capacity, Tariff tariff) {
        if (capacity < 1) {
            throw new PassengerLimitException("A cab must have at least one passenger seat.");
        }
        this.name = name;
        this.capacity = capacity;
        this.tariff = Objects.requireNonNull(tariff, "Tariff");
    }

    public String name() {
        return name;
    }

    public int capacity() {
        return capacity;
    }

    public Tariff tariff() {
        return tariff;
    }

    public boolean canSeat(int passengers) {
        return passengers >= 1 && passengers <= capacity;
    }

    public FareBreakdown quote(Route route, List<ExtraService> extras) {
        return new FareBreakdown(route, tariff, extras);
    }

    public abstract List<String> includedServices();
}
