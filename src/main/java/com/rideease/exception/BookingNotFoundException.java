package com.rideease.exception;

public final class BookingNotFoundException extends RideEaseException {
    private static final long serialVersionUID = 1L;

    public BookingNotFoundException(String message) {
        super(message);
    }
}
