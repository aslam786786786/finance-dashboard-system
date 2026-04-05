package com.financedashboard.service.security;

/**
 * Policy for the ANALYST role.
 * Analysts can read records, create new records, and access the dashboard
 * for insights. They cannot delete records or manage user accounts.
 */
public class AnalystAccessPolicy implements AccessPolicy {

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
        return false;
    }

    @Override
    public boolean canAccessDashboard() {
        return true;
    }

    @Override
    public boolean canManageUsers() {
        return false;
    }

    @Override
    public boolean canRestoreRecords() {
        return true;
    }

    @Override
    public boolean canRestoreUsers() {
        return false;
    }
}
