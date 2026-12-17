package com.rideease.exception;

public final class PassengerLimitException extends RideEaseException {
    private static final long serialVersionUID = 1L;

    public PassengerLimitException(String message) {
        super(message);
    }
}
