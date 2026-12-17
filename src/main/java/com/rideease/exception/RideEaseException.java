package com.rideease.exception;

/** Base for expected errors that a controller can report to the user. */
public abstract class RideEaseException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    protected RideEaseException(String message) {
        super(message);
    }

    protected RideEaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
