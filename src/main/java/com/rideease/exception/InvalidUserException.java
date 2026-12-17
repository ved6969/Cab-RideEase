package com.rideease.exception;

public final class InvalidUserException extends RideEaseException {
    private static final long serialVersionUID = 1L;

    public InvalidUserException(String message) {
        super(message);
    }
}
