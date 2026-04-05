package com.financedashboard.service.impl;

import com.financedashboard.config.JwtTokenProvider;
import com.financedashboard.domain.entity.User;
import com.financedashboard.domain.enums.Role;
import com.financedashboard.domain.enums.UserStatus;
import com.financedashboard.dto.request.CreateUserRequest;
import com.financedashboard.dto.request.LoginRequest;
import com.financedashboard.dto.response.AuthResponse;
import com.financedashboard.exception.DuplicateResourceException;
import com.financedashboard.exception.InvalidOperationException;
import com.financedashboard.exception.ResourceNotFoundException;
import com.financedashboard.repository.UserRepository;
import com.financedashboard.service.contract.AuthenticationService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Handles user login and registration.
 * Passwords are hashed with BCrypt before storage, and a JWT token
 * is returned on successful authentication.
 */
@Service
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthenticationServiceImpl(UserRepository userRepository,
                                     PasswordEncoder passwordEncoder,
                                     JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsernameAndDeletedFalse(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User", "username", request.getUsername()));

        if (user.getStatus() == UserStatus.INACTIVE) {
            throw new InvalidOperationException(
                    "Account is inactive. Please contact an administrator.");
        }

        // TODO: consider adding brute-force protection (lock after N attempts)
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid password");
        }

        String token = tokenProvider.generateToken(
                user.getUsername(), user.getRole().name());

        return new AuthResponse(token, user.getUsername(), user.getRole().name());
    }

    @Override
    public AuthResponse register(CreateUserRequest request) {
        if (userRepository.existsByUsernameAndDeletedFalse(request.getUsername())) {
            throw new DuplicateResourceException("User", "username", request.getUsername());
        }
        if (userRepository.existsByEmailAndDeletedFalse(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        Role role = parseRole(request.getRole());

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);

        userRepository.save(user);

        String token = tokenProvider.generateToken(user.getUsername(), user.getRole().name());
        return new AuthResponse(token, user.getUsername(), user.getRole().name());
    }

    /**
     * Parses a role string into the Role enum, defaulting to VIEWER
     * when the input is null or blank.
     */
    private Role parseRole(String roleStr) {
        if (roleStr == null || roleStr.isBlank()) {
            return Role.VIEWER;
        }
        try {
            return Role.valueOf(roleStr.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid role: '" + roleStr + "'. Must be VIEWER, ANALYST, or ADMIN");
        }
    }
}
