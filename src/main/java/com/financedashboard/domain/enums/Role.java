package com.financedashboard.domain.enums;

/**
 * Defines the access roles available within the finance dashboard.
 * Each role carries a distinct set of permissions enforced by AccessPolicy implementations.
 */
public enum Role {
    VIEWER,
    ANALYST,
    ADMIN
}
