package com.rideease.model;

import com.rideease.exception.InvalidLocationException;

public record Location(int id, String name) {
    public Location {
        ModelChecks.requireId(id);
        if (name == null || name.isBlank()) {
            throw new InvalidLocationException("Enter a location name.");
        }
        name = name.strip();
    }
}
