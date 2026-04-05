package com.financedashboard.mapper;

import com.financedashboard.domain.entity.User;
import com.financedashboard.dto.response.UserResponse;
import org.springframework.stereotype.Component;

/**
 * Converts User entities to UserResponse DTOs.
 * Keeping mapping logic in a dedicated component adheres to SRP -
 * controllers and services are free from conversion boilerplate,
 * and any structural change to the response format is localised here.
 */
@Component
public class UserMapper {

    /**
     * Maps a User entity to its external DTO representation.
     * The password is intentionally excluded from the response.
     */
    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole().name());
        response.setStatus(user.getStatus().name());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());
        return response;
    }
}
