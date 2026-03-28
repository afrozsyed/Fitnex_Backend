package com.gymsaas.user.dto;

import com.gymsaas.user.enums.UserRole;
import com.gymsaas.user.enums.UserStatus;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class UserResponse {
    private UUID id;
    private UUID gymId;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private UserRole role;
    private UserStatus status;
    private String profilePicUrl;
    private Instant lastLoginAt;
    private Instant createdAt;
}
