package com.financedashboard.service.security;

/**
 * Policy for the ADMIN role.
 * Admins have unrestricted access to every operation within the system.
 */
public class AdminAccessPolicy implements AccessPolicy {

    @Override
    public boolean canReadRecords() {
        return true;
    }

    @Override
    public boolean canWriteRecords() {
        return true;
    }

    @Override
    public boolean canDeleteRecords() {
        return true;
    }

    @Override
    public boolean canAccessDashboard() {
        return true;
    }

    @Override
    public boolean canManageUsers() {
        return true;
    }

    @Override
    public boolean canRestoreRecords() {
        return true;
    }

    @Override
    public boolean canRestoreUsers() {
        return true;
    }
}
