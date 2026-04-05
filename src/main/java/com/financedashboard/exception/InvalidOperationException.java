package com.financedashboard.exception;

/**
 * Thrown when a requested operation violates business rules
 * (e.g. deactivating the last admin, or modifying a deleted record).
 */
public class InvalidOperationException extends RuntimeException {

    public InvalidOperationException(String message) {
        super(message);
    }
}
