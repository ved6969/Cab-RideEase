package com.rideease.exception;

public final class InvalidBookingStatusException extends RideEaseException {
    private static final long serialVersionUID = 1L;

    public InvalidBookingStatusException(String message) {
        super(message);
    }
}
