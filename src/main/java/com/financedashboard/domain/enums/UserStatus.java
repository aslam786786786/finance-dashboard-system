package com.financedashboard.domain.enums;

/**
 * Represents whether a user account is currently enabled or disabled.
 * Inactive users are denied authentication regardless of their role.
 */
public enum UserStatus {
    ACTIVE,
    INACTIVE
}
