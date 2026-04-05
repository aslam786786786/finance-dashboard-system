package com.financedashboard.service;

import com.financedashboard.domain.entity.User;
import com.financedashboard.domain.enums.Role;
import com.financedashboard.domain.enums.UserStatus;
import com.financedashboard.dto.request.UpdateUserRequest;
import com.financedashboard.dto.response.UserResponse;
import com.financedashboard.exception.DuplicateResourceException;
import com.financedashboard.exception.ResourceNotFoundException;
import com.financedashboard.mapper.UserMapper;
import com.financedashboard.repository.UserRepository;
import com.financedashboard.service.impl.UserManagementServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserManagementServiceImpl.
 * Dependencies are mocked to isolate the service logic.
 */
@ExtendWith(MockitoExtension.class)
class UserManagementServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserManagementServiceImpl userService;

    private User sampleUser;
    private UserResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleUser = new User("testuser", "test@example.com", "encoded", Role.VIEWER);
        sampleUser.setId(1L);
        sampleUser.setStatus(UserStatus.ACTIVE);

        sampleResponse = new UserResponse(1L, "testuser", "test@example.com",
                "VIEWER", "ACTIVE", null, null);
    }

    @Test
    void findAllUsers_returnsAllActiveUsers() {
        when(userRepository.findAllByDeletedFalse()).thenReturn(List.of(sampleUser));
        when(userMapper.toResponse(sampleUser)).thenReturn(sampleResponse);

        List<UserResponse> result = userService.findAllUsers();

        assertEquals(1, result.size());
        assertEquals("testuser", result.get(0).getUsername());
        verify(userRepository).findAllByDeletedFalse();
    }

    @Test
    void findUserById_throwsWhenNotFound() {
        when(userRepository.findByIdAndDeletedFalse(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userService.findUserById(99L));
    }

    @Test
    void findUserById_returnsUser() {
        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleUser));
        when(userMapper.toResponse(sampleUser)).thenReturn(sampleResponse);

        UserResponse result = userService.findUserById(1L);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
    }

    @Test
    void updateUser_appliesChanges() {
        UpdateUserRequest request = new UpdateUserRequest();
        request.setUsername("updatedname");

        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.existsByUsernameAndDeletedFalse("updatedname")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(userMapper.toResponse(any(User.class))).thenReturn(sampleResponse);

        UserResponse result = userService.updateUser(1L, request);

        assertNotNull(result);
        verify(userRepository).save(sampleUser);
    }

    @Test
    void updateUser_throwsOnDuplicateUsername() {
        UpdateUserRequest request = new UpdateUserRequest();
        request.setUsername("takenname");

        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.existsByUsernameAndDeletedFalse("takenname")).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> userService.updateUser(1L, request));
    }

    @Test
    void assignRole_updatesRole() {
        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(userMapper.toResponse(any(User.class))).thenReturn(sampleResponse);

        userService.assignRole(1L, Role.ADMIN);

        assertEquals(Role.ADMIN, sampleUser.getRole());
        verify(userRepository).save(sampleUser);
    }

    @Test
    void deleteUser_softDeletes() {
        when(userRepository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);

        userService.deleteUser(1L);

        assertTrue(sampleUser.isDeleted());
        verify(userRepository).save(sampleUser);
    }

    @Test
    void restoreUser_resetsDeletedFlag() {
        sampleUser.setDeleted(true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(userMapper.toResponse(any(User.class))).thenReturn(sampleResponse);

        userService.restoreUser(1L);

        assertFalse(sampleUser.isDeleted());
        verify(userRepository).save(sampleUser);
    }
}
