package com.rideease.model;

import com.rideease.exception.InvalidFareException;
import java.math.BigDecimal;

final class ModelChecks {
    private ModelChecks() {}

    static void requireId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive.");
        }
    }

    static String text(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value.strip();
    }

    static BigDecimal money(BigDecimal amount) {
        if (amount == null || amount.signum() < 0 || amount.stripTrailingZeros().scale() > 2) {
            throw new InvalidFareException("Enter a non-negative price with at most two decimal places.");
        }
        return amount.setScale(2);
    }
}
