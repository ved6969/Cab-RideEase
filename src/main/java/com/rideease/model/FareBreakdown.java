package com.rideease.model;

import com.rideease.exception.InvalidFareException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Immutable receipt inputs. All monetary values are in INR. */
public record FareBreakdown(Route route, Tariff tariff, List<ExtraService> extras) {
    public FareBreakdown {
        Objects.requireNonNull(route, "Route");
        Objects.requireNonNull(tariff, "Tariff");
        extras = List.copyOf(extras);
        Set<Integer> serviceIds = new HashSet<>();
        for (ExtraService extra : extras) {
            if (!serviceIds.add(extra.id())) {
                throw new InvalidFareException("Select each additional service only once.");
            }
        }
    }

    public BigDecimal distanceCharge() {
        return route.distanceKm().multiply(tariff.pricePerKm()).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal extrasTotal() {
        return extras.stream()
                .map(ExtraService::price)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    public BigDecimal total() {
        return tariff.baseFare().add(distanceCharge()).add(extrasTotal());
    }
}
