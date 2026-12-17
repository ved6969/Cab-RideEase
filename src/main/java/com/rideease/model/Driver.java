package com.rideease.model;

public record Driver(long id, String name, String phone, String licenseNumber, boolean active) {
    public Driver {
        ModelChecks.requireId(id);
        name = ModelChecks.text(name, "Driver name");
        phone = ModelChecks.text(phone, "Driver phone");
        if (!phone.matches("[0-9]{10}")) {
            throw new IllegalArgumentException("Enter a 10-digit driver phone number.");
        }
        licenseNumber = ModelChecks.text(licenseNumber, "License number");
    }
}
