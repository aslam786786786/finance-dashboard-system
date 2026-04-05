package com.financedashboard.service.contract;

import com.financedashboard.dto.request.LoginRequest;
import com.financedashboard.dto.request.CreateUserRequest;
import com.financedashboard.dto.response.AuthResponse;

/**
 * Defines the authentication boundary of the application.
 * Implementations handle credential verification and token issuance
 * without exposing how tokens are generated or passwords are hashed (DIP).
 */
public interface AuthenticationService {

    /**
     * Authenticates a user and returns a signed token on success.
     *
     * @param request login credentials
     * @return token and user metadata
     * @throws com.financedashboard.exception.ResourceNotFoundException if user not found
     * @throws IllegalArgumentException if credentials are invalid
     */
    AuthResponse login(LoginRequest request);

    /**
     * Registers a new user and returns an authentication token.
     *
     * @param request user registration details
     * @return token and user metadata
     * @throws com.financedashboard.exception.DuplicateResourceException if username/email taken
     */
    AuthResponse register(CreateUserRequest request);
}
