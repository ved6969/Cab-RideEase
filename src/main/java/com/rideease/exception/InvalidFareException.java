package com.rideease.exception;

public final class InvalidFareException extends RideEaseException {
    private static final long serialVersionUID = 1L;

    public InvalidFareException(String message) {
        super(message);
    }
}
