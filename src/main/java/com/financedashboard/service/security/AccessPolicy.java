package com.financedashboard.service.security;

/**
 * Defines what actions a particular role is allowed to perform.
 * Each role in the system has its own implementation of this interface,
 * and the factory resolves the right one at runtime based on the user's role.
 */
public interface AccessPolicy {

    /** Whether this role can view financial records. */
    boolean canReadRecords();

    /** Whether this role can create or update financial records. */
    boolean canWriteRecords();

    /** Whether this role can soft-delete financial records. */
    boolean canDeleteRecords();

    /** Whether this role can access dashboard analytics endpoints. */
    boolean canAccessDashboard();
    
    /** Whether this role can restore a previously soft-deleted financial record. */
    boolean canRestoreRecords();

    /** Whether this role can manage other user accounts. */
    boolean canManageUsers();

    /** Whether this role can restore a previously soft-deleted user account. */
    boolean canRestoreUsers();
}
