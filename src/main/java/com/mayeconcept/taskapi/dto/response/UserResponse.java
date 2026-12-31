package com.mayeconcept.taskapi.dto.response;

import com.mayeconcept.taskapi.enums.UserRole;
import com.mayeconcept.taskapi.enums.UserStatus;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        UserRole role,
        UserStatus status
) {
}