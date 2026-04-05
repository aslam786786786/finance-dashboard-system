package com.financedashboard.security;

import com.financedashboard.domain.enums.Role;
import com.financedashboard.service.security.AccessPolicy;
import com.financedashboard.service.security.AccessPolicyFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies that each role's AccessPolicy implementation returns
 * test suite results.
 * the expected permissions. These tests act as a regression safety net -
 * if someone accidentally changes a permission flag, the build fails.
 */
class AccessPolicyTest {

    private AccessPolicyFactory factory;

    @BeforeEach
    void setUp() {
        factory = new AccessPolicyFactory();
    }

    // Viewer Role tests

    @Test
    void viewer_canRead() {
        AccessPolicy policy = factory.getPolicy(Role.VIEWER);
        assertTrue(policy.canReadRecords());
    }

    @Test
    void viewer_cannotWrite() {
        AccessPolicy policy = factory.getPolicy(Role.VIEWER);
        assertFalse(policy.canWriteRecords());
    }

    @Test
    @DisplayName("VIEWER cannot delete records")
    void viewer_cannotDelete() {
        AccessPolicy policy = factory.getPolicy(Role.VIEWER);
        assertFalse(policy.canDeleteRecords());
    }

    @Test
    @DisplayName("VIEWER can access dashboard")
    void viewer_canAccessDashboard() {
        AccessPolicy policy = factory.getPolicy(Role.VIEWER);
        assertTrue(policy.canAccessDashboard());
    }

    @Test
    void viewer_cannotManageUsers() {
        AccessPolicy policy = factory.getPolicy(Role.VIEWER);
        assertFalse(policy.canManageUsers());
    }

    @Test
    void viewer_cannotRestoreRecords() {
        AccessPolicy policy = factory.getPolicy(Role.VIEWER);
        assertFalse(policy.canRestoreRecords());
    }

    @Test
    void viewer_cannotRestoreUsers() {
        AccessPolicy policy = factory.getPolicy(Role.VIEWER);
        assertFalse(policy.canRestoreUsers());
    }

    // Analyst Role tests

    @Test
    @DisplayName("ANALYST can read records")
    void analyst_canRead() {
        AccessPolicy policy = factory.getPolicy(Role.ANALYST);
        assertTrue(policy.canReadRecords());
    }

    @Test
    void analyst_canWrite() {
        AccessPolicy policy = factory.getPolicy(Role.ANALYST);
        assertTrue(policy.canWriteRecords());
    }

    @Test
    @DisplayName("ANALYST cannot delete records")
    void analyst_cannotDelete() {
        AccessPolicy policy = factory.getPolicy(Role.ANALYST);
        assertFalse(policy.canDeleteRecords());
    }

    @Test
    @DisplayName("ANALYST can access dashboard")
    void analyst_canAccessDashboard() {
        AccessPolicy policy = factory.getPolicy(Role.ANALYST);
        assertTrue(policy.canAccessDashboard());
    }

    @Test
    void analyst_cannotManageUsers() {
        AccessPolicy policy = factory.getPolicy(Role.ANALYST);
        assertFalse(policy.canManageUsers());
    }

    @Test
    void analyst_canRestoreRecords() {
        AccessPolicy policy = factory.getPolicy(Role.ANALYST);
        assertTrue(policy.canRestoreRecords());
    }

    @Test
    void analyst_cannotRestoreUsers() {
        AccessPolicy policy = factory.getPolicy(Role.ANALYST);
        assertFalse(policy.canRestoreUsers());
    }

    // Admin Role tests

    @Test
    @DisplayName("ADMIN can read records")
    void admin_canRead() {
        AccessPolicy policy = factory.getPolicy(Role.ADMIN);
        assertTrue(policy.canReadRecords());
    }

    @Test
    void admin_canWrite() {
        AccessPolicy policy = factory.getPolicy(Role.ADMIN);
        assertTrue(policy.canWriteRecords());
    }

    @Test
    @DisplayName("ADMIN can delete records")
    void admin_canDelete() {
        AccessPolicy policy = factory.getPolicy(Role.ADMIN);
        assertTrue(policy.canDeleteRecords());
    }

    @Test
    @DisplayName("ADMIN can access dashboard")
    void admin_canAccessDashboard() {
        AccessPolicy policy = factory.getPolicy(Role.ADMIN);
        assertTrue(policy.canAccessDashboard());
    }

    @Test
    void admin_canManageUsers() {
        AccessPolicy policy = factory.getPolicy(Role.ADMIN);
        assertTrue(policy.canManageUsers());
    }

    @Test
    void admin_canRestoreRecords() {
        AccessPolicy policy = factory.getPolicy(Role.ADMIN);
        assertTrue(policy.canRestoreRecords());
    }

    @Test
    void admin_canRestoreUsers() {
        AccessPolicy policy = factory.getPolicy(Role.ADMIN);
        assertTrue(policy.canRestoreUsers());
    }
}
