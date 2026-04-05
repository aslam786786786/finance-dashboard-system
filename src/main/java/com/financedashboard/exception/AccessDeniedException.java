package com.financedashboard.exception;

/**
 * Thrown when a user attempts an operation their role does not permit.
 */
public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException(String message) {
        super(message);
    }

    public AccessDeniedException(String role, String action) {
        super(String.format("Role '%s' is not permitted to %s", role, action));
    }
}
