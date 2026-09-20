package com.zirocraft.billingsoftware.exception;

/**
 * Thrown when StoreContext is missing or null.
 * - Implements fail-closed security pattern (missing context is an error, not a fallback).
 * - Enforces that every request must have explicit, valid store scope.
 */
public class MissingStoreContextException extends RuntimeException {

    public MissingStoreContextException() {
        super("Store context is missing. Request must have valid authentication with store scope.");
    }

    public MissingStoreContextException(String message) {
        super(message);
    }

    public MissingStoreContextException(String message, Throwable cause) {
        super(message, cause);
    }
}