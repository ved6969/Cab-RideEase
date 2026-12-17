package com.rideease.exception;

public final class AuthenticationException extends RideEaseException {
    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super(message);
    }
}
