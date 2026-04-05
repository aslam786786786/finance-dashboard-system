package com.financedashboard.service.contract;

import com.financedashboard.domain.enums.Role;
import com.financedashboard.domain.enums.UserStatus;
import com.financedashboard.dto.request.UpdateUserRequest;
import com.financedashboard.dto.response.UserResponse;
import java.util.List;

/**
 * Manages user lifecycle operations: listing, updating, role assignment,
 * status changes, and soft-deletion. Read and write concerns are grouped
 * here because they share the same underlying User aggregate and are
 * always used together by the UserController.
 */
public interface UserManagementService {

    List<UserResponse> findAllUsers();

    UserResponse findUserById(Long id);

    UserResponse findUserByUsername(String username);

    UserResponse updateUser(Long id, UpdateUserRequest request);

    UserResponse assignRole(Long id, Role role);

    UserResponse updateStatus(Long id, UserStatus status);

    void deleteUser(Long id);
 
    UserResponse restoreUser(Long id);
}
