package com.financedashboard.service.security;

/**
 * Policy for the VIEWER role.
 * Viewers have the most restricted access - they can only read
 * financial records and view the dashboard. No mutations allowed.
 */
public class ViewerAccessPolicy implements AccessPolicy {

    @Override
    public boolean canReadRecords() {
        return true;
    }

    @Override
    public boolean canWriteRecords() {
        return false;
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
        return false;
    }

    @Override
    public boolean canRestoreUsers() {
        return false;
    }
}
