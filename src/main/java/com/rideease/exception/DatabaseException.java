package com.rideease.exception;

public final class DatabaseException extends RideEaseException {
    private static final long serialVersionUID = 1L;

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
