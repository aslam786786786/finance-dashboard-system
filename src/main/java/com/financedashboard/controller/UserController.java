package com.financedashboard.controller;

import com.financedashboard.domain.enums.Role;
import com.financedashboard.domain.enums.UserStatus;
import com.financedashboard.dto.request.UpdateUserRequest;
import com.financedashboard.dto.response.ApiResponse;
import com.financedashboard.dto.response.UserResponse;
import com.financedashboard.exception.AccessDeniedException;
import com.financedashboard.service.contract.UserManagementService;
import com.financedashboard.service.security.AccessPolicy;
import com.financedashboard.service.security.AccessPolicyFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

/**
 * User management endpoints - listing, updating, role assignment,
 * status changes, and deletion. Most operations are restricted to admins.
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "User Management", description = "User CRUD and role/status management")
public class UserController {

    private final UserManagementService userService;
    private final AccessPolicyFactory policyFactory;

    public UserController(UserManagementService userService,
                          AccessPolicyFactory policyFactory) {
        this.userService = userService;
        this.policyFactory = policyFactory;
    }

    @GetMapping
    @Operation(summary = "List all active users (Admin only)")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers(
            Authentication authentication) {

        enforceUserManagement(authentication);
        List<UserResponse> users = userService.findAllUsers();
        return ResponseEntity.ok(ApiResponse.success("Users retrieved", users));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a user by ID (Admin only)")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @PathVariable Long id, Authentication authentication) {

        enforceUserManagement(authentication);
        UserResponse user = userService.findUserById(id);
        return ResponseEntity.ok(ApiResponse.success("User retrieved", user));
    }

    @GetMapping("/me")
    @Operation(summary = "Get the currently authenticated user's profile")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            Authentication authentication) {

        String username = authentication.getName();
        UserResponse user = userService.findUserByUsername(username);
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved", user));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a user's details (Admin only)")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request,
            Authentication authentication) {

        enforceUserManagement(authentication);
        UserResponse updated = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.success("User updated", updated));
    }

    @PatchMapping("/{id}/role")
    @Operation(summary = "Assign a role to a user (Admin only)")
    public ResponseEntity<ApiResponse<UserResponse>> assignRole(
            @PathVariable Long id,
            @RequestParam String role,
            Authentication authentication) {

        enforceUserManagement(authentication);
        Role parsedRole = parseRole(role);
        UserResponse updated = userService.assignRole(id, parsedRole);
        return ResponseEntity.ok(ApiResponse.success("Role updated", updated));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Change a user's status (Admin only)")
    public ResponseEntity<ApiResponse<UserResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication) {

        enforceUserManagement(authentication);
        UserStatus parsedStatus = parseStatus(status);
        UserResponse updated = userService.updateStatus(id, parsedStatus);
        return ResponseEntity.ok(ApiResponse.success("Status updated", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a user (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable Long id, Authentication authentication) {

        enforceUserManagement(authentication);
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted", null));
    }

    @PatchMapping("/{id}/restore")
    @Operation(summary = "Restore a previously soft-deleted user account")
    public ResponseEntity<ApiResponse<UserResponse>> restoreUser(
            @PathVariable Long id, Authentication authentication) {

        enforceRestoreAccess(authentication);
        UserResponse restored = userService.restoreUser(id);
        return ResponseEntity.ok(ApiResponse.success("User restored", restored));
    }


    // Helper method to resolve access for the current user

    private void enforceUserManagement(Authentication authentication) {
        AccessPolicy policy = resolvePolicy(authentication);
        if (!policy.canManageUsers()) {
            throw new AccessDeniedException(extractRole(authentication), "manage users");
        }
    }

    private void enforceRestoreAccess(Authentication authentication) {
        AccessPolicy policy = resolvePolicy(authentication);
        if (!policy.canRestoreUsers()) {
            throw new AccessDeniedException(extractRole(authentication), "restore users");
        }
    }

    private AccessPolicy resolvePolicy(Authentication authentication) {
        String roleStr = extractRole(authentication);
        Role role = Role.valueOf(roleStr);
        return policyFactory.getPolicy(role);
    }

    private String extractRole(Authentication authentication) {
        return authentication.getAuthorities().iterator().next()
                .getAuthority().replace("ROLE_", "");
    }

    private Role parseRole(String roleStr) {
        try {
            return Role.valueOf(roleStr.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid role: '" + roleStr + "'. Must be VIEWER, ANALYST, or ADMIN");
        }
    }

    private UserStatus parseStatus(String statusStr) {
        try {
            return UserStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid status: '" + statusStr + "'. Must be ACTIVE or INACTIVE");
        }
    }
}
