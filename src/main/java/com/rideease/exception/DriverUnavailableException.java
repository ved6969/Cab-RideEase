package com.rideease.exception;

public final class DriverUnavailableException extends RideEaseException {
    private static final long serialVersionUID = 1L;

    public DriverUnavailableException(String message) {
        super(message);
    }
}
