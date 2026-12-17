package com.rideease.exception;

/** Storage failures keep their original cause for diagnostics. */
public final class StorageException extends RideEaseException {
    private static final long serialVersionUID = 1L;

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
